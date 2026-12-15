package com.kasprzak.kamil.authorization.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistrationRequest(
		@NotBlank @Email @Size(max = 320) String email,
		@NotBlank @Size(max = 100) String firstName,
		@NotBlank @Size(max = 100) String lastName,
		@NotBlank
		@Size(min = 8, message = "Password must be at least 8 characters long")
		@Pattern(
				regexp = ".*[^\\p{L}\\p{N}\\s].*",
				message = "Password must contain at least one special character")
		String password) {
}
