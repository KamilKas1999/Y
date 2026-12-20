package com.kasprzak.kamil.authorization.service;

import com.kasprzak.kamil.authorization.entity.Credentials;
import com.kasprzak.kamil.authorization.entity.UserRole;
import com.kasprzak.kamil.authorization.client.UserProfileClient;
import com.kasprzak.kamil.authorization.exception.InvalidCredentialsException;
import com.kasprzak.kamil.authorization.exception.InvalidRegistrationException;
import com.kasprzak.kamil.authorization.exception.UserAlreadyExistsException;
import com.kasprzak.kamil.authorization.repository.CredentialsRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
class AuthenticationServiceTests {

	@Autowired
	private AuthenticationService authenticationService;

	@Autowired
	private CredentialsRepository credentialsRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@MockitoBean
	private UserProfileClient userProfileClient;

	@Test
	void authenticatesUserWithNormalizedEmail() {
		String email = "user-" + UUID.randomUUID() + "@example.com";
		UUID userId = authenticationService.register(email, "Test", "User", "test-password");

		AuthenticationService.AuthenticatedUser authenticatedUser =
				authenticationService.authenticate(" " + email.toUpperCase() + " ",
				"test-password");

		assertEquals(userId, authenticatedUser.id());
		assertEquals(UserRole.USER, authenticatedUser.role());
	}

	@Test
	void rejectsIncorrectPassword() {
		String email = "user-" + UUID.randomUUID() + "@example.com";
		authenticationService.register(email, "Test", "User", "test-password");

		assertThrows(InvalidCredentialsException.class,
				() -> authenticationService.authenticate(email, "wrong-password"));
	}

	@Test
	void registersUserWithNormalizedEmailAndEncodedPassword() {
		String email = "user-" + UUID.randomUUID() + "@example.com";
		String password = "test-password";

		UUID credentialsId = authenticationService.register(" " + email.toUpperCase() + " ",
				"Test", "User", password);
		Credentials credentials = credentialsRepository.findById(credentialsId).orElseThrow();

		assertEquals(email, credentials.getEmail());
		assertEquals(UserRole.USER, credentials.getRole());
		assertFalse(credentials.getPasswordHash().equals(password));
		assertTrue(passwordEncoder.matches(password, credentials.getPasswordHash()));
		assertTrue(credentialsRepository.existsByEmail(email));
	}

	@Test
	void registersAdminWithAdminRole() {
		String email = "admin-" + UUID.randomUUID() + "@example.com";

		UUID credentialsId = authenticationService.registerAdmin(email, "Admin", "User", "test-password");
		Credentials credentials = credentialsRepository.findById(credentialsId).orElseThrow();

		assertEquals(UserRole.ADMIN, credentials.getRole());
	}

	@Test
	void callsUserServiceToCreateProfileWithFullName() {
		String email = "user-" + UUID.randomUUID() + "@example.com";

		UUID userId = authenticationService.register(email, "Jane", "Doe", "test-password");

		org.mockito.Mockito.verify(userProfileClient).createProfile(userId, "Jane Doe");
	}

	@Test
	void rejectsBlankEmailDuringRegistration() {
		assertThrows(InvalidRegistrationException.class,
				() -> authenticationService.register(" ", "Test", "User", "test-password"));
	}

	@Test
	void rejectsCombinedNameLongerThanProfileDisplayNameLimit() {
		assertThrows(InvalidRegistrationException.class,
				() -> authenticationService.register("user@example.com", "A".repeat(50),
						"B".repeat(50), "test-password"));
	}

	@Test
	void rejectsDuplicateEmailIgnoringCase() {
		String email = "user-" + UUID.randomUUID() + "@example.com";
		authenticationService.register(email, "Test", "User", "test-password");

		assertThrows(UserAlreadyExistsException.class,
				() -> authenticationService.register(email.toUpperCase(), "Test", "User", "another-password"));
	}

	@Test
	void databaseRejectsDuplicateEmail() {
		String email = "user-" + UUID.randomUUID() + "@example.com";
		authenticationService.register(email, "Test", "User", "test-password");

		assertThrows(DataIntegrityViolationException.class,
				() -> credentialsRepository.saveAndFlush(
						new Credentials(email, passwordEncoder.encode("another-password"))));
	}

	@Test
	void translatesEmailUniqueConstraintViolationToUserAlreadyExists() {
		CredentialsRepository repository = mock(CredentialsRepository.class);
		PasswordEncoder encoder = mock(PasswordEncoder.class);
		String email = "user-" + UUID.randomUUID() + "@example.com";
		when(repository.existsByEmail(email)).thenReturn(false);
		when(encoder.encode("test-password")).thenReturn("encoded-password");
		ConstraintViolationException constraintViolation =
				new ConstraintViolationException("duplicate email", null, "uk_credentials_email");
		when(repository.saveAndFlush(any(Credentials.class)))
				.thenThrow(new DataIntegrityViolationException("duplicate email", constraintViolation));

		AuthenticationService service = new AuthenticationServiceImpl(repository, encoder, userProfileClient);

		assertThrows(UserAlreadyExistsException.class,
				() -> service.register(email, "Test", "User", "test-password"));
	}

	@Test
	void rejectsUnknownEmail() {
		assertThrows(InvalidCredentialsException.class,
				() -> authenticationService.authenticate("unknown-" + UUID.randomUUID() + "@example.com",
						"test-password"));
	}
}
