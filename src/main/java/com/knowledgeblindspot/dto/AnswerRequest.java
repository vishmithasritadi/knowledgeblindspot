package com.knowledgeblindspot.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AnswerRequest(
		@NotNull Long questionId,
		@NotNull Long selectedOptionId,
		@Min(1) @Max(5) int confidence
) {}
