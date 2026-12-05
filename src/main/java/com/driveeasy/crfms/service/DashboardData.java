package com.driveeasy.crfms.service;

import com.driveeasy.crfms.domain.Booking;
import com.driveeasy.crfms.domain.MaintenanceRecord;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Everything shown on the admin / fleet manager dashboard. */
public class DashboardData {

    public BigDecimal totalRevenue = BigDecimal.ZERO;
    public List<Stat> revenuePerBranch = new ArrayList<>();
    public long activeRentals;
    public long lateRentalCount;
    public List<Booking> lateRentals = new ArrayList<>();
    public List<Stat> mostRented = new ArrayList<>();
    public List<Stat> fleetUsage = new ArrayList<>();
    public long totalVehicles;
    public double usagePercent;
    public List<DueInfo> maintenanceDue = new ArrayList<>();
    public List<MaintenanceRecord> maintenanceOpen = new ArrayList<>();
    public long pendingVerifications;
    public long openComplaints;
    public double averageRating;
    public long totalBookings;
}
