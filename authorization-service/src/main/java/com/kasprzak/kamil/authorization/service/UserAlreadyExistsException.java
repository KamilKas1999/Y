package com.kasprzak.kamil.authorization.service;

public class UserAlreadyExistsException extends RuntimeException {

	public UserAlreadyExistsException(String email) {
		super("A user with email '%s' already exists".formatted(email));
	}
}
