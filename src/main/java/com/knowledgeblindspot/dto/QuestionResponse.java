package com.knowledgeblindspot.dto;

import java.util.List;

public record QuestionResponse(
		Long id,
		String prompt,
		String questionType,
		String difficulty,
		List<OptionResponse> options
) {}
