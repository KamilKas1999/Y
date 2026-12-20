package com.kasprzak.kamil.authorization.service;

import com.kasprzak.kamil.authorization.client.UserProfileClient;
import com.kasprzak.kamil.authorization.entity.Credentials;
import com.kasprzak.kamil.authorization.entity.UserRole;
import com.kasprzak.kamil.authorization.exception.InvalidCredentialsException;
import com.kasprzak.kamil.authorization.exception.InvalidRegistrationException;
import com.kasprzak.kamil.authorization.exception.UserAlreadyExistsException;
import com.kasprzak.kamil.authorization.repository.CredentialsRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

	private final CredentialsRepository credentialsRepository;
	private final PasswordEncoder passwordEncoder;
	private final UserProfileClient userProfileClient;

	@Override
	@Transactional
	public UUID register(String email, String firstName, String lastName, String rawPassword) {
		return createAccount(email, firstName, lastName, rawPassword, UserRole.USER);
	}

	@Override
	@Transactional
	public UUID registerAdmin(String email, String firstName, String lastName, String rawPassword) {
		return createAccount(email, firstName, lastName, rawPassword, UserRole.ADMIN);
	}

	private UUID createAccount(String email, String firstName, String lastName, String rawPassword, UserRole role) {
		if (email == null || email.isBlank()) {
			throw new InvalidRegistrationException("Email must not be blank");
		}
		if (firstName == null || firstName.isBlank()) {
			throw new InvalidRegistrationException("First name must not be blank");
		}
		if (lastName == null || lastName.isBlank()) {
			throw new InvalidRegistrationException("Last name must not be blank");
		}
		if (rawPassword == null || rawPassword.isEmpty()) {
			throw new InvalidRegistrationException("Password must not be empty");
		}

		String normalizedEmail = normalizeEmail(email);
		String displayName = firstName.trim() + " " + lastName.trim();
		if (normalizedEmail.length() > 320) {
			throw new InvalidRegistrationException("Email must not exceed 320 characters");
		}
		if (displayName.length() > 100) {
			throw new InvalidRegistrationException("First and last name must not exceed 100 characters combined");
		}
		if (credentialsRepository.existsByEmail(normalizedEmail)) {
			throw new UserAlreadyExistsException(normalizedEmail);
		}

		String passwordHash = passwordEncoder.encode(rawPassword);
		Credentials credentials;
		try {
			credentials = credentialsRepository.saveAndFlush(
					new Credentials(normalizedEmail, passwordHash, role));
		} catch (DataIntegrityViolationException exception) {
			if (isEmailUniqueConstraintViolation(exception)) {
				throw new UserAlreadyExistsException(normalizedEmail);
			}
			throw exception;
		}

		// Temporary synchronous call; replace with a Kafka event when messaging is introduced.
		userProfileClient.createProfile(credentials.getId(), displayName);
		return credentials.getId();
	}

	@Override
	@Transactional(readOnly = true)
	public AuthenticatedUser authenticate(String email, String rawPassword) {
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

		return new AuthenticatedUser(credentials.getId(), credentials.getRole());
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
