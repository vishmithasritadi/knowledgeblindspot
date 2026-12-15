package com.knowledgeblindspot.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.knowledgeblindspot.dto.OptionResponse;
import com.knowledgeblindspot.dto.QuestionResponse;
import com.knowledgeblindspot.entity.Concept;
import com.knowledgeblindspot.entity.Question;
import com.knowledgeblindspot.exception.ApiException;
import com.knowledgeblindspot.repository.ConceptRepository;
import com.knowledgeblindspot.repository.UserRepository;
import com.knowledgeblindspot.service.DiagnosticQuestionService;

@RestController
@RequestMapping("/api/diagnostics")
public class DiagnosticController {
	private final UserRepository userRepository;
	private final ConceptRepository conceptRepository;
	private final DiagnosticQuestionService diagnosticQuestionService;

	public DiagnosticController(
			UserRepository userRepository,
			ConceptRepository conceptRepository,
			DiagnosticQuestionService diagnosticQuestionService
	) {
		this.userRepository = userRepository;
		this.conceptRepository = conceptRepository;
		this.diagnosticQuestionService = diagnosticQuestionService;
	}

	@GetMapping("/follow-up/{conceptId}")
	public QuestionResponse followUp(@PathVariable Long conceptId, Principal principal) {
		Long learnerId = userRepository.findByEmailIgnoreCase(principal.getName())
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"))
				.getId();
		Concept concept = conceptRepository.findById(conceptId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Concept not found"));
		Question question = diagnosticQuestionService.selectForDiagnosis(learnerId, concept);
		if (question == null) {
			throw new ApiException(HttpStatus.NOT_FOUND, "No unseen diagnostic question is currently available");
		}
		List<OptionResponse> options = question.getOptions().stream()
				.map(option -> new OptionResponse(option.getId(), option.getText()))
				.toList();
		return new QuestionResponse(
				question.getId(),
				question.getPrompt(),
				question.getQuestionType().name(),
				question.getDifficulty().name(),
				options
		);
	}
}
