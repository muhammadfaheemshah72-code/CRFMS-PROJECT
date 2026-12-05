package com.driveeasy.crfms.service;

import com.driveeasy.crfms.domain.*;
import com.driveeasy.crfms.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;

import com.driveeasy.crfms.billing.PaymentSimulator;

/** Booking, deposit payment, cancellation and driver assignment. */
@Service
public class BookingService {

    private final BookingRepository bookings;
    private final VehicleRepository vehicles;
    private final BranchRepository branches;
    private final UserRepository users;
    private final PaymentRepository payments;
    private final RentalRepository rentals;
    private final AvailabilityService availability;
    private final EligibilityService eligibility;
    private final PaymentSimulator paymentSimulator;
    private final VehicleService vehicleService;
    private final NotificationService notifications;
    private final BigDecimal branchChangeFee;

    public BookingService(BookingRepository bookings, VehicleRepository vehicles, BranchRepository branches,
                          UserRepository users, PaymentRepository payments, RentalRepository rentals,
                          AvailabilityService availability, EligibilityService eligibility,
                          PaymentSimulator paymentSimulator, VehicleService vehicleService,
                          NotificationService notifications,
                          @Value("${crfms.branch-change-fee:2000}") BigDecimal branchChangeFee) {
        this.bookings = bookings;
        this.vehicles = vehicles;
        this.branches = branches;
        this.users = users;
        this.payments = payments;
        this.rentals = rentals;
        this.availability = availability;
        this.eligibility = eligibility;
        this.paymentSimulator = paymentSimulator;
        this.vehicleService = vehicleService;
        this.notifications = notifications;
        this.branchChangeFee = branchChangeFee;
    }

    public Estimate estimate(Vehicle vehicle, LocalDateTime start, LocalDateTime end, boolean withDriver, Long returnBranchId) {
        Estimate e = new Estimate();
        long minutes = Duration.between(start, end).toMinutes();
        e.days = Math.max(1, (minutes + 1439) / 1440);
        e.rent = vehicle.getDailyRate().multiply(BigDecimal.valueOf(e.days));
        if (withDriver) {
            e.driver = vehicle.getCategory().getDriverDailyCharge().multiply(BigDecimal.valueOf(e.days));
        }
        if (returnBranchId != null && !returnBranchId.equals(vehicle.getBranch().getId())) {
            e.branchFee = branchChangeFee;
        }
        e.total = e.rent.add(e.driver).add(e.branchFee).setScale(2, RoundingMode.HALF_UP);
        e.deposit = vehicle.getCategory().getSecurityDeposit();
        return e;
    }

    @Transactional
    public Booking create(AppUser customer, Long vehicleId, LocalDateTime start, LocalDateTime end,
                          boolean withDriver, Long returnBranchId, String cardNumber) {
        if (start == null || end == null) {
            throw new BusinessException("Choose the pickup and return date and time.");
        }
        if (start.isBefore(LocalDateTime.now().minusMinutes(10))) {
            throw new BusinessException("Pickup time cannot be in the past.");
        }
        if (Duration.between(start, end).toMinutes() < 60) {
            throw new BusinessException("Return time must be at least 1 hour after pickup.");
        }
        if (Duration.between(start, end).toDays() > 60) {
            throw new BusinessException("A rental cannot be longer than 60 days.");
        }
        // Lock the vehicle row so two customers can never book the same vehicle together.
        Vehicle vehicle = vehicles.findByIdForUpdate(vehicleId).orElseThrow(() -> new BusinessException("Vehicle not found."));
        availability.assertAvailable(vehicle, start, end);
        eligibility.assertCanBook(customer, withDriver, vehicle.getCategory(), start, end);
        Branch returnBranch = vehicle.getBranch();
        if (returnBranchId != null) {
            returnBranch = branches.findById(returnBranchId).orElseThrow(() -> new BusinessException("Return branch not found."));
        }
        Estimate est = estimate(vehicle, start, end, withDriver, returnBranch.getId());
        String reference = paymentSimulator.pay(est.deposit, cardNumber);

        Booking b = new Booking();
        b.setCustomer(customer);
        b.setVehicle(vehicle);
        b.setPickupBranch(vehicle.getBranch());
        b.setReturnBranch(returnBranch);
        b.setStartTime(start);
        b.setEndTime(end);
        b.setWithDriver(withDriver);
        b.setStatus(BookingStatus.CONFIRMED);
        b.setTripStatus(TripStatus.NOT_ASSIGNED);
        b.setEstimatedAmount(est.total);
        b.setDepositAmount(est.deposit);
        b.setBranchChangeFee(est.branchFee);
        b.setCreatedAt(LocalDateTime.now());
        b = bookings.save(b);

        Payment p = new Payment();
        p.setBooking(b);
        p.setType(PaymentType.DEPOSIT);
        p.setAmount(est.deposit);
        p.setReferenceNo(reference);
        p.setNote("Security deposit (simulated payment)");
        p.setCreatedAt(LocalDateTime.now());
        payments.save(p);

        vehicleService.refreshStatus(vehicle);
        notifications.notifyUser(customer, "BOOKING", "Booking #" + b.getId() + " confirmed for " + vehicle.getTitle() + ".", "/customer/bookings/" + b.getId());
        if (withDriver) {
            notifications.notifyRole(Role.MANAGER, "DRIVER", "Booking #" + b.getId() + " needs a driver.", "/manager/drivers");
        }
        return b;
    }

