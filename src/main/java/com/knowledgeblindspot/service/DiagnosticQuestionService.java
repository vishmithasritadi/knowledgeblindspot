package com.knowledgeblindspot.service;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.knowledgeblindspot.entity.Concept;
import com.knowledgeblindspot.entity.LearnerAnswer;
import com.knowledgeblindspot.entity.Question;
import com.knowledgeblindspot.repository.LearnerAnswerRepository;
import com.knowledgeblindspot.repository.QuestionConceptRepository;
import com.knowledgeblindspot.repository.QuestionRepository;

@Service
public class DiagnosticQuestionService {
	private final KnowledgeIntelligenceService intelligenceService;
	private final QuestionRepository questionRepository;
	private final LearnerAnswerRepository answerRepository;
	private final QuestionConceptRepository questionConceptRepository;

	public DiagnosticQuestionService(
			KnowledgeIntelligenceService intelligenceService,
			QuestionRepository questionRepository,
			LearnerAnswerRepository answerRepository,
			QuestionConceptRepository questionConceptRepository
	) {
		this.intelligenceService = intelligenceService;
		this.questionRepository = questionRepository;
		this.answerRepository = answerRepository;
		this.questionConceptRepository = questionConceptRepository;
	}

	@Transactional(readOnly = true)
	public Question selectForDiagnosis(Long learnerId, Concept suspectedConcept) {
		Set<Long> candidates = new HashSet<>();
		candidates.add(suspectedConcept.getId());
		intelligenceService.prerequisitesOf(suspectedConcept)
				.forEach(prerequisite -> candidates.add(prerequisite.getId()));

		Set<Long> previouslyAsked = answerRepository.findByLearnerIdOrderByAnsweredAtDesc(learnerId).stream()
				.map(answer -> answer.getQuestion().getId())
				.collect(java.util.stream.Collectors.toSet());

		return questionRepository.findBySubjectIdAndActiveTrueOrderByIdAsc(suspectedConcept.getSubject().getId()).stream()
				.filter(question -> !previouslyAsked.contains(question.getId()))
				.filter(question -> questionConceptRepository.findByQuestionId(question.getId()).stream()
						.anyMatch(qc -> candidates.contains(qc.getConcept().getId())))
				.filter(question -> question.getQuestionType() == Question.Type.SCENARIO)
				.min(Comparator.comparingInt(question -> question.getDifficulty() == Question.Difficulty.HARD ? 2 :
						question.getDifficulty() == Question.Difficulty.MEDIUM ? 1 : 0))
				.orElseGet(() -> questionRepository.findBySubjectIdAndActiveTrueOrderByIdAsc(suspectedConcept.getSubject().getId()).stream()
						.filter(question -> !previouslyAsked.contains(question.getId()))
						.findFirst()
						.orElse(null));
	}
}
