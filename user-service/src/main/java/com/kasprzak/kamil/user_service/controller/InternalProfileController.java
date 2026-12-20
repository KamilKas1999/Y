package com.kasprzak.kamil.user_service.controller;

import com.kasprzak.kamil.user_service.controller.api.InternalProfileApi;
import com.kasprzak.kamil.user_service.dto.CreateProfileRequest;
import com.kasprzak.kamil.user_service.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class InternalProfileController implements InternalProfileApi {

	private final ProfileService profileService;

	// Temporary endpoint; profile creation will be triggered by a Kafka event in the future.
	@Override
	public ResponseEntity<Void> create(CreateProfileRequest request) {
		profileService.create(request.userId(), request);
		return ResponseEntity.status(HttpStatus.CREATED).build();
	}
}
