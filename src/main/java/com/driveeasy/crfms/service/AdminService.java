package com.driveeasy.crfms.service;

import com.driveeasy.crfms.domain.*;
import com.driveeasy.crfms.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;


/** Admin: branches, user accounts, vehicle categories and rental rates. */
@Service
public class AdminService {

    private final BranchRepository branches;
    private final UserRepository users;
    private final CategoryRepository categories;
    private final PasswordEncoder encoder;

    public AdminService(BranchRepository branches, UserRepository users, CategoryRepository categories, PasswordEncoder encoder) {
        this.branches = branches;
        this.users = users;
        this.categories = categories;
        this.encoder = encoder;
    }

    // ---------- branches ----------
    @Transactional
    public Branch saveBranch(Long id, String name, String city, String address, String phone) {
        if (name == null || name.isBlank() || city == null || city.isBlank()) {
            throw new BusinessException("Branch name and city are required.");
        }
        Branch b = id == null ? new Branch() : branches.findById(id).orElseThrow(() -> new BusinessException("Branch not found."));
        b.setName(name.trim());
        b.setCity(city.trim());
        b.setAddress(address);
        b.setPhone(phone);
        return branches.save(b);
    }

    @Transactional
    public void setBranchActive(Long id, boolean active) {
        Branch b = branches.findById(id).orElseThrow(() -> new BusinessException("Branch not found."));
        b.setActive(active);
        branches.save(b);
    }

    // ---------- users ----------
    @Transactional
    public AppUser createUser(String name, String email, String phone, String password, Role role, Long branchId) {
        if (role == null || role == Role.CUSTOMER) {
            throw new BusinessException("Choose Staff, Driver, Fleet Manager or Admin. Customers sign up themselves.");
        }
        if (name == null || name.isBlank() || email == null || !email.contains("@")) {
            throw new BusinessException("Name and a valid email are required.");
        }
        if (password == null || password.length() < 6) {
            throw new BusinessException("Password must have at least 6 characters.");
        }
        String mail = email.trim().toLowerCase();
        if (users.existsByEmail(mail)) {
            throw new BusinessException("This email is already used.");
        }
        AppUser u = new AppUser();
        u.setName(name.trim());
        u.setEmail(mail);
        u.setPhone(phone);
        u.setPasswordHash(encoder.encode(password));
        u.setRole(role);
        if (branchId != null) {
            u.setBranch(branches.findById(branchId).orElse(null));
        }
        return users.save(u);
    }

    @Transactional
    public void setUserActive(AppUser admin, Long userId, boolean active) {
        AppUser u = users.findById(userId).orElseThrow(() -> new BusinessException("User not found."));
        if (u.getId().equals(admin.getId())) {
            throw new BusinessException("You cannot disable your own account.");
        }
        u.setActive(active);
        users.save(u);
    }

    @Transactional
    public void resetPassword(Long userId, String password) {
        if (password == null || password.length() < 6) {
            throw new BusinessException("Password must have at least 6 characters.");
        }
        AppUser u = users.findById(userId).orElseThrow(() -> new BusinessException("User not found."));
        u.setPasswordHash(encoder.encode(password));
        users.save(u);
    }

    // ---------- categories and rates ----------
    @Transactional
    public VehicleCategory saveCategory(Long id, String name, BigDecimal dailyRate, BigDecimal driverCharge, BigDecimal lateFine,
                                        int freeKm, BigDecimal extraKmRate, BigDecimal fuelRate, BigDecimal deposit, boolean selfDrive) {
        if (name == null || name.isBlank()) {
            throw new BusinessException("Category name is required.");
        }
        BigDecimal[] rates = {dailyRate, driverCharge, lateFine, extraKmRate, fuelRate, deposit};
        for (BigDecimal r : rates) {
            if (r == null || r.signum() < 0) {
                throw new BusinessException("All rates must be filled and cannot be negative.");
            }
        }
        if (dailyRate.signum() == 0 || freeKm < 0) {
            throw new BusinessException("Daily rate must be more than 0 and free km cannot be negative.");
        }
        VehicleCategory c = id == null ? new VehicleCategory() : categories.findById(id).orElseThrow(() -> new BusinessException("Category not found."));
        c.setName(name.trim());
        c.setDailyRate(dailyRate);
        c.setDriverDailyCharge(driverCharge);
        c.setLateFinePerHour(lateFine);
        c.setFreeKmPerDay(freeKm);
        c.setExtraKmRate(extraKmRate);
        c.setFuelShortfallRatePerPercent(fuelRate);
        c.setSecurityDeposit(deposit);
        c.setSelfDriveAllowed(selfDrive);
        return categories.save(c);
    }

    @Transactional
    public void setCategoryActive(Long id, boolean active) {
        VehicleCategory c = categories.findById(id).orElseThrow(() -> new BusinessException("Category not found."));
        c.setActive(active);
        categories.save(c);
    }
}
