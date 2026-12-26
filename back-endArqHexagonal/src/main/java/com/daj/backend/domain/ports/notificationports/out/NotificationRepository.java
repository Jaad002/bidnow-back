package com.daj.backend.domain.ports.notificationports.out;

import com.daj.backend.domain.models.Notification;

public interface NotificationRepository {
    Notification save(Notification notification);
}
