package com.knowledgeblindspot.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.knowledgeblindspot.dto.AnswerRequest;
import com.knowledgeblindspot.dto.AssessmentResponse;
import com.knowledgeblindspot.dto.AttemptResponse;
import com.knowledgeblindspot.dto.OptionResponse;
import com.knowledgeblindspot.dto.QuestionResponse;
import com.knowledgeblindspot.dto.SubmissionRequest;
import com.knowledgeblindspot.entity.Assessment;
import com.knowledgeblindspot.entity.AssessmentQuestion;
import com.knowledgeblindspot.entity.Attempt;
import com.knowledgeblindspot.entity.LearnerAnswer;
import com.knowledgeblindspot.entity.Question;
import com.knowledgeblindspot.entity.QuestionOption;
import com.knowledgeblindspot.entity.User;
import com.knowledgeblindspot.exception.ApiException;
import com.knowledgeblindspot.repository.AssessmentQuestionRepository;
import com.knowledgeblindspot.repository.AssessmentRepository;
import com.knowledgeblindspot.repository.AttemptRepository;
import com.knowledgeblindspot.repository.LearnerAnswerRepository;
import com.knowledgeblindspot.repository.QuestionOptionRepository;
import com.knowledgeblindspot.repository.QuestionRepository;
import com.knowledgeblindspot.repository.UserRepository;

@Service
public class AssessmentService {
	private final AssessmentRepository assessmentRepository;
	private final AssessmentQuestionRepository assessmentQuestionRepository;
	private final AttemptRepository attemptRepository;
	private final LearnerAnswerRepository learnerAnswerRepository;
	private final QuestionRepository questionRepository;
	private final QuestionOptionRepository optionRepository;
	private final UserRepository userRepository;
	private final KnowledgeIntelligenceService intelligenceService;

	public AssessmentService(
			AssessmentRepository assessmentRepository,
			AssessmentQuestionRepository assessmentQuestionRepository,
			AttemptRepository attemptRepository,
			LearnerAnswerRepository learnerAnswerRepository,
			QuestionRepository questionRepository,
			QuestionOptionRepository optionRepository,
			UserRepository userRepository,
			KnowledgeIntelligenceService intelligenceService
	) {
		this.assessmentRepository = assessmentRepository;
		this.assessmentQuestionRepository = assessmentQuestionRepository;
		this.attemptRepository = attemptRepository;
		this.learnerAnswerRepository = learnerAnswerRepository;
		this.questionRepository = questionRepository;
		this.optionRepository = optionRepository;
		this.userRepository = userRepository;
		this.intelligenceService = intelligenceService;
	}

	public List<Assessment> listBySubject(Long subjectId) {
		return assessmentRepository.findBySubjectIdAndStatusOrderByCreatedAtDesc(subjectId, "ACTIVE");
	}

	@Transactional(readOnly = true)
	public AssessmentResponse getAssessment(Long assessmentId) {
		Assessment assessment = assessmentRepository.findById(assessmentId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Assessment not found"));
		List<QuestionResponse> questions = new ArrayList<>();
		for (AssessmentQuestion aq : assessmentQuestionRepository.findByAssessmentIdOrderByPositionAsc(assessmentId)) {
			Question question = aq.getQuestion();
			List<OptionResponse> options = question.getOptions().stream()
					.map(option -> new OptionResponse(option.getId(), option.getText()))
					.toList();
			questions.add(new QuestionResponse(
					question.getId(),
					question.getPrompt(),
					question.getQuestionType().name(),
					question.getDifficulty().name(),
					options
			));
		}
		return new AssessmentResponse(
				assessment.getId(),
				assessment.getSubject().getId(),
				assessment.getTitle(),
				assessment.getInstructions(),
				questions
		);
	}

	@Transactional
	public AttemptResponse startAssessment(Long assessmentId, String email) {
		User learner = findLearner(email);
		Assessment assessment = assessmentRepository.findById(assessmentId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Assessment not found"));
		Attempt attempt = new Attempt();
		attempt.setLearner(learner);
		attempt.setAssessment(assessment);
		attempt.setStatus("IN_PROGRESS");
		Attempt saved = attemptRepository.save(attempt);
		return toAttempt(saved);
	}

	@Transactional
	public AttemptResponse submitAttempt(Long attemptId, SubmissionRequest request, String email) {
		User learner = findLearner(email);
		Attempt attempt = attemptRepository.findById(attemptId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Attempt not found"));
		if (!attempt.getLearner().getId().equals(learner.getId())) {
			throw new ApiException(HttpStatus.FORBIDDEN, "You cannot submit this attempt");
		}
		if ("SUBMITTED".equals(attempt.getStatus())) {
			throw new ApiException(HttpStatus.CONFLICT, "Attempt already submitted");
		}

		int correctCount = 0;
		for (AnswerRequest answer : request.answers()) {
			Question question = questionRepository.findById(answer.questionId())
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Question not found"));
			QuestionOption selected = optionRepository.findById(answer.selectedOptionId())
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Answer option not found"));
			if (!selected.getQuestion().getId().equals(question.getId())) {
				throw new ApiException(HttpStatus.BAD_REQUEST, "Option does not belong to question");
			}
			boolean correct = selected.isCorrect();
			if (correct) correctCount++;
			LearnerAnswer learnerAnswer = new LearnerAnswer();
			learnerAnswer.setAttempt(attempt);
			learnerAnswer.setLearner(learner);
			learnerAnswer.setQuestion(question);
			learnerAnswer.setSelectedOption(selected);
			learnerAnswer.setCorrect(correct);
			learnerAnswer.setConfidence(answer.confidence());
			learnerAnswerRepository.save(learnerAnswer);
		}

		int total = request.answers().size();
		BigDecimal score = total == 0 ? BigDecimal.ZERO :
				BigDecimal.valueOf(correctCount * 100.0).divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
		attempt.setCorrectCount(correctCount);
		attempt.setTotalCount(total);
		attempt.setScore(score);
		attempt.setSubmittedAt(Instant.now());
		attempt.setStatus("SUBMITTED");
		Attempt saved = attemptRepository.save(attempt);
		intelligenceService.analyzeAttempt(saved);
		return toAttempt(saved);
	}

	public List<AttemptResponse> history(String email) {
		User learner = findLearner(email);
		return attemptRepository.findByLearnerIdOrderByStartedAtDesc(learner.getId()).stream()
				.map(this::toAttempt).toList();
	}

	private User findLearner(String email) {
		return userRepository.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
	}

	private AttemptResponse toAttempt(Attempt attempt) {
		return new AttemptResponse(
				attempt.getId(),
				attempt.getAssessment().getId(),
				attempt.getStatus(),
				attempt.getScore(),
				attempt.getCorrectCount(),
				attempt.getTotalCount(),
				attempt.getStartedAt(),
				attempt.getSubmittedAt()
		);
	}
}
