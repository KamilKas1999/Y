package com.kasprzak.kamil.authorization.service;

import com.kasprzak.kamil.authorization.config.JwtConfiguration;
import com.kasprzak.kamil.authorization.entity.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JwtTokenService {

	private final JwtEncoder jwtEncoder;

	@Value("${security.jwt.expiration-seconds:900}")
	private long expirationSeconds;

	public IssuedToken issue(UUID userId, UserRole role) {
		Instant issuedAt = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(JwtConfiguration.ISSUER)
				.subject(userId.toString())
				.claim("role", role.name())
				.issuedAt(issuedAt)
				.expiresAt(issuedAt.plusSeconds(expirationSeconds))
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
		return new IssuedToken(token, expirationSeconds);
	}

	public record IssuedToken(String value, long expiresInSeconds) {
	}
}
