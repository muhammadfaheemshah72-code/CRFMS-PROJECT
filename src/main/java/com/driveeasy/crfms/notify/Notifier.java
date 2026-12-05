package com.driveeasy.crfms.notify;

import com.driveeasy.crfms.domain.AppUser;

/** Abstraction for sending a message to a user (DIP). New channels only implement this interface. */
public interface Notifier {

    void send(AppUser user, String category, String message, String link);
}
