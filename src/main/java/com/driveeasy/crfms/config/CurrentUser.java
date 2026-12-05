package com.driveeasy.crfms.config;

import com.driveeasy.crfms.domain.AppUser;
import com.driveeasy.crfms.repository.UserRepository;
import com.driveeasy.crfms.service.BusinessException;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

/** Keeps the logged in user in the HTTP session. */
@Component
public class CurrentUser {

    private static final String KEY = "userId";

    private final UserRepository users;

    public CurrentUser(UserRepository users) {
        this.users = users;
    }

    public AppUser get(HttpSession session) {
        Object id = session.getAttribute(KEY);
        if (id == null) {
            return null;
        }
        return users.findById((Long) id).orElse(null);
    }

    public AppUser require(HttpSession session) {
        AppUser user = get(session);
        if (user == null) {
            throw new BusinessException("Please login first.");
        }
        return user;
    }

    public void login(HttpSession session, AppUser user) {
        session.setAttribute(KEY, user.getId());
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }
}
