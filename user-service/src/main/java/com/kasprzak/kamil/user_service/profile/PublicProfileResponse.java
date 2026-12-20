package com.kasprzak.kamil.user_service.profile;

import java.util.UUID;

public record PublicProfileResponse(
		UUID userId,
		String displayName,
		String bio) {
}
