package com.kasprzak.kamil.authorization.controller.api;

import com.kasprzak.kamil.authorization.dto.ErrorResponse;
import com.kasprzak.kamil.authorization.dto.RegistrationRequest;
import com.kasprzak.kamil.authorization.dto.RegistrationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Administration", description = "Administrator user management")
@RequestMapping("/api/v1/admin/users")
public interface AdminUserApi {

	@Operation(
			summary = "Create an administrator",
			security = @SecurityRequirement(name = "bearerAuth"))
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Administrator created",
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
			@ApiResponse(responseCode = "401", description = "Authentication required"),
			@ApiResponse(responseCode = "403", description = "Administrator role required"),
			@ApiResponse(responseCode = "409", description = "User already exists",
					content = @Content(
							schema = @Schema(implementation = ErrorResponse.class),
							examples = @ExampleObject(value = """
									{"message": "User already exists"}
									""")))
	})
	@PostMapping
	ResponseEntity<RegistrationResponse> createAdmin(
			@Valid @org.springframework.web.bind.annotation.RequestBody
			@io.swagger.v3.oas.annotations.parameters.RequestBody(
					description = "Administrator account details",
					content = @Content(
							schema = @Schema(implementation = RegistrationRequest.class),
							examples = @ExampleObject(value = """
									{
									  "email": "admin@example.com",
									  "firstName": "Alex",
									  "lastName": "Admin",
									  "password": "strong-pass1!"
									}
									"""))) RegistrationRequest request);
}
