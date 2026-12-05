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


/** Fleet management and the automatic vehicle status. */
@Service
public class VehicleService {

    private final VehicleRepository vehicles;
    private final CategoryRepository categories;
    private final BranchRepository branches;
    private final BookingRepository bookings;
    private final FileStorageService files;

    public VehicleService(VehicleRepository vehicles, CategoryRepository categories, BranchRepository branches,
                          BookingRepository bookings, FileStorageService files) {
        this.vehicles = vehicles;
        this.categories = categories;
        this.branches = branches;
        this.bookings = bookings;
        this.files = files;
    }

    public List<Vehicle> all() {
        return vehicles.findByActiveTrueOrderByMakeAscModelAsc();
    }

    public Vehicle get(Long id) {
        return vehicles.findById(id).orElseThrow(() -> new BusinessException("Vehicle not found."));
    }

    @Transactional
    public Vehicle save(Long id, String plate, String make, String model, int year, Long categoryId, Long branchId,
                        BigDecimal dailyRate, Transmission transmission, int fuel, int odometer,
                        int serviceKm, int serviceDays, List<MultipartFile> photos) {
        if (plate == null || plate.isBlank() || make == null || make.isBlank() || model == null || model.isBlank()) {
            throw new BusinessException("Plate number, make and model are required.");
        }
        if (dailyRate == null || dailyRate.signum() <= 0) {
            throw new BusinessException("Daily rate must be more than 0.");
        }
        if (fuel < 0 || fuel > 100 || odometer < 0) {
            throw new BusinessException("Fuel must be 0 to 100 and odometer cannot be negative.");
        }
        Vehicle v = id == null ? new Vehicle() : get(id);
        Optional<Vehicle> same = vehicles.findByPlateNumber(plate.trim().toUpperCase());
        if (same.isPresent() && (id == null || !same.get().getId().equals(id))) {
            throw new BusinessException("A vehicle with this plate number already exists.");
        }
        v.setPlateNumber(plate.trim().toUpperCase());
        v.setMake(make.trim());
        v.setModel(model.trim());
        v.setModelYear(year);
        v.setCategory(categories.findById(categoryId).orElseThrow(() -> new BusinessException("Choose a category.")));
        v.setBranch(branches.findById(branchId).orElseThrow(() -> new BusinessException("Choose a branch.")));
        v.setDailyRate(dailyRate);
        v.setTransmission(transmission);
        v.setFuelLevel(fuel);
        v.setOdometer(odometer);
        v.setServiceIntervalKm(serviceKm);
        v.setServiceIntervalDays(serviceDays);
        if (id == null) {
            v.setLastServiceKm(odometer);
            v.setLastServiceDate(LocalDate.now());
        }
        if (photos != null) {
            List<String> names = new ArrayList<>(v.getPhotoList());
            for (MultipartFile f : photos) {
                if (files.hasFile(f)) {
                    names.add(files.store(f));
                }
            }
            v.setPhotos(String.join(",", names));
        }
        return vehicles.save(v);
    }

    @Transactional
    public void remove(Long id) {
        Vehicle v = get(id);
        if (v.getStatus() == VehicleStatus.RENTED
                || bookings.countFutureByVehicle(id, BookingStatus.CONFIRMED, LocalDateTime.now()) > 0
                || bookings.countFutureByVehicle(id, BookingStatus.ACTIVE, LocalDateTime.now().minusYears(5)) > 0) {
            throw new BusinessException("This vehicle has active or future bookings. It cannot be removed now.");
        }
        v.setActive(false);
        vehicles.save(v);
    }

    /** Status changes by itself: Rented when a rental is active, Booked when a pickup is near, otherwise Available. */
    @Transactional
    public void refreshStatus(Vehicle v) {
        if (v.getStatus() == VehicleStatus.UNDER_MAINTENANCE) {
            return;
        }
        VehicleStatus status = VehicleStatus.AVAILABLE;
        if (!bookings.findByVehicleIdAndStatus(v.getId(), BookingStatus.ACTIVE).isEmpty()) {
            status = VehicleStatus.RENTED;
        } else {
            LocalDateTime now = LocalDateTime.now();
            for (Booking b : bookings.findByVehicleIdAndStatus(v.getId(), BookingStatus.CONFIRMED)) {
                if (b.getEndTime().isAfter(now) && b.getStartTime().isBefore(now.plusHours(24))) {
                    status = VehicleStatus.BOOKED;
                    break;
                }
            }
        }
        if (v.getStatus() != status) {
            v.setStatus(status);
            vehicles.save(v);
        }
    }

    @Transactional
    public void refreshAll() {
        for (Vehicle v : vehicles.findByActiveTrueOrderByMakeAscModelAsc()) {
            refreshStatus(v);
        }
    }
}
