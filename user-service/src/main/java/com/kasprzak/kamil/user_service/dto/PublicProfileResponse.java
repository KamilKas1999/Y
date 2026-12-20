package com.kasprzak.kamil.user_service.dto;

import java.util.UUID;

public record PublicProfileResponse(
		UUID userId,
		String displayName,
		String bio) {
}
