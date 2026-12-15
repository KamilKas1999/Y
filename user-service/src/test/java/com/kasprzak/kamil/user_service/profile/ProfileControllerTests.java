package com.kasprzak.kamil.user_service.profile;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProfileControllerTests {

	@Autowired
	private MockMvc mockMvc;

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
				.andExpect(jsonPath("$.userId").value(userId.toString()))
				.andExpect(jsonPath("$.displayName").value("Kamil"));

		mockMvc.perform(get("/api/v1/users/{userId}/profile", userId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.bio").value("Backend developer"));
	}

	@Test
	void returnsNotFoundForMissingProfile() throws Exception {
		mockMvc.perform(get("/api/v1/users/{userId}/profile", UUID.randomUUID()))
				.andExpect(status().isNotFound());
	}

	@Test
	void profileCreationIsOnlyAvailableOnInternalApi() throws Exception {
		mockMvc.perform(post("/api/v1/users/{userId}/profile", UUID.randomUUID())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "displayName": "Kamil",
								  "bio": "Backend developer"
								}
								"""))
						.andExpect(status().isMethodNotAllowed());
	}
}
