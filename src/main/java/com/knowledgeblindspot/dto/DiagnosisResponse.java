package com.knowledgeblindspot.dto;

import java.math.BigDecimal;
import java.util.List;

public record DiagnosisResponse(
		Long id,
		Long conceptId,
		String conceptName,
		BigDecimal score,
		String status,
		String limitations,
		List<EvidenceResponse> evidence
) {}
