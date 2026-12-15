package com.knowledgeblindspot.dto;

public record ConceptResponse(
		Long id,
		Long subjectId,
		String name,
		String description,
		String difficulty,
		boolean active
) {
}
