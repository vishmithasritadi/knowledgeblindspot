package com.knowledgeblindspot.dto;

import java.math.BigDecimal;

public record EvidenceResponse(
		String evidenceType,
		BigDecimal evidenceValue,
		int observations,
		String evidenceText
) {}
