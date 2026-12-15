package com.knowledgeblindspot.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.knowledgeblindspot.entity.BlindspotDiagnosis;
import com.knowledgeblindspot.exception.ApiException;
import com.knowledgeblindspot.repository.BlindspotDiagnosisRepository;
import com.knowledgeblindspot.repository.UserRepository;

import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {
	private final UserRepository userRepository;
	private final BlindspotDiagnosisRepository diagnosisRepository;

	public RecommendationController(
			UserRepository userRepository,
			BlindspotDiagnosisRepository diagnosisRepository
	) {
		this.userRepository = userRepository;
		this.diagnosisRepository = diagnosisRepository;
	}

	@GetMapping
	public List<Recommendation> recommendations(Principal principal) {
		Long learnerId = userRepository.findByEmailIgnoreCase(principal.getName())
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"))
				.getId();
		return diagnosisRepository.findByLearnerIdOrderByUpdatedAtDesc(learnerId).stream()
				.filter(diagnosis -> "POTENTIAL_BLINDSPOT".equals(diagnosis.getStatus()))
				.map(diagnosis -> new Recommendation(
						diagnosis.getConcept().getId(),
						diagnosis.getConcept().getName(),
						"Revision",
						"Review " + diagnosis.getConcept().getName()
								+ " and complete the linked follow-up question."))
				.toList();
	}

	public record Recommendation(
			Long conceptId,
			String conceptName,
			String type,
			String description
	) {}
}
