package com.kasprzak.kamil.authorization.service;

import com.kasprzak.kamil.authorization.entity.UserRole;

import java.util.UUID;

public interface AuthenticationService {

	UUID register(String email, String firstName, String lastName, String rawPassword);

	UUID registerAdmin(String email, String firstName, String lastName, String rawPassword);

	AuthenticatedUser authenticate(String email, String rawPassword);

	record AuthenticatedUser(UUID id, UserRole role) {
	}
}
