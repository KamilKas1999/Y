package com.kasprzak.kamil.authorization.controller.api;

import com.kasprzak.kamil.authorization.dto.ErrorResponse;
import com.kasprzak.kamil.authorization.dto.LoginRequest;
import com.kasprzak.kamil.authorization.dto.LoginResponse;
import com.kasprzak.kamil.authorization.dto.RegistrationRequest;
import com.kasprzak.kamil.authorization.dto.RegistrationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Authentication", description = "User authentication and registration")
@RequestMapping("/api/v1/auth")
public interface AuthenticationApi {

	@Operation(summary = "Log in and receive a JWT")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Authentication successful",
					content = @Content(
							schema = @Schema(implementation = LoginResponse.class),
							examples = @ExampleObject(name = "loginResponse", value = """
									{
									  "id": "6e4393d9-f4e0-4dd7-8bee-3b4ec74175cf",
									  "token": {
									    "accessToken": "eyJhbGciOiJIUzI1NiJ9.example.signature",
									    "tokenType": "Bearer",
									    "expiresIn": 900
									  }
									}
									"""))),
			@ApiResponse(responseCode = "400", description = "Request validation failed",
					content = @Content(
							schema = @Schema(implementation = ErrorResponse.class),
							examples = @ExampleObject(value = """
									{"message": "must be a well-formed email address"}
									"""))),
			@ApiResponse(responseCode = "401", description = "Invalid credentials",
					content = @Content(
							schema = @Schema(implementation = ErrorResponse.class),
							examples = @ExampleObject(value = """
									{"message": "Invalid email or password"}
									""")))
	})
	@PostMapping("/login")
	LoginResponse login(
			@Valid @org.springframework.web.bind.annotation.RequestBody
			@io.swagger.v3.oas.annotations.parameters.RequestBody(
					description = "User credentials",
					content = @Content(
							schema = @Schema(implementation = LoginRequest.class),
							examples = @ExampleObject(name = "loginRequest", value = """
									{"email": "jane.doe@example.com", "password": "strong-pass1!"}
									"""))) LoginRequest request);

	@Operation(summary = "Register a user")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "User registered",
					content = @Content(
							schema = @Schema(implementation = RegistrationResponse.class),
							examples = @ExampleObject(value = """
									{"id": "6e4393d9-f4e0-4dd7-8bee-3b4ec74175cf"}
									"""))),
			@ApiResponse(responseCode = "400", description = "Request validation failed",
					content = @Content(
							schema = @Schema(implementation = ErrorResponse.class),
							examples = @ExampleObject(value = """
									{"message": "Password must contain at least one special character"}
									"""))),
			@ApiResponse(responseCode = "409", description = "User already exists",
					content = @Content(
							schema = @Schema(implementation = ErrorResponse.class),
							examples = @ExampleObject(value = """
									{"message": "User already exists"}
									""")))
	})
	@PostMapping("/register")
	ResponseEntity<RegistrationResponse> register(
			@Valid @org.springframework.web.bind.annotation.RequestBody
			@io.swagger.v3.oas.annotations.parameters.RequestBody(
					description = "New user details",
					content = @Content(
							schema = @Schema(implementation = RegistrationRequest.class),
							examples = @ExampleObject(value = """
									{
									  "email": "jane.doe@example.com",
									  "firstName": "Jane",
									  "lastName": "Doe",
									  "password": "strong-pass1!"
									}
									"""))) RegistrationRequest request);
}
