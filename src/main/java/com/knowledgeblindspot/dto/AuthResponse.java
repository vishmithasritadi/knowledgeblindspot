package com.knowledgeblindspot.dto;

public record AuthResponse(
		String accessToken,
		String tokenType,
		UserResponse user
) {
}
