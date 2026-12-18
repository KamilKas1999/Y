package com.kasprzak.kamil.authorization.controller;

import com.kasprzak.kamil.authorization.client.UserProfileClient;
import com.kasprzak.kamil.authorization.service.AuthenticationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthenticationControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuthenticationService authenticationService;

	@MockitoBean
	private UserProfileClient userProfileClient;

	@Test
	void logsInWithValidCredentialsWithoutAuthenticationOrCsrfToken() throws Exception {
		String email = "user-" + UUID.randomUUID() + "@example.com";
		UUID userId = authenticationService.register(email, "Test", "User", "test-password");

		mockMvc.perform(post("/api/v1/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"%s","password":"test-password"}
								""".formatted(email)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(userId.toString()))
				.andExpect(jsonPath("$.token.accessToken").isNotEmpty())
				.andExpect(jsonPath("$.token.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.token.expiresIn").value(900));
	}

	@Test
	void requiresValidJwtForOtherEndpoints() throws Exception {
		mockMvc.perform(get("/api/v1/protected-resource"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/api/v1/protected-resource")
						.header("Authorization", "Bearer invalid-token"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void acceptsLoginJwtForAuthenticatedRequests() throws Exception {
		String email = "user-" + UUID.randomUUID() + "@example.com";
		authenticationService.register(email, "Test", "User", "test-password");

		String token = mockMvc.perform(post("/api/v1/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"%s","password":"test-password"}
								""".formatted(email)))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();
		String accessToken = token.replaceAll("(?s).*\"token\":\\{\"accessToken\":\"([^\"]+)\".*", "$1");

		mockMvc.perform(get("/api/v1/protected-resource")
						.header("Authorization", "Bearer " + accessToken))
				.andExpect(status().isNotFound());
	}

	@Test
	void rejectsInvalidCredentials() throws Exception {
		mockMvc.perform(post("/api/v1/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"unknown@example.com","password":"wrong-password"}
								"""))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Invalid email or password"));
	}

	@Test
	void validatesLoginRequest() throws Exception {
		mockMvc.perform(post("/api/v1/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"not-an-email","firstName":"Jane","lastName":"Doe","password":"test-password"}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").exists());
	}

	@Test
	void registersUserWithValidPassword() throws Exception {
		String email = "user-" + UUID.randomUUID() + "@example.com";

		mockMvc.perform(post("/api/v1/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"%s","firstName":"Jane","lastName":"Doe","password":"strong-pass1"}
								""".formatted(email)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNotEmpty());

		verify(userProfileClient).createProfile(any(UUID.class), eq("Jane Doe"));
	}

	@Test
	void rejectsRegistrationPasswordWithoutSpecialCharacter() throws Exception {
		mockMvc.perform(post("/api/v1/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"user@example.com","firstName":"Jane","lastName":"Doe","password":"password123"}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Password must contain at least one special character"));
	}

	@Test
	void rejectsRegistrationPasswordShorterThanEightCharacters() throws Exception {
		mockMvc.perform(post("/api/v1/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"user@example.com","firstName":"Jane","lastName":"Doe","password":"abc-123"}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Password must be at least 8 characters long"));
	}

	@Test
	void servesSwaggerUiAndApiDocsWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/swagger-ui/index.html"))
				.andExpect(status().isOk());

		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk());
	}
}
