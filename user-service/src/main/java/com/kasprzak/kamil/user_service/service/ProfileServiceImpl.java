package com.kasprzak.kamil.user_service.service;

import com.kasprzak.kamil.user_service.dto.CreateProfileRequest;
import com.kasprzak.kamil.user_service.entity.Profile;
import com.kasprzak.kamil.user_service.exception.ProfileAlreadyExistsException;
import com.kasprzak.kamil.user_service.exception.ProfileNotFoundException;
import com.kasprzak.kamil.user_service.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

	private final ProfileRepository profileRepository;

	@Override
	@Transactional
	public Profile create(UUID userId, CreateProfileRequest request) {
		if (profileRepository.existsById(userId)) {
			throw new ProfileAlreadyExistsException(userId);
		}
		return profileRepository.save(new Profile(userId, request.displayName().trim(), request.bio().trim()));
	}

	@Override
	@Transactional(readOnly = true)
	public Profile get(UUID userId) {
		return profileRepository.findById(userId)
				.orElseThrow(() -> new ProfileNotFoundException(userId));
	}
}
