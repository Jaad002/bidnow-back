package com.daj.backend.infratests.listenerstest;

import com.daj.backend.domain.models.Notification;
import com.daj.backend.domain.ports.notificationports.out.EmailSenderPortOut;
import com.daj.backend.domain.ports.notificationports.out.NotificationRepository;
import com.daj.backend.infra.listeners.EmailEventListener;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailEventListenerTest {

    @Mock private NotificationRepository notificationRepository;
    @Mock private EmailSenderPortOut emailSenderPortOut;
    @InjectMocks private EmailEventListener listener;

    @Test
    void shouldSendEmailAndMarkAsSent() {
        Notification notif = Notification.builder().sent(false).build();
        when(emailSenderPortOut.send(notif)).thenReturn(true);
        listener.handleNotification(notif);
        verify(emailSenderPortOut).send(notif);
        verify(notificationRepository).save(notif);
        assertTrue(notif.isSent());
    }

    @Test
    void anEmailThatFailsIsNotMarkedAsSent() {
        Notification notif = Notification.builder().build();
        listener.handleNotification(notif);
        assertFalse(notif.isSent());
        verify(notificationRepository).save(notif);
    }
}
