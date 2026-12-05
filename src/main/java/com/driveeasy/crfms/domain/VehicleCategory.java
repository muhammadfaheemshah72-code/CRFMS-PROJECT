package com.driveeasy.crfms.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehicle_categories")
public class VehicleCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(precision = 12, scale = 2)
    private BigDecimal dailyRate = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal driverDailyCharge = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal lateFinePerHour = BigDecimal.ZERO;

    private int freeKmPerDay = 100;

    @Column(precision = 12, scale = 2)
    private BigDecimal extraKmRate = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal fuelShortfallRatePerPercent = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal securityDeposit = BigDecimal.ZERO;

    private boolean selfDriveAllowed = true;

    private boolean active = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getDailyRate() { return dailyRate; }
    public void setDailyRate(BigDecimal dailyRate) { this.dailyRate = dailyRate; }

    public BigDecimal getDriverDailyCharge() { return driverDailyCharge; }
    public void setDriverDailyCharge(BigDecimal driverDailyCharge) { this.driverDailyCharge = driverDailyCharge; }

    public BigDecimal getLateFinePerHour() { return lateFinePerHour; }
    public void setLateFinePerHour(BigDecimal lateFinePerHour) { this.lateFinePerHour = lateFinePerHour; }

    public int getFreeKmPerDay() { return freeKmPerDay; }
    public void setFreeKmPerDay(int freeKmPerDay) { this.freeKmPerDay = freeKmPerDay; }

    public BigDecimal getExtraKmRate() { return extraKmRate; }
    public void setExtraKmRate(BigDecimal extraKmRate) { this.extraKmRate = extraKmRate; }

    public BigDecimal getFuelShortfallRatePerPercent() { return fuelShortfallRatePerPercent; }
    public void setFuelShortfallRatePerPercent(BigDecimal fuelShortfallRatePerPercent) { this.fuelShortfallRatePerPercent = fuelShortfallRatePerPercent; }

    public BigDecimal getSecurityDeposit() { return securityDeposit; }
    public void setSecurityDeposit(BigDecimal securityDeposit) { this.securityDeposit = securityDeposit; }

    public boolean isSelfDriveAllowed() { return selfDriveAllowed; }
    public void setSelfDriveAllowed(boolean selfDriveAllowed) { this.selfDriveAllowed = selfDriveAllowed; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

}
