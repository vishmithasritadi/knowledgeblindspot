package com.knowledgeblindspot.dto;

import java.util.List;

public record AssessmentResponse(
		Long id,
		Long subjectId,
		String title,
		String instructions,
		List<QuestionResponse> questions
) {}
