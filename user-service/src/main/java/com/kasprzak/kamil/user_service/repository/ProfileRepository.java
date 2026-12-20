package com.kasprzak.kamil.user_service.repository;

import com.kasprzak.kamil.user_service.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProfileRepository extends JpaRepository<Profile, UUID> {
}
