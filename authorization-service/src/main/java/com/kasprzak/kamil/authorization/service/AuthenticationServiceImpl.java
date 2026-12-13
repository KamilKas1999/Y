package com.kasprzak.kamil.authorization.service;

import com.kasprzak.kamil.authorization.entity.Credentials;
import com.kasprzak.kamil.authorization.exception.InvalidCredentialsException;
import com.kasprzak.kamil.authorization.exception.InvalidRegistrationException;
import com.kasprzak.kamil.authorization.exception.UserAlreadyExistsException;
import com.kasprzak.kamil.authorization.repository.CredentialsRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

	private final CredentialsRepository credentialsRepository;
	private final PasswordEncoder passwordEncoder;

	public AuthenticationServiceImpl(CredentialsRepository credentialsRepository, PasswordEncoder passwordEncoder) {
		this.credentialsRepository = credentialsRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional
	public UUID register(String email, String rawPassword) {
		if (email == null || email.isBlank()) {
			throw new InvalidRegistrationException("Email must not be blank");
		}
		if (rawPassword == null || rawPassword.isEmpty()) {
			throw new InvalidRegistrationException("Password must not be empty");
		}

		String normalizedEmail = normalizeEmail(email);
		if (normalizedEmail.length() > 320) {
			throw new InvalidRegistrationException("Email must not exceed 320 characters");
		}
		if (credentialsRepository.existsByEmail(normalizedEmail)) {
			throw new UserAlreadyExistsException(normalizedEmail);
		}

		String passwordHash = passwordEncoder.encode(rawPassword);
		try {
			Credentials credentials = credentialsRepository.saveAndFlush(
					new Credentials(normalizedEmail, passwordHash));
			return credentials.getId();
		} catch (DataIntegrityViolationException exception) {
			if (isEmailUniqueConstraintViolation(exception)) {
				throw new UserAlreadyExistsException(normalizedEmail);
			}
			throw exception;
		}
	}

	@Override
	@Transactional(readOnly = true)
	public UUID authenticate(String email, String rawPassword) {
		if (email == null || email.isBlank()) {
			throw new InvalidCredentialsException();
		}
		if (rawPassword == null || rawPassword.isEmpty()) {
			throw new InvalidCredentialsException();
		}

		String normalizedEmail = normalizeEmail(email);
		Credentials credentials = credentialsRepository.findByEmail(normalizedEmail)
				.filter(user -> passwordEncoder.matches(rawPassword, user.getPasswordHash()))
				.orElseThrow(InvalidCredentialsException::new);

		return credentials.getId();
	}

	private String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

	private boolean isEmailUniqueConstraintViolation(Throwable exception) {
		Throwable cause = exception;
		while (cause != null) {
			if (cause instanceof ConstraintViolationException constraintViolation) {
				return "uk_credentials_email".equalsIgnoreCase(constraintViolation.getConstraintName());
			}
			cause = cause.getCause();
		}
		return false;
	}
}
