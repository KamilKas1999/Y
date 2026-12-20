package com.kasprzak.kamil.authorization.controller;

import com.kasprzak.kamil.authorization.dto.RegistrationRequest;
import com.kasprzak.kamil.authorization.dto.RegistrationResponse;
import com.kasprzak.kamil.authorization.controller.api.AdminUserApi;
import com.kasprzak.kamil.authorization.mapper.AuthenticationMapper;
import com.kasprzak.kamil.authorization.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AdminUserController implements AdminUserApi {

	private final AuthenticationService authenticationService;
	private final AuthenticationMapper authenticationMapper;

	@Override
	public ResponseEntity<RegistrationResponse> createAdmin(RegistrationRequest request) {
		var userId = authenticationService.registerAdmin(
				request.email(), request.firstName(), request.lastName(), request.password());
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(authenticationMapper.toRegistrationResponse(userId));
	}
}
