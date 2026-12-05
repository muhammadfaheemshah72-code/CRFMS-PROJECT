package com.driveeasy.crfms.service;

import com.driveeasy.crfms.domain.*;
import com.driveeasy.crfms.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.*;
import java.util.*;


/** Customer documents, staff approval and blacklist. */
@Service
public class VerificationService {

    private final UserRepository users;
    private final FileStorageService files;
    private final NotificationService notifications;

    public VerificationService(UserRepository users, FileStorageService files, NotificationService notifications) {
        this.users = users;
        this.files = files;
        this.notifications = notifications;
    }

    @Transactional
    public void submit(AppUser customer, String cnic, String licenseNumber, LocalDate licenseExpiry,
                       MultipartFile cnicFile, MultipartFile licenseFile) {
        String digits = cnic == null ? "" : cnic.replaceAll("[^0-9]", "");
        if (digits.length() != 13) {
            throw new BusinessException("CNIC must have 13 digits.");
        }
        if (licenseNumber == null || licenseNumber.isBlank()) {
            throw new BusinessException("License number is required.");
        }
        if (licenseExpiry == null) {
            throw new BusinessException("License expiry date is required.");
        }
        boolean needCnic = customer.getCnicFile() == null;
        boolean needLicense = customer.getLicenseFile() == null;
        if ((needCnic && !files.hasFile(cnicFile)) || (needLicense && !files.hasFile(licenseFile))) {
            throw new BusinessException("Upload both the CNIC and the driving license file.");
        }
        AppUser u = users.findById(customer.getId()).orElseThrow(() -> new BusinessException("User not found."));
        u.setCnic(digits);
        u.setLicenseNumber(licenseNumber.trim());
        u.setLicenseExpiry(licenseExpiry);
        if (files.hasFile(cnicFile)) {
            u.setCnicFile(files.store(cnicFile));
        }
        if (files.hasFile(licenseFile)) {
            u.setLicenseFile(files.store(licenseFile));
        }
        u.setVerificationStatus(VerificationStatus.PENDING);
        u.setVerificationRemark(null);
        users.save(u);
        notifications.notifyRole(Role.STAFF, "VERIFICATION", u.getName() + " submitted documents for verification.", "/staff/verifications");
    }

    @Transactional
    public void approve(Long customerId) {
        AppUser u = customer(customerId);
        u.setVerificationStatus(VerificationStatus.APPROVED);
        u.setVerificationRemark(null);
        users.save(u);
        notifications.notifyUser(u, "VERIFICATION", "Your documents are approved. You can book vehicles now.", "/search");
    }

    @Transactional
    public void reject(Long customerId, String remark) {
        if (remark == null || remark.isBlank()) {
            throw new BusinessException("Write the reason for rejection.");
        }
        AppUser u = customer(customerId);
        u.setVerificationStatus(VerificationStatus.REJECTED);
        u.setVerificationRemark(remark.trim());
        users.save(u);
        notifications.notifyUser(u, "VERIFICATION", "Your documents were rejected: " + remark.trim(), "/customer/verification");
    }

    @Transactional
    public void blacklist(Long customerId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new BusinessException("Write the reason for blacklisting.");
        }
        AppUser u = customer(customerId);
        u.setBlacklisted(true);
        u.setBlacklistReason(reason.trim());
        users.save(u);
        notifications.notifyUser(u, "ACCOUNT", "Your account is blacklisted: " + reason.trim(), "/dashboard");
    }

    @Transactional
    public void unblacklist(Long customerId) {
        AppUser u = customer(customerId);
        u.setBlacklisted(false);
        u.setBlacklistReason(null);
        users.save(u);
    }

    private AppUser customer(Long id) {
        AppUser u = users.findById(id).orElseThrow(() -> new BusinessException("Customer not found."));
        if (u.getRole() != Role.CUSTOMER) {
            throw new BusinessException("This user is not a customer.");
        }
        return u;
    }
}
