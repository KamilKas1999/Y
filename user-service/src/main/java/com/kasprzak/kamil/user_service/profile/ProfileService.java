package com.kasprzak.kamil.user_service.profile;

import java.util.UUID;

public interface ProfileService {

	Profile create(UUID userId, CreateProfileRequest request);

	Profile get(UUID userId);
}
