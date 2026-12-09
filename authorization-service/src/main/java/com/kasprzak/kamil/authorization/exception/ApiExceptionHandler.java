package com.kasprzak.kamil.authorization.exception;

import com.kasprzak.kamil.authorization.dto.ErrorResponse;
import com.kasprzak.kamil.authorization.service.UserAlreadyExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(UserAlreadyExistsException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public ErrorResponse handleUserAlreadyExists(UserAlreadyExistsException exception) {
		return new ErrorResponse(exception.getMessage());
	}

	@ExceptionHandler(IllegalArgumentException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponse handleInvalidRequest(IllegalArgumentException exception) {
		return new ErrorResponse(exception.getMessage());
	}
}
