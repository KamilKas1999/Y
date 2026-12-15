package com.kasprzak.kamil.user_service.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateProfileRequest(
		@NotNull UUID userId,
		@NotBlank @Size(max = 100) String displayName,
		@NotBlank @Size(max = 500) String bio) {
}
