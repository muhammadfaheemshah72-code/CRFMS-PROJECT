package com.driveeasy.crfms.service;

import com.driveeasy.crfms.domain.AppUser;
import com.driveeasy.crfms.domain.Notification;
import com.driveeasy.crfms.domain.Role;
import com.driveeasy.crfms.notify.Notifier;
import com.driveeasy.crfms.repository.NotificationRepository;
import com.driveeasy.crfms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Sends alerts through every available Notifier (in-app, simulated SMS/email). */
@Service
public class NotificationService {

    private final List<Notifier> notifiers;
    private final NotificationRepository notifications;
    private final UserRepository users;

    public NotificationService(List<Notifier> notifiers, NotificationRepository notifications, UserRepository users) {
        this.notifiers = notifiers;
        this.notifications = notifications;
        this.users = users;
    }

    public void notifyUser(AppUser user, String category, String message, String link) {
        if (user == null) {
            return;
        }
        for (Notifier n : notifiers) {
            n.send(user, category, message, link);
        }
    }

    public void notifyRole(Role role, String category, String message, String link) {
        for (AppUser u : users.findByRoleAndActiveTrueOrderByNameAsc(role)) {
            notifyUser(u, category, message, link);
        }
    }

    public List<Notification> forUser(AppUser user) {
        return notifications.findByUserOrderByCreatedAtDesc(user);
    }

    public long unreadCount(AppUser user) {
        return notifications.countByUserAndReadFlagFalse(user);
    }

    @Transactional
    public void markAllRead(AppUser user) {
        for (Notification n : notifications.findByUserOrderByCreatedAtDesc(user)) {
            if (!n.isReadFlag()) {
                n.setReadFlag(true);
                notifications.save(n);
            }
        }
    }
}
