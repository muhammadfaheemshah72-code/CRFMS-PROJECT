package com.driveeasy.crfms.service;

import com.driveeasy.crfms.domain.AppUser;
import com.driveeasy.crfms.domain.Role;
import com.driveeasy.crfms.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/** Sign up and login. */
@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AuthService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Transactional
    public AppUser register(String name, String email, String phone, String password, LocalDate dateOfBirth) {
        if (name == null || name.isBlank()) {
            throw new BusinessException("Name is required.");
        }
        if (email == null || !email.contains("@")) {
            throw new BusinessException("Enter a valid email.");
        }
        if (password == null || password.length() < 6) {
            throw new BusinessException("Password must have at least 6 characters.");
        }
        if (dateOfBirth == null || dateOfBirth.isAfter(LocalDate.now().minusYears(16))) {
            throw new BusinessException("Enter a valid date of birth.");
        }
        String mail = email.trim().toLowerCase();
        if (users.existsByEmail(mail)) {
            throw new BusinessException("This email is already registered.");
        }
        AppUser u = new AppUser();
        u.setName(name.trim());
        u.setEmail(mail);
        u.setPhone(phone);
        u.setPasswordHash(encoder.encode(password));
        u.setRole(Role.CUSTOMER);
        u.setDateOfBirth(dateOfBirth);
        return users.save(u);
    }

    public AppUser login(String email, String password) {
        AppUser u = users.findByEmail(email == null ? "" : email.trim().toLowerCase()).orElse(null);
        if (u == null || !encoder.matches(password == null ? "" : password, u.getPasswordHash())) {
            throw new BusinessException("Wrong email or password.");
        }
        if (!u.isActive()) {
            throw new BusinessException("This account is disabled. Contact the admin.");
        }
        return u;
    }
}
