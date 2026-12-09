package com.kasprzak.kamil.authorization.controller;

import com.kasprzak.kamil.authorization.dto.RegistrationRequest;
import com.kasprzak.kamil.authorization.dto.RegistrationResponse;
import com.kasprzak.kamil.authorization.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@PostMapping
	public ResponseEntity<RegistrationResponse> register(@RequestBody RegistrationRequest request) {
		UUID userId = userService.register(request.email(), request.password());
		return ResponseEntity.status(HttpStatus.CREATED).body(new RegistrationResponse(userId));
	}
}
