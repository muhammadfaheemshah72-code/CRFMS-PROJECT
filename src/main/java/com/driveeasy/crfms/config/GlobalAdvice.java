package com.driveeasy.crfms.config;

import com.driveeasy.crfms.domain.AppUser;
import com.driveeasy.crfms.service.BusinessException;
import com.driveeasy.crfms.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.support.RequestContextUtils;

/** Adds the logged in user to every page and shows business errors as a message on the previous page. */
@ControllerAdvice
public class GlobalAdvice {

    private final CurrentUser currentUser;
    private final NotificationService notifications;

    public GlobalAdvice(CurrentUser currentUser, NotificationService notifications) {
        this.currentUser = currentUser;
        this.notifications = notifications;
    }

    @ModelAttribute("currentUser")
    public AppUser currentUser(HttpSession session) {
        return currentUser.get(session);
    }

    @ModelAttribute("unreadCount")
    public Long unreadCount(HttpSession session) {
        AppUser user = currentUser.get(session);
        return user == null ? Long.valueOf(0) : Long.valueOf(notifications.unreadCount(user));
    }

    @ExceptionHandler(BusinessException.class)
    public String handleBusiness(BusinessException ex, HttpServletRequest request) {
        RequestContextUtils.getOutputFlashMap(request).put("error", ex.getMessage());
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null && !referer.isBlank() ? referer : "/dashboard");
    }
}
