package com.knowledgeblindspot.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record AttemptResponse(
		Long id,
		Long assessmentId,
		String status,
		BigDecimal score,
		Integer correctCount,
		Integer totalCount,
		Instant startedAt,
		Instant submittedAt
) {}
