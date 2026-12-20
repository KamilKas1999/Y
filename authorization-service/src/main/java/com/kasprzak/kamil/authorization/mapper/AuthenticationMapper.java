package com.kasprzak.kamil.authorization.mapper;

import com.kasprzak.kamil.authorization.dto.LoginResponse;
import com.kasprzak.kamil.authorization.dto.RegistrationResponse;
import com.kasprzak.kamil.authorization.dto.TokenResponse;
import com.kasprzak.kamil.authorization.service.JwtTokenService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface AuthenticationMapper {

	@Mapping(target = "id", source = "userId")
	@Mapping(target = "token", source = "issuedToken")
	LoginResponse toLoginResponse(UUID userId, JwtTokenService.IssuedToken issuedToken);

	@Mapping(target = "accessToken", source = "value")
	@Mapping(target = "tokenType", constant = "Bearer")
	@Mapping(target = "expiresIn", source = "expiresInSeconds")
	TokenResponse toTokenResponse(JwtTokenService.IssuedToken issuedToken);

	RegistrationResponse toRegistrationResponse(UUID id);
}
