package com.kasprzak.kamil.user_service.profile;

import java.time.Instant;
import java.util.UUID;

public record PrivateProfileResponse(
		UUID userId,
		String displayName,
		String bio,
		Instant createdAt,
		Instant updatedAt) {
}
