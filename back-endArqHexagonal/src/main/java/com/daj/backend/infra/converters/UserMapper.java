package com.daj.backend.infra.converters;


import com.daj.backend.domain.models.User;
import com.daj.backend.infra.dto.userdto.UserRequest;
import com.daj.backend.infra.dto.userdto.UserResponse;
import com.daj.backend.infra.dto.userdto.UserUpdateRequest;
import com.daj.backend.infra.entities.UserEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

    User toModel(UserEntity userEntity);
    UserEntity toEntity(User user);
    User toModel(UserRequest userRequest);
    UserResponse toResponse(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "registrationDate", ignore = true)
    @Mapping(target ="profilePhotoUrl" ,ignore = true)
    User toModel(UserUpdateRequest dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "passwordChangedAt", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "blocked", ignore = true)
    @Mapping(target = "registrationDate", ignore = true)
    void updateEntityFromModel(@MappingTarget UserEntity target, User source);
}
