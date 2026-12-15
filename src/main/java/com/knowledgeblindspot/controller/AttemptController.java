package com.knowledgeblindspot.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.knowledgeblindspot.dto.AttemptResponse;
import com.knowledgeblindspot.dto.SubmissionRequest;
import com.knowledgeblindspot.service.AssessmentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/attempts")
public class AttemptController {
	private final AssessmentService assessmentService;

	public AttemptController(AssessmentService assessmentService) {
		this.assessmentService = assessmentService;
	}

	@PostMapping("/assessment/{assessmentId}")
	@ResponseStatus(HttpStatus.CREATED)
	public AttemptResponse start(@PathVariable Long assessmentId, Principal principal) {
		return assessmentService.startAssessment(assessmentId, principal.getName());
	}

	@PostMapping("/{attemptId}/submit")
	public AttemptResponse submit(
			@PathVariable Long attemptId,
			@Valid @RequestBody SubmissionRequest request,
			Principal principal
	) {
		return assessmentService.submitAttempt(attemptId, request, principal.getName());
	}

	@GetMapping
	public List<AttemptResponse> history(Principal principal) {
		return assessmentService.history(principal.getName());
	}
}
