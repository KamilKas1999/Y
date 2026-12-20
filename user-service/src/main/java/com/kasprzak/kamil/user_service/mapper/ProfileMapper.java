package com.kasprzak.kamil.user_service.mapper;

import com.kasprzak.kamil.user_service.dto.PrivateProfileResponse;
import com.kasprzak.kamil.user_service.dto.PublicProfileResponse;
import com.kasprzak.kamil.user_service.entity.Profile;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProfileMapper {

	PublicProfileResponse toPublicResponse(Profile profile);

	PrivateProfileResponse toPrivateResponse(Profile profile);
}
