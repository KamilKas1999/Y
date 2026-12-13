package com.kasprzak.kamil.authorization.service;

import java.util.UUID;

public interface AuthenticationService {

	UUID register(String email, String rawPassword);

	UUID authenticate(String email, String rawPassword);
}
