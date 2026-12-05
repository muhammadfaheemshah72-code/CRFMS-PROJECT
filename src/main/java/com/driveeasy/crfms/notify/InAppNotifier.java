package com.driveeasy.crfms.notify;

import com.driveeasy.crfms.domain.AppUser;
import com.driveeasy.crfms.domain.Notification;
import com.driveeasy.crfms.repository.NotificationRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** Saves the alert in the database so the user sees it inside the system. */
@Component
public class InAppNotifier implements Notifier {

    private final NotificationRepository notifications;

    public InAppNotifier(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @Override
    public void send(AppUser user, String category, String message, String link) {
        Notification n = new Notification();
        n.setUser(user);
        n.setCategory(category);
        n.setMessage(message);
        n.setLink(link);
        n.setCreatedAt(LocalDateTime.now());
        notifications.save(n);
    }
}
