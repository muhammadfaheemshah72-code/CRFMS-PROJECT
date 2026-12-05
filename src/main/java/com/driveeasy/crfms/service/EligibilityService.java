package com.driveeasy.crfms.service;

import com.driveeasy.crfms.domain.AppUser;
import com.driveeasy.crfms.domain.Role;
import com.driveeasy.crfms.domain.VehicleCategory;
import com.driveeasy.crfms.domain.VerificationStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Period;

/** All rules that decide if a customer may rent. One class, one job (SRP). */
@Service
public class EligibilityService {

    private final int minAgeSelfDrive;

    public EligibilityService(@Value("${crfms.min-age-self-drive:21}") int minAgeSelfDrive) {
        this.minAgeSelfDrive = minAgeSelfDrive;
    }

    public void assertCanBook(AppUser customer, boolean withDriver, VehicleCategory category, LocalDateTime start, LocalDateTime end) {
        if (customer.getRole() != Role.CUSTOMER) {
            throw new BusinessException("Only customers can book vehicles.");
        }
        if (customer.isBlacklisted()) {
            throw new BusinessException("Your account is blacklisted. You cannot rent. Reason: " + customer.getBlacklistReason());
        }
        if (customer.getVerificationStatus() != VerificationStatus.APPROVED) {
            throw new BusinessException("Your CNIC and driving license must be approved by branch staff before booking.");
        }
        if (withDriver) {
            return;
        }
        if (!category.isSelfDriveAllowed()) {
            throw new BusinessException("The " + category.getName() + " category can only be rented with a driver.");
        }
        if (customer.getDateOfBirth() == null
                || Period.between(customer.getDateOfBirth(), start.toLocalDate()).getYears() < minAgeSelfDrive) {
            throw new BusinessException("Customers under " + minAgeSelfDrive + " cannot rent self-drive. Choose a driver.");
        }
        if (customer.getLicenseExpiry() == null || !customer.getLicenseExpiry().isAfter(end.toLocalDate())) {
            throw new BusinessException("Your driving license is expired (or expires before the return date). Self-drive is not allowed.");
        }
    }
}
