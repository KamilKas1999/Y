package com.kasprzak.kamil.user_service.controller;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProfileControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@Value("${security.jwt.secret}")
	private String jwtSecret;

	@Test
	void createsAndGetsProfile() throws Exception {
		UUID userId = UUID.randomUUID();

		mockMvc.perform(post("/internal/v1/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "userId": "%s",
								  "displayName": "Kamil",
								  "bio": "Backend developer"
								}
								""".formatted(userId)))
				.andExpect(status().isCreated())
				.andExpect(content().string(""));

		mockMvc.perform(get("/api/v1/users/{userId}/profile", userId)
						.header("Authorization", bearerToken(UUID.randomUUID())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.bio").value("Backend developer"))
				.andExpect(jsonPath("$.createdAt").doesNotExist())
				.andExpect(jsonPath("$.updatedAt").doesNotExist());

		mockMvc.perform(get("/api/v1/users/me/profile")
						.header("Authorization", bearerToken(userId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.userId").value(userId.toString()))
				.andExpect(jsonPath("$.bio").value("Backend developer"))
				.andExpect(jsonPath("$.createdAt").exists())
				.andExpect(jsonPath("$.updatedAt").exists());
	}

	@Test
	void returnsNotFoundForMissingProfile() throws Exception {
		UUID userId = UUID.randomUUID();
		mockMvc.perform(get("/api/v1/users/me/profile")
						.header("Authorization", bearerToken(userId)))
				.andExpect(status().isNotFound());
	}

	@Test
	void requiresValidJwtForProfileRequests() throws Exception {
		mockMvc.perform(get("/api/v1/users/{userId}/profile", UUID.randomUUID()))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/api/v1/users/{userId}/profile", UUID.randomUUID())
						.header("Authorization", "Bearer invalid-token"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/api/v1/users/{userId}/profile", UUID.randomUUID())
						.header("Authorization", bearerToken(UUID.randomUUID(),
								"another-test-jwt-secret-that-is-also-32-bytes")))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/api/v1/users/me/profile"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void profileCreationIsOnlyAvailableOnInternalApi() throws Exception {
		mockMvc.perform(post("/api/v1/users/{userId}/profile", UUID.randomUUID())
						.header("Authorization", bearerToken(UUID.randomUUID()))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "displayName": "Kamil",
								  "bio": "Backend developer"
								}
								"""))
						.andExpect(status().isMethodNotAllowed());
	}

	private String bearerToken(UUID userId) {
		return bearerToken(userId, jwtSecret);
	}

	private String bearerToken(UUID userId, String secret) {
		Instant issuedAt = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer("authorization-service")
				.subject(userId.toString())
				.issuedAt(issuedAt)
				.expiresAt(issuedAt.plusSeconds(300))
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		JwtEncoder jwtEncoder = new NimbusJwtEncoder(new ImmutableSecret<>(
				new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256")));
		return "Bearer " + jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}
}
