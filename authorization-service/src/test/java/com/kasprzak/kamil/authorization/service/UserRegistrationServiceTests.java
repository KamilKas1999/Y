package com.kasprzak.kamil.authorization.service;

import com.kasprzak.kamil.authorization.entity.Credentials;
import com.kasprzak.kamil.authorization.repository.CredentialsRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class UserRegistrationServiceTests {

	@Autowired
	private UserRegistrationService registrationService;

	@Autowired
	private CredentialsRepository credentialsRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void registersUserWithNormalizedEmailAndEncodedPassword() {
		String email = "user-" + UUID.randomUUID() + "@example.com";
		String password = "test-password";

		UUID credentialsId = registrationService.register(" " + email.toUpperCase() + " ", password);
		Credentials credentials = credentialsRepository.findById(credentialsId).orElseThrow();

		assertEquals(email, credentials.getEmail());
		assertFalse(credentials.getPasswordHash().equals(password));
		assertTrue(passwordEncoder.matches(password, credentials.getPasswordHash()));
		assertTrue(credentialsRepository.existsByEmail(email));
	}

	@Test
	void rejectsDuplicateEmailIgnoringCase() {
		String email = "user-" + UUID.randomUUID() + "@example.com";
		registrationService.register(email, "test-password");

		assertThrows(UserAlreadyExistsException.class,
				() -> registrationService.register(email.toUpperCase(), "another-password"));
	}
}
