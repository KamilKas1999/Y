package com.kasprzak.kamil.user_service.controller.api;

import com.kasprzak.kamil.user_service.dto.CreateProfileRequest;
import com.kasprzak.kamil.user_service.dto.ErrorResponse;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Internal profiles", description = "Service-to-service profile operations")
@RequestMapping("/internal/v1/profiles")
public interface InternalProfileApi {

	@Operation(
			summary = "Create a user profile",
			description = "Internal endpoint intended for service-to-service use.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Profile created"),
			@ApiResponse(responseCode = "400", description = "Request validation failed",
					content = @Content(
							schema = @Schema(implementation = ErrorResponse.class),
							examples = @ExampleObject(value = """
									{"message": "must not be null"}
									"""))),
			@ApiResponse(responseCode = "409", description = "Profile already exists",
					content = @Content(
							schema = @Schema(implementation = ErrorResponse.class),
							examples = @ExampleObject(value = """
									{"message": "Profile already exists for user 6e4393d9-f4e0-4dd7-8bee-3b4ec74175cf"}
									""")))
	})
	@PostMapping
	ResponseEntity<Void> create(
			@Valid @org.springframework.web.bind.annotation.RequestBody
			@io.swagger.v3.oas.annotations.parameters.RequestBody(
					description = "Profile data for the newly registered user",
					content = @Content(
							schema = @Schema(implementation = CreateProfileRequest.class),
							examples = @ExampleObject(name = "createProfileRequest", value = """
									{
									  "userId": "6e4393d9-f4e0-4dd7-8bee-3b4ec74175cf",
									  "displayName": "Jane Doe",
									  "bio": "Hello, I am Jane."
									}
									"""))) CreateProfileRequest request);
}
