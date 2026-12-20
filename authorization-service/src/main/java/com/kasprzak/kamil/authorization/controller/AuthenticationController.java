package com.kasprzak.kamil.authorization.controller;

import com.kasprzak.kamil.authorization.dto.LoginRequest;
import com.kasprzak.kamil.authorization.dto.LoginResponse;
import com.kasprzak.kamil.authorization.dto.RegistrationRequest;
import com.kasprzak.kamil.authorization.dto.RegistrationResponse;
import com.kasprzak.kamil.authorization.controller.api.AuthenticationApi;
import com.kasprzak.kamil.authorization.mapper.AuthenticationMapper;
import com.kasprzak.kamil.authorization.service.JwtTokenService;
import com.kasprzak.kamil.authorization.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AuthenticationController implements AuthenticationApi {

	private final AuthenticationService authenticationService;
	private final JwtTokenService jwtTokenService;
	private final AuthenticationMapper authenticationMapper;

	@Override
	public LoginResponse login(LoginRequest request) {
		AuthenticationService.AuthenticatedUser user =
				authenticationService.authenticate(request.email(), request.password());
		JwtTokenService.IssuedToken token = jwtTokenService.issue(user.id(), user.role());
		return authenticationMapper.toLoginResponse(user.id(), token);
	}


	@Override
	public ResponseEntity<RegistrationResponse> register(RegistrationRequest request) {
		UUID userId = authenticationService.register(
				request.email(), request.firstName(), request.lastName(), request.password());
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(authenticationMapper.toRegistrationResponse(userId));
	}
}
