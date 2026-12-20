package com.kasprzak.kamil.user_service.service;

import com.kasprzak.kamil.user_service.dto.CreateProfileRequest;
import com.kasprzak.kamil.user_service.entity.Profile;
import java.util.UUID;

public interface ProfileService {

	Profile create(UUID userId, CreateProfileRequest request);

	Profile get(UUID userId);
}
