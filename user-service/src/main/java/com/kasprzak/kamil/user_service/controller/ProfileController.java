package com.kasprzak.kamil.user_service.controller;

import com.kasprzak.kamil.user_service.controller.api.ProfileApi;
import com.kasprzak.kamil.user_service.dto.PrivateProfileResponse;
import com.kasprzak.kamil.user_service.dto.PublicProfileResponse;
import com.kasprzak.kamil.user_service.mapper.ProfileMapper;
import com.kasprzak.kamil.user_service.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ProfileController implements ProfileApi {

	private final ProfileService profileService;
	private final ProfileMapper profileMapper;

	@Override
	public PublicProfileResponse getPublicProfile(UUID userId) {
		return profileMapper.toPublicResponse(profileService.get(userId));
	}

	@Override
	public PrivateProfileResponse getMyPrivateProfile(Jwt jwt) {
		UUID userId = UUID.fromString(jwt.getSubject());
		return profileMapper.toPrivateResponse(profileService.get(userId));
	}
}
