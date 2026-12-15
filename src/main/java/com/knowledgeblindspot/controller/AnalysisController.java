package com.knowledgeblindspot.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.knowledgeblindspot.dto.DiagnosisResponse;
import com.knowledgeblindspot.dto.EvidenceResponse;
import com.knowledgeblindspot.entity.BlindspotDiagnosis;
import com.knowledgeblindspot.entity.DiagnosticEvidence;
import com.knowledgeblindspot.exception.ApiException;
import com.knowledgeblindspot.repository.BlindspotDiagnosisRepository;
import com.knowledgeblindspot.repository.DiagnosticEvidenceRepository;
import com.knowledgeblindspot.repository.UserRepository;

import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/analysis")
public class AnalysisController {
	private final UserRepository userRepository;
	private final BlindspotDiagnosisRepository diagnosisRepository;
	private final DiagnosticEvidenceRepository evidenceRepository;

	public AnalysisController(
			UserRepository userRepository,
			BlindspotDiagnosisRepository diagnosisRepository,
			DiagnosticEvidenceRepository evidenceRepository
	) {
		this.userRepository = userRepository;
		this.diagnosisRepository = diagnosisRepository;
		this.evidenceRepository = evidenceRepository;
	}

	@GetMapping("/diagnoses")
	public List<DiagnosisResponse> diagnoses(Principal principal) {
		Long learnerId = learnerId(principal);
		return diagnosisRepository.findByLearnerIdOrderByUpdatedAtDesc(learnerId).stream()
				.map(this::toDiagnosis)
				.toList();
	}

	@GetMapping("/diagnoses/{conceptId}")
	public DiagnosisResponse diagnosis(@PathVariable Long conceptId, Principal principal) {
		Long learnerId = learnerId(principal);
		BlindspotDiagnosis diagnosis = diagnosisRepository.findByLearnerIdAndConceptId(learnerId, conceptId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No diagnosis for this concept"));
		return toDiagnosis(diagnosis);
	}

	@GetMapping("/progress")
	public Map<String, Object> progress(Principal principal) {
		Long learnerId = learnerId(principal);
		List<DiagnosticEvidence> evidence = evidenceRepository.findByLearnerIdOrderByRecordedAtDesc(learnerId);
		return Map.of(
				"evidenceCount", evidence.size(),
				"potentialBlindspots", diagnosisRepository.findByLearnerIdOrderByUpdatedAtDesc(learnerId).stream()
						.filter(d -> "POTENTIAL_BLINDSPOT".equals(d.getStatus()))
						.count()
		);
	}

	private Long learnerId(Principal principal) {
		return userRepository.findByEmailIgnoreCase(principal.getName())
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"))
				.getId();
	}

	private DiagnosisResponse toDiagnosis(BlindspotDiagnosis diagnosis) {
		List<EvidenceResponse> evidence = evidenceRepository
				.findByLearnerIdAndConceptIdOrderByRecordedAtDesc(diagnosis.getLearner().getId(), diagnosis.getConcept().getId())
				.stream()
				.map(item -> new EvidenceResponse(
						item.getEvidenceType(),
						item.getEvidenceValue(),
						item.getObservations(),
						item.getEvidenceText()))
				.toList();
		return new DiagnosisResponse(
				diagnosis.getId(),
				diagnosis.getConcept().getId(),
				diagnosis.getConcept().getName(),
				diagnosis.getScore(),
				diagnosis.getStatus(),
				diagnosis.getLimitations(),
				evidence
		);
	}
}
