package com.kasprzak.kamil.user_service.controller;

import com.kasprzak.kamil.user_service.dto.CreateProfileRequest;
import com.kasprzak.kamil.user_service.dto.PrivateProfileResponse;
import com.kasprzak.kamil.user_service.entity.Profile;
import com.kasprzak.kamil.user_service.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/profiles")
@RequiredArgsConstructor
public class InternalProfileController {

	private final ProfileService profileService;

	// Temporary endpoint; profile creation will be triggered by a Kafka event in the future.
	@PostMapping
	public ResponseEntity<PrivateProfileResponse> create(@Valid @RequestBody CreateProfileRequest request) {
		Profile profile = profileService.create(request.userId(), request);
		return ResponseEntity.status(HttpStatus.CREATED).body(ProfileController.toPrivateResponse(profile));
	}
}
