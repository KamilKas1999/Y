package com.kasprzak.kamil.user_service.exception;

import java.util.UUID;

public class ProfileNotFoundException extends RuntimeException {

	public ProfileNotFoundException(UUID userId) {
		super("Profile not found for user " + userId);
	}
}
