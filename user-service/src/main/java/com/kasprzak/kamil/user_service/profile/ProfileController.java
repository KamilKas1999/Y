package com.kasprzak.kamil.user_service.profile;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class ProfileController {

	private final ProfileService profileService;

	// TODO: Resolve the user ID from the authenticated principal to prevent IDOR.
	@GetMapping("/{userId}/profile")
	public ProfileResponse get(@PathVariable UUID userId) {
		return toResponse(profileService.get(userId));
	}

	static ProfileResponse toResponse(Profile profile) {
		return new ProfileResponse(
				profile.getUserId(),
				profile.getDisplayName(),
				profile.getBio(),
				profile.getCreatedAt(),
				profile.getUpdatedAt());
	}
}
