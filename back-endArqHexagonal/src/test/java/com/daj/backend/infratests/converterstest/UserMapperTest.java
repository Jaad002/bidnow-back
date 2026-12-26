package com.daj.backend.infratests.converterstest;

import com.daj.backend.domain.models.User;
import com.daj.backend.infra.converters.UserMapper;
import com.daj.backend.infra.dto.userdto.UserRequest;
import com.daj.backend.infra.dto.userdto.UserUpdateRequest;
import com.daj.backend.infra.entities.UserEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    @Test
    @DisplayName("Debe mapear UserRequest a Model correctamente")
    void shouldMapRequestToModel() {
        UserRequest request = new UserRequest(
                "usuario_test",
                "test@mail.com",
                "Pass1234!",
                "http://foto.com/img.jpg"
        );

        User model = mapper.toModel(request);

        assertNotNull(model);
        assertEquals("usuario_test", model.getUsername());
        assertEquals("test@mail.com", model.getEmail());
        assertEquals("Pass1234!", model.getPassword());
        assertEquals("http://foto.com/img.jpg", model.getProfilePhotoUrl());
    }

    @Test
    @DisplayName("Debe mapear UserUpdateRequest a Model ignorando campos protegidos")
    void shouldMapUpdateRequestToModel_IgnoringRestrictedFields() {
        UserUpdateRequest dto = new UserUpdateRequest();
        dto.setUsername("nuevo_nombre");
        dto.setEmail("nuevo@mail.com");
        User model = mapper.toModel(dto);
        assertEquals("nuevo_nombre", model.getUsername());
        assertEquals("nuevo@mail.com", model.getEmail());

        assertNull(model.getId());
        assertNull(model.getPassword());
        assertNull(model.getProfilePhotoUrl());

    }

    @Test
    @DisplayName("Debe actualizar entidad parcialmente (ignorando nulos)")
    void shouldUpdateEntityFromModel_IgnoringNulls() {

        UserEntity target = new UserEntity();
        target.setId(1L);
        target.setUsername("viejo_nombre");
        target.setEmail("viejo@mail.com");
        target.setPassword("secret123");

        User source = User.builder()
                .username("NOMBRE_NUEVO")
                .email(null)
                .password(null)
                .build();

        mapper.updateEntityFromModel(target, source);


        assertEquals("NOMBRE_NUEVO", target.getUsername());

        assertEquals("viejo@mail.com", target.getEmail());
        assertEquals("secret123", target.getPassword());

        assertEquals(1L, target.getId());
    }
}