    @Transactional
    public void cancel(AppUser customer, Long bookingId) {
        Booking b = bookings.findById(bookingId).orElseThrow(() -> new BusinessException("Booking not found."));
        if (!b.getCustomer().getId().equals(customer.getId())) {
            throw new BusinessException("This is not your booking.");
        }
        if (b.getStatus() != BookingStatus.CONFIRMED || rentals.findByBooking(b).isPresent()) {
            throw new BusinessException("Only a confirmed booking that is not picked up yet can be cancelled.");
        }
        long hoursBefore = Duration.between(LocalDateTime.now(), b.getStartTime()).toHours();
        BigDecimal refund = hoursBefore >= 24 ? b.getDepositAmount()
                : b.getDepositAmount().multiply(new BigDecimal("0.80")).setScale(2, RoundingMode.HALF_UP);
        b.setStatus(BookingStatus.CANCELLED);
        b.setCancelledAt(LocalDateTime.now());
        if (b.getDriver() != null) {
            b.setTripStatus(TripStatus.NOT_ASSIGNED);
        }
        bookings.save(b);
        if (refund.signum() > 0) {
            Payment p = new Payment();
            p.setBooking(b);
            p.setType(PaymentType.REFUND);
            p.setAmount(refund);
            p.setReferenceNo("REF-" + b.getId());
            p.setNote(hoursBefore >= 24 ? "Full deposit refund" : "Deposit refund after 20% cancellation fee");
            p.setCreatedAt(LocalDateTime.now());
            payments.save(p);
        }
        vehicleService.refreshStatus(b.getVehicle());
        notifications.notifyUser(customer, "BOOKING", "Booking #" + b.getId() + " cancelled. Refund: Rs " + refund.setScale(0, RoundingMode.HALF_UP) + ".", "/customer/bookings/" + b.getId());
        if (b.getDriver() != null) {
            notifications.notifyUser(b.getDriver(), "TRIP", "Trip for booking #" + b.getId() + " was cancelled.", "/driver/dashboard");
        }
    }

    public List<AppUser> availableDrivers(Booking b) {
        List<AppUser> result = new ArrayList<>();
        for (AppUser d : users.findByRoleAndActiveTrueOrderByNameAsc(Role.DRIVER)) {
            if (bookings.countDriverOverlap(d.getId(), AvailabilityService.BLOCKING, b.getStartTime(), b.getEndTime()) == 0) {
                result.add(d);
            }
        }
        return result;
    }

    @Transactional
    public void assignDriver(Long bookingId, Long driverId) {
        Booking b = bookings.findById(bookingId).orElseThrow(() -> new BusinessException("Booking not found."));
        if (!b.isWithDriver()) {
            throw new BusinessException("This booking is self-drive. No driver is needed.");
        }
        if (b.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessException("A driver can be assigned only to a confirmed booking.");
        }
        AppUser d = users.findById(driverId).orElseThrow(() -> new BusinessException("Driver not found."));
        if (d.getRole() != Role.DRIVER || !d.isActive()) {
            throw new BusinessException("Choose an active driver.");
        }
        boolean same = b.getDriver() != null && b.getDriver().getId().equals(driverId);
        if (!same && bookings.countDriverOverlap(driverId, AvailabilityService.BLOCKING, b.getStartTime(), b.getEndTime()) > 0) {
            throw new BusinessException("This driver is already assigned to another trip in this time.");
        }
        b.setDriver(d);
        b.setTripStatus(TripStatus.ASSIGNED);
        bookings.save(b);
        notifications.notifyUser(d, "TRIP", "New trip assigned: booking #" + b.getId() + " (" + b.getVehicle().getTitle() + ").", "/driver/dashboard");
        notifications.notifyUser(b.getCustomer(), "DRIVER", "Driver " + d.getName() + " is assigned to your booking #" + b.getId() + ".", "/customer/bookings/" + b.getId());
    }

    @Transactional
    public void updateTripStatus(AppUser driver, Long bookingId, TripStatus next) {
        Booking b = bookings.findById(bookingId).orElseThrow(() -> new BusinessException("Trip not found."));
        if (b.getDriver() == null || !b.getDriver().getId().equals(driver.getId())) {
            throw new BusinessException("This trip is not assigned to you.");
        }
        TripStatus current = b.getTripStatus();
        boolean ok = (current == TripStatus.ASSIGNED && next == TripStatus.STARTED)
                || (current == TripStatus.STARTED && next == TripStatus.COMPLETED);
        if (!ok) {
            throw new BusinessException("Trip status can change only from Assigned to Started to Completed.");
        }
        if (next == TripStatus.STARTED && b.getStatus() != BookingStatus.ACTIVE) {
            throw new BusinessException("The trip can start after the customer has picked up the vehicle (rental active).");
        }
        b.setTripStatus(next);
        bookings.save(b);
        notifications.notifyUser(b.getCustomer(), "TRIP", "Trip status of booking #" + b.getId() + ": " + next + ".", "/customer/bookings/" + b.getId());
    }
}
