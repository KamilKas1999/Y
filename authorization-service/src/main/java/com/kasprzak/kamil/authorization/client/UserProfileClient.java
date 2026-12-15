package com.kasprzak.kamil.authorization.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class UserProfileClient {

	private final RestClient restClient;

	public UserProfileClient(@Value("${user-service.base-url}") String baseUrl) {
		this.restClient = RestClient.builder().baseUrl(baseUrl).build();
	}

	public void createProfile(UUID userId, String displayName) {
		restClient.post()
				.uri("/internal/v1/profiles")
				.body(new CreateProfileRequest(userId, displayName, ""))
				.retrieve()
				.toBodilessEntity();
	}

	private record CreateProfileRequest(UUID userId, String displayName, String bio) {
	}
}
