package com.daj.backend.infra.listeners;

import com.daj.backend.domain.models.Notification;
import com.daj.backend.domain.ports.notificationports.out.EmailSenderPortOut;
import com.daj.backend.domain.ports.notificationports.out.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class EmailEventListener {

    private final NotificationRepository notificationPort;
    private final EmailSenderPortOut emailSenderPortOut;

    /** Solo cuando la operacion ya esta guardada, y en otro hilo: quien puja no espera al correo. */
    @Async("applicationTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleNotification(Notification notif) {
        notif.setSent(emailSenderPortOut.send(notif));
        notificationPort.save(notif);
    }
}
