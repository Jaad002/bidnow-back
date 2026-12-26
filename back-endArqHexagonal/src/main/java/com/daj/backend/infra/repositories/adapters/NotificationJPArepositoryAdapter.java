package com.daj.backend.infra.repositories.adapters;

import com.daj.backend.domain.models.Notification;
import com.daj.backend.domain.ports.notificationports.out.NotificationRepository;
import com.daj.backend.infra.converters.NotificationMapper;
import com.daj.backend.infra.entities.NotificationEntity;
import com.daj.backend.infra.repositories.mongorepositories.jparepositories.NotificationJPARepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationJPArepositoryAdapter implements NotificationRepository {

    private final NotificationJPARepository jpaRepository;
    private final NotificationMapper mapper;

    @Override
    public Notification save(Notification notification) {
        NotificationEntity entity = mapper.toEntity(notification);
        NotificationEntity saved = jpaRepository.save(entity);
        return mapper.toModel(saved);
    }
}