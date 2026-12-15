package com.knowledgeblindspot.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.knowledgeblindspot.entity.Attempt;
import com.knowledgeblindspot.entity.BlindspotDiagnosis;
import com.knowledgeblindspot.entity.Concept;
import com.knowledgeblindspot.entity.ConceptDependency;
import com.knowledgeblindspot.entity.DiagnosticEvidence;
import com.knowledgeblindspot.entity.LearnerAnswer;
import com.knowledgeblindspot.entity.Question;
import com.knowledgeblindspot.entity.QuestionConcept;
import com.knowledgeblindspot.repository.BlindspotDiagnosisRepository;
import com.knowledgeblindspot.repository.ConceptDependencyRepository;
import com.knowledgeblindspot.repository.DiagnosticEvidenceRepository;
import com.knowledgeblindspot.repository.LearnerAnswerRepository;
import com.knowledgeblindspot.repository.QuestionConceptRepository;

@Service
public class KnowledgeIntelligenceService {
	private static final double BLINDSPOT_THRESHOLD = 0.60;

	private final LearnerAnswerRepository answerRepository;
	private final QuestionConceptRepository questionConceptRepository;
	private final ConceptDependencyRepository dependencyRepository;
	private final DiagnosticEvidenceRepository evidenceRepository;
	private final BlindspotDiagnosisRepository diagnosisRepository;

	public KnowledgeIntelligenceService(
			LearnerAnswerRepository answerRepository,
			QuestionConceptRepository questionConceptRepository,
			ConceptDependencyRepository dependencyRepository,
			DiagnosticEvidenceRepository evidenceRepository,
			BlindspotDiagnosisRepository diagnosisRepository
	) {
		this.answerRepository = answerRepository;
		this.questionConceptRepository = questionConceptRepository;
		this.dependencyRepository = dependencyRepository;
		this.evidenceRepository = evidenceRepository;
		this.diagnosisRepository = diagnosisRepository;
	}

	@Transactional
	public void analyzeAttempt(Attempt attempt) {
		for (LearnerAnswer answer : answerRepository.findByAttemptIdOrderByAnsweredAtAsc(attempt.getId())) {
			for (QuestionConcept qc : questionConceptRepository.findByQuestionId(answer.getQuestion().getId())) {
				analyzeAnswer(answer, qc.getConcept());
			}
		}
	}

	private void analyzeAnswer(LearnerAnswer answer, Concept concept) {
		List<LearnerAnswer> history = answerRepository.findByLearnerIdOrderByAnsweredAtDesc(answer.getLearner().getId());

		long mismatchCount = history.stream()
				.filter(item -> item.getConfidence() >= 4 && !item.isCorrect())
				.filter(item -> hasConcept(item.getQuestion(), concept.getId()))
				.count();
		if (mismatchCount >= 2) {
			saveEvidence(answer, concept, "CONFIDENCE_MISMATCH",
					Math.min(1.0, mismatchCount * 0.30),
					"At least two observations showed confidence 4–5 with incorrect answers.");
		}

		long wrongCount = history.stream()
				.filter(item -> !item.isCorrect())
				.filter(item -> hasConcept(item.getQuestion(), concept.getId()))
				.count();
		if (wrongCount >= 2) {
			saveEvidence(answer, concept, "REPEATED_ERROR",
					Math.min(1.0, wrongCount * 0.25),
					"The learner has incorrect answers for this concept across " + wrongCount + " observations.");
		}

		long scenarioFailures = history.stream()
				.filter(item -> item.getQuestion().getQuestionType() == Question.Type.SCENARIO)
				.filter(item -> !item.isCorrect())
				.filter(item -> hasConcept(item.getQuestion(), concept.getId()))
				.count();
		if (scenarioFailures >= 1) {
			saveEvidence(answer, concept, "TRANSFER_FAILURE",
					0.35,
					"A scenario-based question was answered incorrectly, suggesting possible transfer weakness.");
		}

		long mixedResults = history.stream()
				.filter(item -> hasConcept(item.getQuestion(), concept.getId()))
				.map(LearnerAnswer::isCorrect)
				.distinct()
				.count();
		if (mixedResults >= 2) {
			saveEvidence(answer, concept, "INCONSISTENT_UNDERSTANDING",
					0.30,
					"Correct and incorrect observations for related questions indicate inconsistent understanding.");
		}

		recalculateDiagnosis(answer.getLearner().getId(), concept);
	}

