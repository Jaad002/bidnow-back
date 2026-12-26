package com.daj.backend.infratests.converterstest;

import com.daj.backend.domain.models.Notification;
import com.daj.backend.infra.converters.NotificationMapper;
import com.daj.backend.infra.entities.NotificationEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

class NotificationMapperTest {

    private final NotificationMapper mapper = Mappers.getMapper(NotificationMapper.class);

    @Test
    @DisplayName("Debe mapear Entity a Model correctamente")
    void shouldMapEntityToModel() {
        NotificationEntity entity = new NotificationEntity();
        entity.setId(10L);
        entity.setUserId(5L);
        entity.setRecipientEmail("user@mail.com");
        entity.setSubject("Alerta");
        entity.setBody("Contenido del mensaje");
        entity.setSent(true);

        Notification model = mapper.toModel(entity);

        assertNotNull(model);
        assertEquals(10L, model.getId());
        assertEquals(5L, model.getUserId());
        assertEquals("user@mail.com", model.getRecipientEmail());
        assertEquals("Alerta", model.getSubject());
        assertEquals("Contenido del mensaje", model.getBody());
        assertTrue(model.isSent());
    }

    @Test
    @DisplayName("Debe mapear Model a Entity correctamente")
    void shouldMapModelToEntity() {
        Notification model = Notification.builder()
                .id(20L)
                .userId(8L)
                .recipientEmail("otro@mail.com")
                .subject("Aviso")
                .body("Cuerpo")
                .sent(false)
                .build();

        NotificationEntity entity = mapper.toEntity(model);

        assertNotNull(entity);
        assertEquals(20L, entity.getId());
        assertEquals(8L, entity.getUserId());
        assertEquals("otro@mail.com", entity.getRecipientEmail());
        assertEquals("Aviso", entity.getSubject());
        assertFalse(entity.isSent());
    }

    @Test
    @DisplayName("Debe retornar null si la entrada es null")
    void shouldReturnNull_WhenInputIsNull() {
        assertNull(mapper.toModel(null));
        assertNull(mapper.toEntity(null));
    }
}