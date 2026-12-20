package com.kasprzak.kamil.user_service.controller.api;

import com.kasprzak.kamil.user_service.dto.ErrorResponse;
import com.kasprzak.kamil.user_service.dto.PrivateProfileResponse;
import com.kasprzak.kamil.user_service.dto.PublicProfileResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.UUID;

@Tag(name = "Profiles", description = "Read user profiles")
@RequestMapping("/api/v1/users")
public interface ProfileApi {

	@Operation(
			summary = "Get a user's public profile",
			description = "Returns the public profile fields. A valid JWT is required.",
			security = @SecurityRequirement(name = "bearerAuth"))
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Profile found",
					content = @Content(
							schema = @Schema(implementation = PublicProfileResponse.class),
							examples = @ExampleObject(name = "publicProfile", value = """
									{
									  "userId": "6e4393d9-f4e0-4dd7-8bee-3b4ec74175cf",
									  "displayName": "Jane Doe",
									  "bio": "Hello, I am Jane."
									}
									"""))),
			@ApiResponse(responseCode = "401", description = "Authentication required"),
			@ApiResponse(responseCode = "404", description = "Profile not found",
					content = @Content(
							schema = @Schema(implementation = ErrorResponse.class),
							examples = @ExampleObject(value = """
									{"message": "Profile not found for user 6e4393d9-f4e0-4dd7-8bee-3b4ec74175cf"}
									""")))
	})
	@GetMapping("/{userId}/profile")
	PublicProfileResponse getPublicProfile(
			@Parameter(description = "User UUID", example = "6e4393d9-f4e0-4dd7-8bee-3b4ec74175cf")
			@PathVariable UUID userId);

	@Operation(
			summary = "Get the authenticated user's private profile",
			security = @SecurityRequirement(name = "bearerAuth"))
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Profile found",
					content = @Content(
							schema = @Schema(implementation = PrivateProfileResponse.class),
							examples = @ExampleObject(name = "privateProfile", value = """
									{
									  "userId": "6e4393d9-f4e0-4dd7-8bee-3b4ec74175cf",
									  "displayName": "Jane Doe",
									  "bio": "Hello, I am Jane.",
									  "createdAt": "2026-12-20T10:15:30Z",
									  "updatedAt": "2026-12-20T10:15:30Z"
									}
									"""))),
			@ApiResponse(responseCode = "401", description = "Authentication required"),
			@ApiResponse(responseCode = "404", description = "Profile not found",
					content = @Content(
							schema = @Schema(implementation = ErrorResponse.class),
							examples = @ExampleObject(value = """
									{"message": "Profile not found for user 6e4393d9-f4e0-4dd7-8bee-3b4ec74175cf"}
									""")))
	})
	@GetMapping("/me/profile")
	PrivateProfileResponse getMyPrivateProfile(@AuthenticationPrincipal Jwt jwt);
}
