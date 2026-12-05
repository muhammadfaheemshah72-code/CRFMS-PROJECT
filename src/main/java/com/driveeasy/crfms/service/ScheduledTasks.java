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

import org.springframework.scheduling.annotation.Scheduled;

/** Background jobs: status refresh, reminders, late return alerts and maintenance alerts. */
@Service
public class ScheduledTasks {

    private final VehicleService vehicleService;
    private final BookingRepository bookings;
    private final NotificationService notifications;
    private final MaintenanceService maintenance;

    public ScheduledTasks(VehicleService vehicleService, BookingRepository bookings,
                          NotificationService notifications, MaintenanceService maintenance) {
        this.vehicleService = vehicleService;
        this.bookings = bookings;
        this.notifications = notifications;
        this.maintenance = maintenance;
    }

    @Scheduled(fixedDelay = 60000, initialDelay = 20000)
    @Transactional
    public void run() {
        vehicleService.refreshAll();
        LocalDateTime now = LocalDateTime.now();

        for (Booking b : bookings.findByStatusAndStartTimeBetween(BookingStatus.CONFIRMED, now, now.plusHours(24))) {
            if (!b.isPickupReminderSent()) {
                notifications.notifyUser(b.getCustomer(), "REMINDER", "Pickup reminder: booking #" + b.getId() + " starts at "
                        + b.getStartTime().toString().replace('T', ' ') + " at " + b.getPickupBranch().getName() + ".", "/customer/bookings/" + b.getId());
                b.setPickupReminderSent(true);
                bookings.save(b);
            }
        }
        for (Booking b : bookings.findByStatusAndEndTimeBetween(BookingStatus.ACTIVE, now, now.plusHours(24))) {
            if (!b.isReturnReminderSent()) {
                notifications.notifyUser(b.getCustomer(), "REMINDER", "Return reminder: booking #" + b.getId() + " must be returned by "
                        + b.getEndTime().toString().replace('T', ' ') + " at " + b.getReturnBranch().getName() + ".", "/customer/bookings/" + b.getId());
                b.setReturnReminderSent(true);
                bookings.save(b);
            }
        }
        for (Booking b : bookings.findByStatusAndEndTimeBefore(BookingStatus.ACTIVE, now)) {
            if (!b.isLateNotified()) {
                notifications.notifyUser(b.getCustomer(), "LATE", "Your rental #" + b.getId() + " is late. A late fine per hour is applied.", "/customer/bookings/" + b.getId());
                notifications.notifyRole(Role.STAFF, "LATE", "Late return: booking #" + b.getId() + " (" + b.getVehicle().getTitle() + ").", "/staff/returns");
                notifications.notifyRole(Role.MANAGER, "LATE", "Late return: booking #" + b.getId() + " (" + b.getVehicle().getTitle() + ").", "/manager/dashboard");
                b.setLateNotified(true);
                bookings.save(b);
            }
        }
        maintenance.checkAllDue();
    }
}
