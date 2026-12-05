package com.driveeasy.crfms.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id")
    private AppUser customer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pickup_branch_id")
    private Branch pickupBranch;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "return_branch_id")
    private Branch returnBranch;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private boolean withDriver = false;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "driver_id")
    private AppUser driver;

    @Enumerated(EnumType.STRING)
    private TripStatus tripStatus = TripStatus.NOT_ASSIGNED;

    @Enumerated(EnumType.STRING)
    private BookingStatus status = BookingStatus.CONFIRMED;

    @Column(precision = 12, scale = 2)
    private BigDecimal estimatedAmount = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal depositAmount = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal branchChangeFee = BigDecimal.ZERO;

    private LocalDateTime createdAt;

    private LocalDateTime cancelledAt;

    private boolean pickupReminderSent = false;

    private boolean returnReminderSent = false;

    private boolean lateNotified = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public AppUser getCustomer() { return customer; }
    public void setCustomer(AppUser customer) { this.customer = customer; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    public Branch getPickupBranch() { return pickupBranch; }
    public void setPickupBranch(Branch pickupBranch) { this.pickupBranch = pickupBranch; }

    public Branch getReturnBranch() { return returnBranch; }
    public void setReturnBranch(Branch returnBranch) { this.returnBranch = returnBranch; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public boolean isWithDriver() { return withDriver; }
    public void setWithDriver(boolean withDriver) { this.withDriver = withDriver; }

    public AppUser getDriver() { return driver; }
    public void setDriver(AppUser driver) { this.driver = driver; }

    public TripStatus getTripStatus() { return tripStatus; }
    public void setTripStatus(TripStatus tripStatus) { this.tripStatus = tripStatus; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public BigDecimal getEstimatedAmount() { return estimatedAmount; }
    public void setEstimatedAmount(BigDecimal estimatedAmount) { this.estimatedAmount = estimatedAmount; }

    public BigDecimal getDepositAmount() { return depositAmount; }
    public void setDepositAmount(BigDecimal depositAmount) { this.depositAmount = depositAmount; }

    public BigDecimal getBranchChangeFee() { return branchChangeFee; }
    public void setBranchChangeFee(BigDecimal branchChangeFee) { this.branchChangeFee = branchChangeFee; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }

    public boolean isPickupReminderSent() { return pickupReminderSent; }
    public void setPickupReminderSent(boolean pickupReminderSent) { this.pickupReminderSent = pickupReminderSent; }

    public boolean isReturnReminderSent() { return returnReminderSent; }
    public void setReturnReminderSent(boolean returnReminderSent) { this.returnReminderSent = returnReminderSent; }

    public boolean isLateNotified() { return lateNotified; }
    public void setLateNotified(boolean lateNotified) { this.lateNotified = lateNotified; }

}
