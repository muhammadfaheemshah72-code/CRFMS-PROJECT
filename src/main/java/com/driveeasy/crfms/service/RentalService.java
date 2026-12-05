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


/** Pickup, digital agreement acceptance and return. */
@Service
public class RentalService {

    private final BookingRepository bookings;
    private final RentalRepository rentals;
    private final InspectionPhotoRepository photos;
    private final VehicleRepository vehicles;
    private final FileStorageService files;
    private final AgreementService agreements;
    private final EligibilityService eligibility;
    private final BillingService billing;
    private final VehicleService vehicleService;
    private final MaintenanceService maintenanceService;
    private final NotificationService notifications;

    public RentalService(BookingRepository bookings, RentalRepository rentals, InspectionPhotoRepository photos,
                         VehicleRepository vehicles, FileStorageService files, AgreementService agreements,
                         EligibilityService eligibility, BillingService billing, VehicleService vehicleService,
                         MaintenanceService maintenanceService, NotificationService notifications) {
        this.bookings = bookings;
        this.rentals = rentals;
        this.photos = photos;
        this.vehicles = vehicles;
        this.files = files;
        this.agreements = agreements;
        this.eligibility = eligibility;
        this.billing = billing;
        this.vehicleService = vehicleService;
        this.maintenanceService = maintenanceService;
        this.notifications = notifications;
    }

    @Transactional
    public Rental recordPickup(AppUser staff, Long bookingId, int odometer, int fuel, String notes, List<MultipartFile> pics) {
        Booking b = bookings.findById(bookingId).orElseThrow(() -> new BusinessException("Booking not found."));
        if (b.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessException("Only a confirmed booking can be picked up.");
        }
        if (rentals.findByBooking(b).isPresent()) {
            throw new BusinessException("The pickup of this booking is already recorded.");
        }
        if (LocalDateTime.now().isBefore(b.getStartTime().minusHours(24))) {
            throw new BusinessException("Pickup is allowed only from 24 hours before the booking start time.");
        }
        if (LocalDateTime.now().isAfter(b.getEndTime())) {
            throw new BusinessException("This booking period is over.");
        }
        eligibility.assertCanBook(b.getCustomer(), b.isWithDriver(), b.getVehicle().getCategory(), b.getStartTime(), b.getEndTime());
        if (b.isWithDriver() && b.getDriver() == null) {
            throw new BusinessException("Assign a driver to this booking before pickup.");
        }
        if (fuel < 0 || fuel > 100) {
            throw new BusinessException("Fuel level must be between 0 and 100.");
        }
        Vehicle v = b.getVehicle();
        if (odometer < v.getOdometer()) {
            throw new BusinessException("Odometer cannot be less than the recorded " + v.getOdometer() + " km.");
        }
        List<MultipartFile> real = new ArrayList<>();
        if (pics != null) {
            for (MultipartFile f : pics) {
                if (files.hasFile(f)) {
                    real.add(f);
                }
            }
        }
        if (real.isEmpty()) {
            throw new BusinessException("Upload at least one condition photo.");
        }
        Rental r = new Rental();
        r.setBooking(b);
        r.setStatus(RentalStatus.PICKUP_RECORDED);
        r.setPickupOdometer(odometer);
        r.setPickupFuel(fuel);
        r.setPickupNotes(notes);
        r.setPickupRecordedAt(LocalDateTime.now());
        r.setPickupStaff(staff);
        r.setAgreementText(agreements.build(b, r));
        r = rentals.save(r);
        savePhotos(r, PhotoType.PICKUP, real);
        v.setOdometer(odometer);
        v.setFuelLevel(fuel);
        vehicles.save(v);
        notifications.notifyUser(b.getCustomer(), "PICKUP", "Pickup recorded for booking #" + b.getId() + ". Please read and accept the digital agreement.", "/customer/bookings/" + b.getId());
        return r;
    }

