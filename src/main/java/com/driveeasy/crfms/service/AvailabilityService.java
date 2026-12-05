package com.driveeasy.crfms.service;

import com.driveeasy.crfms.domain.*;
import com.driveeasy.crfms.repository.BookingRepository;
import com.driveeasy.crfms.repository.MaintenanceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Decides if a vehicle is free for a date range. Used by search and by booking, so both always agree. */
@Service
public class AvailabilityService {

    public static final List<BookingStatus> BLOCKING = List.of(BookingStatus.CONFIRMED, BookingStatus.ACTIVE);
    private static final List<MaintenanceStatus> MAINTENANCE_BLOCKING = List.of(MaintenanceStatus.SCHEDULED, MaintenanceStatus.IN_PROGRESS);

    private final BookingRepository bookings;
    private final MaintenanceRepository maintenance;

    public AvailabilityService(BookingRepository bookings, MaintenanceRepository maintenance) {
        this.bookings = bookings;
        this.maintenance = maintenance;
    }

    /** Vehicle ids that are NOT free in this period. */
    public Set<Long> unavailableIds(LocalDateTime start, LocalDateTime end) {
        Set<Long> ids = new HashSet<>(bookings.findBusyVehicleIds(BLOCKING, start, end));
        ids.addAll(maintenance.findBlockedVehicleIds(MAINTENANCE_BLOCKING, start.toLocalDate(), end.toLocalDate()));
        return ids;
    }

    public void assertAvailable(Vehicle vehicle, LocalDateTime start, LocalDateTime end) {
        if (!vehicle.isActive()) {
            throw new BusinessException("This vehicle is not in the fleet any more.");
        }
        if (vehicle.getStatus() == VehicleStatus.UNDER_MAINTENANCE) {
            throw new BusinessException("This vehicle is under maintenance and cannot be booked.");
        }
        if (maintenance.findBlockedVehicleIds(MAINTENANCE_BLOCKING, start.toLocalDate(), end.toLocalDate()).contains(vehicle.getId())) {
            throw new BusinessException("This vehicle has a maintenance scheduled in these dates.");
        }
        if (bookings.countVehicleOverlap(vehicle.getId(), BLOCKING, start, end) > 0) {
            throw new BusinessException("This vehicle is already booked for these dates. Choose other dates or another vehicle.");
        }
    }
}
