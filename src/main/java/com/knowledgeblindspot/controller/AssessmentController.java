package com.knowledgeblindspot.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.knowledgeblindspot.dto.AssessmentResponse;
import com.knowledgeblindspot.dto.AttemptResponse;
import com.knowledgeblindspot.entity.Assessment;
import com.knowledgeblindspot.service.AssessmentService;

@RestController
@RequestMapping("/api/assessments")
public class AssessmentController {
	private final AssessmentService assessmentService;

	public AssessmentController(AssessmentService assessmentService) {
		this.assessmentService = assessmentService;
	}

	@GetMapping("/subject/{subjectId}")
	public List<AssessmentSummary> list(@PathVariable Long subjectId) {
		return assessmentService.listBySubject(subjectId).stream()
				.map(assessment -> new AssessmentSummary(
						assessment.getId(), assessment.getTitle(), assessment.getInstructions()))
				.toList();
	}

	@GetMapping("/{assessmentId}")
	public AssessmentResponse get(@PathVariable Long assessmentId) {
		return assessmentService.getAssessment(assessmentId);
	}

	public record AssessmentSummary(Long id, String title, String instructions) {}
}
