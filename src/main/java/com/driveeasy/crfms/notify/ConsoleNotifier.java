package com.driveeasy.crfms.notify;

import com.driveeasy.crfms.domain.AppUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Simulates SMS / email by writing to the log. A real SMS or email notifier can be added the same way. */
@Component
public class ConsoleNotifier implements Notifier {

    private static final Logger log = LoggerFactory.getLogger(ConsoleNotifier.class);

    @Override
    public void send(AppUser user, String category, String message, String link) {
        log.info("[SIMULATED SMS/EMAIL] to {} <{}> | {} | {}", user.getName(), user.getEmail(), category, message);
    }
}
