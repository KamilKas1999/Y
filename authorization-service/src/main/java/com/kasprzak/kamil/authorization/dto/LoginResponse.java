package com.kasprzak.kamil.authorization.dto;

import java.util.UUID;

public record LoginResponse(UUID id, TokenResponse token) {
}
