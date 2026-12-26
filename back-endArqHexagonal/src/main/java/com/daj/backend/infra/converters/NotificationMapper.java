package com.daj.backend.infra.converters;

import com.daj.backend.domain.models.Notification;
import com.daj.backend.infra.entities.NotificationEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
    Notification toModel(NotificationEntity entity);
    NotificationEntity toEntity(Notification model);
}