    @Transactional
    public void acceptAgreement(AppUser customer, Long rentalId) {
        Rental r = rentals.findById(rentalId).orElseThrow(() -> new BusinessException("Rental not found."));
        Booking b = r.getBooking();
        if (!b.getCustomer().getId().equals(customer.getId())) {
            throw new BusinessException("This is not your rental.");
        }
        if (r.getStatus() != RentalStatus.PICKUP_RECORDED) {
            throw new BusinessException("The agreement is already accepted.");
        }
        r.setAgreementAccepted(true);
        r.setAcceptedAt(LocalDateTime.now());
        r.setStatus(RentalStatus.ACTIVE);
        rentals.save(r);
        b.setStatus(BookingStatus.ACTIVE);
        bookings.save(b);
        vehicleService.refreshStatus(b.getVehicle());
        notifications.notifyUser(customer, "PICKUP", "Agreement accepted. Your rental is now active. Return time: " + b.getEndTime().toString().replace('T', ' ') + ".", "/customer/bookings/" + b.getId());
    }

    @Transactional
    public Invoice recordReturn(AppUser staff, Long rentalId, int odometer, int fuel, BigDecimal damageCost,
                                String damageNotes, String notes, List<MultipartFile> pics) {
        Rental r = rentals.findById(rentalId).orElseThrow(() -> new BusinessException("Rental not found."));
        if (r.getStatus() != RentalStatus.ACTIVE) {
            throw new BusinessException("Only an active rental (agreement accepted) can be returned.");
        }
        if (odometer < r.getPickupOdometer()) {
            throw new BusinessException("Return odometer cannot be less than the pickup odometer (" + r.getPickupOdometer() + " km).");
        }
        if (fuel < 0 || fuel > 100) {
            throw new BusinessException("Fuel level must be between 0 and 100.");
        }
        if (damageCost != null && damageCost.signum() < 0) {
            throw new BusinessException("Damage cost cannot be negative.");
        }
        List<MultipartFile> real = new ArrayList<>();
        if (pics != null) {
            for (MultipartFile f : pics) {
                if (files.hasFile(f)) {
                    real.add(f);
                }
            }
        }
        if (real.isEmpty()) {
            throw new BusinessException("Upload at least one return condition photo.");
        }
        Booking b = r.getBooking();
        r.setReturnOdometer(odometer);
        r.setReturnFuel(fuel);
        r.setReturnNotes(notes);
        r.setDamageCost(damageCost == null ? BigDecimal.ZERO : damageCost);
        r.setDamageNotes(damageNotes);
        r.setReturnedAt(LocalDateTime.now());
        r.setReturnStaff(staff);
        r.setStatus(RentalStatus.RETURNED);
        rentals.save(r);
        savePhotos(r, PhotoType.RETURN, real);

        b.setStatus(BookingStatus.COMPLETED);
        if (b.getDriver() != null && b.getTripStatus() != TripStatus.COMPLETED) {
            b.setTripStatus(TripStatus.COMPLETED);
        }
        bookings.save(b);

        Vehicle v = b.getVehicle();
        v.setOdometer(odometer);
        v.setFuelLevel(fuel);
        v.setBranch(b.getReturnBranch());
        vehicles.save(v);
        vehicleService.refreshStatus(v);

        Invoice invoice = billing.generateInvoice(r);
        maintenanceService.checkVehicleDue(v);
        if (r.getReturnedAt().isAfter(b.getEndTime())) {
            notifications.notifyUser(b.getCustomer(), "LATE", "Booking #" + b.getId() + " was returned late. A late fine is added to the invoice.", "/invoice/" + invoice.getId());
        }
        return invoice;
    }

    public List<InspectionPhoto> photosOf(Rental r) {
        return photos.findByRentalOrderByUploadedAtAsc(r);
    }

    private void savePhotos(Rental r, PhotoType type, List<MultipartFile> pics) {
        for (MultipartFile f : pics) {
            InspectionPhoto p = new InspectionPhoto();
            p.setRental(r);
            p.setType(type);
            p.setFilePath(files.store(f));
            p.setUploadedAt(LocalDateTime.now());
            photos.save(p);
        }
    }
}
