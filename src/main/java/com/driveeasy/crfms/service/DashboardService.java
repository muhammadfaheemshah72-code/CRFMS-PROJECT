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


/** Numbers for the dashboards. */
@Service
public class DashboardService {

    private final InvoiceRepository invoices;
    private final BookingRepository bookings;
    private final VehicleRepository vehicles;
    private final UserRepository users;
    private final ComplaintRepository complaints;
    private final FeedbackRepository feedbacks;
    private final MaintenanceService maintenance;

    public DashboardService(InvoiceRepository invoices, BookingRepository bookings, VehicleRepository vehicles,
                            UserRepository users, ComplaintRepository complaints, FeedbackRepository feedbacks,
                            MaintenanceService maintenance) {
        this.invoices = invoices;
        this.bookings = bookings;
        this.vehicles = vehicles;
        this.users = users;
        this.complaints = complaints;
        this.feedbacks = feedbacks;
        this.maintenance = maintenance;
    }

    public DashboardData analytics() {
        DashboardData d = new DashboardData();
        BigDecimal revenue = invoices.totalRevenue();
        d.totalRevenue = revenue == null ? BigDecimal.ZERO : revenue;
        double maxRevenue = 0;
        for (Object[] row : invoices.revenuePerBranch()) {
            Stat s = new Stat((String) row[0], ((Number) row[1]).doubleValue());
            maxRevenue = Math.max(maxRevenue, s.value);
            d.revenuePerBranch.add(s);
        }
        for (Stat s : d.revenuePerBranch) {
            s.percent = maxRevenue == 0 ? 0 : Math.round(s.value * 100.0 / maxRevenue);
        }
        List<Booking> active = bookings.findByStatusOrderByStartTimeAsc(BookingStatus.ACTIVE);
        d.activeRentals = active.size();
        LocalDateTime now = LocalDateTime.now();
        for (Booking b : active) {
            if (b.getEndTime().isBefore(now)) {
                d.lateRentals.add(b);
            }
        }
        d.lateRentalCount = d.lateRentals.size();
        List<Object[]> rented = bookings.mostRentedVehicles(List.of(BookingStatus.COMPLETED, BookingStatus.ACTIVE));
        double maxRented = 0;
        for (int i = 0; i < rented.size() && i < 5; i++) {
            Stat s = new Stat((String) rented.get(i)[0], ((Number) rented.get(i)[1]).doubleValue());
            maxRented = Math.max(maxRented, s.value);
            d.mostRented.add(s);
        }
        for (Stat s : d.mostRented) {
            s.percent = maxRented == 0 ? 0 : Math.round(s.value * 100.0 / maxRented);
        }
        d.totalVehicles = vehicles.countByActiveTrue();
        for (VehicleStatus st : VehicleStatus.values()) {
            Stat s = new Stat(st.name().replace('_', ' '), vehicles.countByActiveTrueAndStatus(st));
            s.percent = d.totalVehicles == 0 ? 0 : Math.round(s.value * 100.0 / d.totalVehicles);
            d.fleetUsage.add(s);
        }
        long inUse = vehicles.countByActiveTrueAndStatus(VehicleStatus.RENTED) + vehicles.countByActiveTrueAndStatus(VehicleStatus.BOOKED);
        d.usagePercent = d.totalVehicles == 0 ? 0 : Math.round(inUse * 1000.0 / d.totalVehicles) / 10.0;
        d.maintenanceDue = maintenance.dueVehicles();
        d.maintenanceOpen = maintenance.open();
        d.pendingVerifications = users.findByVerificationStatusOrderByNameAsc(VerificationStatus.PENDING).size();
        d.openComplaints = complaints.countByStatus(ComplaintStatus.OPEN);
        Double avg = feedbacks.averageRating();
        d.averageRating = avg == null ? 0 : Math.round(avg * 10.0) / 10.0;
        d.totalBookings = bookings.count();
        return d;
    }
}
