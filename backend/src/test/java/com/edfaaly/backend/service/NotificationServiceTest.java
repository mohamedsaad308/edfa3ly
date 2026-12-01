package com.edfaaly.backend.service;

import com.edfaaly.backend.dto.NotificationResponse;
import com.edfaaly.backend.model.Notification;
import com.edfaaly.backend.model.User;
import com.edfaaly.backend.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock private NotificationRepository notificationRepository;

    @InjectMocks private NotificationService notificationService;

    @Test
    void send_persistsNotificationForUser() {
        User user = new User();
        user.setId(1L);

        notificationService.send(user, "Payment done", "You paid 25 EGP");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        assertSame(user, captor.getValue().getUser());
        assertEquals("Payment done", captor.getValue().getTitle());
        assertEquals("You paid 25 EGP", captor.getValue().getBody());
    }

    @Test
    void getForUser_mapsNotificationsToResponses() {
        User user = new User();
        user.setId(1L);

        Notification notification = new Notification();
        notification.setId(5L);
        notification.setUser(user);
        notification.setTitle("Title");
        notification.setBody("Body");
        notification.setIsRead(false);

        when(notificationRepository.findByUserOrderByCreatedAtDesc(user)).thenReturn(List.of(notification));

        List<NotificationResponse> responses = notificationService.getForUser(user);

        assertEquals(1, responses.size());
        assertEquals(5L, responses.get(0).getId());
        assertEquals("Title", responses.get(0).getTitle());
        assertEquals("Body", responses.get(0).getBody());
        assertFalse(responses.get(0).getIsRead());
    }
}
