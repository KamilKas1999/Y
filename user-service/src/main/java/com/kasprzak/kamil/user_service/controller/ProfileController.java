package com.kasprzak.kamil.user_service.controller;

import com.kasprzak.kamil.user_service.dto.PrivateProfileResponse;
import com.kasprzak.kamil.user_service.dto.PublicProfileResponse;
import com.kasprzak.kamil.user_service.entity.Profile;
import com.kasprzak.kamil.user_service.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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

	@GetMapping("/{userId}/profile")
	public PublicProfileResponse getPublicProfile(@PathVariable UUID userId) {
		return toPublicResponse(profileService.get(userId));
	}

	@GetMapping("/me/profile")
	public PrivateProfileResponse getMyPrivateProfile(@AuthenticationPrincipal Jwt jwt) {
		UUID userId = UUID.fromString(jwt.getSubject());
		return toPrivateResponse(profileService.get(userId));
	}

	static PublicProfileResponse toPublicResponse(Profile profile) {
		return new PublicProfileResponse(
				profile.getUserId(),
				profile.getDisplayName(),
				profile.getBio());
	}

	static PrivateProfileResponse toPrivateResponse(Profile profile) {
		return new PrivateProfileResponse(
				profile.getUserId(),
				profile.getDisplayName(),
				profile.getBio(),
				profile.getCreatedAt(),
				profile.getUpdatedAt());
	}
}
