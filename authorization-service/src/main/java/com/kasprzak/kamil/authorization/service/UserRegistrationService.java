package com.kasprzak.kamil.authorization.service;

import com.kasprzak.kamil.authorization.entity.Credentials;
import com.kasprzak.kamil.authorization.repository.CredentialsRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
public class UserRegistrationService {

	private final CredentialsRepository credentialsRepository;
	private final PasswordEncoder passwordEncoder;

	public UserRegistrationService(CredentialsRepository credentialsRepository, PasswordEncoder passwordEncoder) {
		this.credentialsRepository = credentialsRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public UUID register(String email, String rawPassword) {
		if (email == null || email.isBlank()) {
			throw new IllegalArgumentException("Email must not be blank");
		}
		if (rawPassword == null || rawPassword.isEmpty()) {
			throw new IllegalArgumentException("Password must not be empty");
		}

		String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
		if (normalizedEmail.length() > 320) {
			throw new IllegalArgumentException("Email must not exceed 320 characters");
		}
		if (credentialsRepository.existsByEmail(normalizedEmail)) {
			throw new UserAlreadyExistsException(normalizedEmail);
		}

		String passwordHash = passwordEncoder.encode(rawPassword);
		Credentials credentials = credentialsRepository.save(new Credentials(normalizedEmail, passwordHash));
		return credentials.getId();
	}
}
