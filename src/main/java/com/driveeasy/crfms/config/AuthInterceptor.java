package com.driveeasy.crfms.config;

import com.driveeasy.crfms.domain.AppUser;
import com.driveeasy.crfms.domain.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.List;

/** Role based access: every URL prefix belongs to one or more roles. */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final CurrentUser currentUser;

    public AuthInterceptor(CurrentUser currentUser) {
        this.currentUser = currentUser;
    }

    private List<Role> rolesFor(String path) {
        if (path.startsWith("/admin")) {
            return List.of(Role.ADMIN);
        }
        if (path.startsWith("/manager")) {
            return Arrays.asList(Role.MANAGER, Role.ADMIN);
        }
        if (path.startsWith("/staff")) {
            return Arrays.asList(Role.STAFF, Role.ADMIN);
        }
        if (path.startsWith("/driver")) {
            return List.of(Role.DRIVER);
        }
        if (path.startsWith("/customer")) {
            return List.of(Role.CUSTOMER);
        }
        if (path.startsWith("/notifications") || path.startsWith("/invoice") || path.equals("/dashboard")) {
            return Arrays.asList(Role.values());
        }
        return null;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        List<Role> allowed = rolesFor(request.getRequestURI());
        if (allowed == null) {
            return true;
        }
        AppUser user = currentUser.get(request.getSession());
        if (user == null || !user.isActive()) {
            response.sendRedirect("/login");
            return false;
        }
        if (!allowed.contains(user.getRole())) {
            response.sendRedirect("/access-denied");
            return false;
        }
        return true;
    }
}
