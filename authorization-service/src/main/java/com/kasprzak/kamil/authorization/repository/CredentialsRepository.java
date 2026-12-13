package com.kasprzak.kamil.authorization.repository;

import com.kasprzak.kamil.authorization.entity.Credentials;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CredentialsRepository extends JpaRepository<Credentials, UUID> {

	boolean existsByEmail(String email);

	Optional<Credentials> findByEmail(String email);
}
