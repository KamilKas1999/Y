package com.kasprzak.kamil.authorization.controller;

import com.kasprzak.kamil.authorization.dto.RegistrationRequest;
import com.kasprzak.kamil.authorization.dto.RegistrationResponse;
import com.kasprzak.kamil.authorization.mapper.AuthenticationMapper;
import com.kasprzak.kamil.authorization.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

	private final AuthenticationService authenticationService;
	private final AuthenticationMapper authenticationMapper;

	@PostMapping
	public ResponseEntity<RegistrationResponse> createAdmin(@Valid @RequestBody RegistrationRequest request) {
		var userId = authenticationService.registerAdmin(
				request.email(), request.firstName(), request.lastName(), request.password());
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(authenticationMapper.toRegistrationResponse(userId));
	}
}
