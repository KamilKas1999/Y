package com.kasprzak.kamil.user_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ProfileExceptionHandler {

	@ExceptionHandler(ProfileNotFoundException.class)
	public ResponseEntity<Map<String, String>> handleNotFound(ProfileNotFoundException exception) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", exception.getMessage()));
	}

	@ExceptionHandler(ProfileAlreadyExistsException.class)
	public ResponseEntity<Map<String, String>> handleAlreadyExists(ProfileAlreadyExistsException exception) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", exception.getMessage()));
	}
}
