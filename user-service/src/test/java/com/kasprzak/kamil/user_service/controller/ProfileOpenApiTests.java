package com.kasprzak.kamil.user_service.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProfileOpenApiTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void documentsProfileEndpointsAndExamples() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/v1/users/{userId}/profile'].get.summary")
						.value("Get a user's public profile"))
				.andExpect(jsonPath("$.paths['/api/v1/users/{userId}/profile'].get.security[0].bearerAuth")
						.isArray())
				.andExpect(jsonPath("$.paths['/api/v1/users/me/profile'].get.responses['200'].content['*/*'].examples.privateProfile.value.displayName")
						.value("Jane Doe"))
				.andExpect(jsonPath("$.paths['/internal/v1/profiles'].post.requestBody.content['application/json'].examples.createProfileRequest.value.displayName")
						.value("Jane Doe"))
				.andExpect(jsonPath("$.paths['/internal/v1/profiles'].post.responses['201'].description")
						.value("Profile created"));
	}
}