	private boolean hasConcept(Question question, Long conceptId) {
		return questionConceptRepository.findByQuestionId(question.getId()).stream()
				.anyMatch(qc -> qc.getConcept().getId().equals(conceptId));
	}

	private void saveEvidence(
			LearnerAnswer answer,
			Concept concept,
			String type,
			double value,
			String text
	) {
		DiagnosticEvidence evidence = new DiagnosticEvidence();
		evidence.setLearner(answer.getLearner());
		evidence.setConcept(concept);
		evidence.setEvidenceType(type);
		evidence.setEvidenceValue(BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP));
		evidence.setObservations((int) answerRepository.findByLearnerIdOrderByAnsweredAtDesc(answer.getLearner().getId()).stream()
				.filter(item -> hasConcept(item.getQuestion(), concept.getId()))
				.count());
		evidence.setEvidenceText(text);
		evidenceRepository.save(evidence);
	}

	public Set<Concept> prerequisitesOf(Concept concept) {
		Set<Concept> result = new HashSet<>();
		ArrayDeque<Concept> queue = new ArrayDeque<>();
		queue.add(concept);
		while (!queue.isEmpty()) {
			Concept current = queue.removeFirst();
			for (ConceptDependency dependency : dependencyRepository.findByConceptId(current.getId())) {
				if (result.add(dependency.getPrerequisite())) {
					queue.add(dependency.getPrerequisite());
				}
			}
		}
		result.remove(concept);
		return result;
	}

	public double mismatchRate(List<LearnerAnswer> answers) {
		long observations = answers.stream().filter(answer -> answer.getConfidence() >= 4).count();
		if (observations == 0) return 0.0;
		long mismatches = answers.stream()
				.filter(answer -> answer.getConfidence() >= 4 && !answer.isCorrect())
				.count();
		return mismatchCountRate(mismatches, observations);
	}

	public double mismatchCountRate(long mismatches, long observations) {
		return observations == 0 ? 0.0 : Math.min(1.0, (double) mismatches / observations);
	}

	public void recalculateDiagnosis(Long learnerId, Concept concept) {
		List<DiagnosticEvidence> evidence = evidenceRepository.findByLearnerIdAndConceptIdOrderByRecordedAtDesc(learnerId, concept.getId());
		List<String> types = evidence.stream().map(DiagnosticEvidence::getEvidenceType).distinct().toList();
		double score = evidence.stream()
				.map(item -> item.getEvidenceValue().doubleValue())
				.limit(5)
				.mapToDouble(Double::doubleValue)
				.sum();
		score = Math.min(1.0, score);

		BlindspotDiagnosis diagnosis = diagnosisRepository.findByLearnerIdAndConceptId(learnerId, concept.getId())
				.orElseGet(BlindspotDiagnosis::new);
		diagnosis.setLearner(evidence.isEmpty() ? null : evidence.getFirst().getLearner());
		diagnosis.setConcept(concept);
		diagnosis.setScore(BigDecimal.valueOf(score).setScale(4, RoundingMode.HALF_UP));
		diagnosis.setStatus(types.size() >= 2 && score >= BLINDSPOT_THRESHOLD ? "POTENTIAL_BLINDSPOT" : "MONITOR");
		diagnosis.setLimitations("Heuristic evidence from a small number of observations. It is not a psychological or definitive learning diagnosis.");
		diagnosis.setUpdatedAt(Instant.now());

		if (diagnosis.getLearner() != null) {
			diagnosisRepository.save(diagnosis);
		}
	}
}
