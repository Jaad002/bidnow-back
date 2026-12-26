package com.daj.backend.domain.ports.notificationports.out;

import com.daj.backend.domain.models.Notification;

public interface EmailSenderPortOut {
    /** @return si el proveedor ha aceptado el correo */
    boolean send(Notification notification);
}
