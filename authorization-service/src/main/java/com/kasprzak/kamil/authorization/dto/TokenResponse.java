package com.kasprzak.kamil.authorization.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
