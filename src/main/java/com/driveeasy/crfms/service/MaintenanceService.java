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


/** Service schedule by kilometres or date, alerts and history. */
@Service
public class MaintenanceService {

    private final MaintenanceRepository records;
    private final VehicleRepository vehicles;
    private final BookingRepository bookings;
    private final VehicleService vehicleService;
    private final NotificationService notifications;

    public MaintenanceService(MaintenanceRepository records, VehicleRepository vehicles, BookingRepository bookings,
                              VehicleService vehicleService, NotificationService notifications) {
        this.records = records;
        this.vehicles = vehicles;
        this.bookings = bookings;
        this.vehicleService = vehicleService;
        this.notifications = notifications;
    }

    public List<MaintenanceRecord> all() {
        return records.findAllByOrderByScheduledDateDesc();
    }

    public List<MaintenanceRecord> history(Vehicle v) {
        return records.findByVehicleOrderByScheduledDateDesc(v);
    }

    public List<MaintenanceRecord> open() {
        return records.findByStatusInOrderByScheduledDateAsc(List.of(MaintenanceStatus.SCHEDULED, MaintenanceStatus.IN_PROGRESS));
    }

    /** Returns the reason if the vehicle needs service now, otherwise null. */
    public String dueReason(Vehicle v) {
        int sinceKm = v.getOdometer() - v.getLastServiceKm();
        if (v.getServiceIntervalKm() > 0 && sinceKm >= v.getServiceIntervalKm()) {
            return "Service due by distance (" + sinceKm + " km since last service)";
        }
        if (v.getLastServiceDate() != null && v.getServiceIntervalDays() > 0
                && !LocalDate.now().isBefore(v.getLastServiceDate().plusDays(v.getServiceIntervalDays()))) {
            return "Service due by date (last service " + v.getLastServiceDate() + ")";
        }
        return null;
    }

    public List<DueInfo> dueVehicles() {
        List<DueInfo> list = new ArrayList<>();
        for (Vehicle v : vehicles.findByActiveTrueOrderByMakeAscModelAsc()) {
            String reason = dueReason(v);
            if (reason != null && v.getStatus() != VehicleStatus.UNDER_MAINTENANCE) {
                list.add(new DueInfo(v, reason));
            }
        }
        return list;
    }

    @Transactional
    public void checkVehicleDue(Vehicle v) {
        String reason = dueReason(v);
        if (reason != null && !v.isServiceAlertSent()) {
            v.setServiceAlertSent(true);
            vehicles.save(v);
            notifications.notifyRole(Role.MANAGER, "MAINTENANCE", v.getTitle() + ": " + reason, "/manager/maintenance");
            notifications.notifyRole(Role.ADMIN, "MAINTENANCE", v.getTitle() + ": " + reason, "/manager/maintenance");
        }
    }

    @Transactional
    public void checkAllDue() {
        for (Vehicle v : vehicles.findByActiveTrueOrderByMakeAscModelAsc()) {
            checkVehicleDue(v);
        }
    }

    @Transactional
    public MaintenanceRecord schedule(Long vehicleId, String type, LocalDate date, Integer dueKm, String notes) {
        if (type == null || type.isBlank()) {
            throw new BusinessException("Write the service type.");
        }
        if (date == null || date.isBefore(LocalDate.now())) {
            throw new BusinessException("Choose today or a future date for the service.");
        }
        Vehicle v = vehicleService.get(vehicleId);
        MaintenanceRecord m = new MaintenanceRecord();
        m.setVehicle(v);
        m.setType(type.trim());
        m.setScheduledDate(date);
        m.setDueKm(dueKm);
        m.setNotes(notes);
        m.setStatus(MaintenanceStatus.SCHEDULED);
        m.setCreatedAt(LocalDateTime.now());
        return records.save(m);
    }

    @Transactional
    public void start(Long recordId) {
        MaintenanceRecord m = records.findById(recordId).orElseThrow(() -> new BusinessException("Record not found."));
        if (m.getStatus() != MaintenanceStatus.SCHEDULED) {
            throw new BusinessException("Only a scheduled service can be started.");
        }
        Vehicle v = m.getVehicle();
        if (v.getStatus() == VehicleStatus.RENTED
                || !bookings.findByVehicleIdAndStatus(v.getId(), BookingStatus.ACTIVE).isEmpty()) {
            throw new BusinessException("The vehicle is rented now. Start the service after it is returned.");
        }
        m.setStatus(MaintenanceStatus.IN_PROGRESS);
        records.save(m);
        v.setStatus(VehicleStatus.UNDER_MAINTENANCE);
        vehicles.save(v);
    }

    @Transactional
    public void complete(Long recordId, Integer odometer, BigDecimal cost, String notes) {
        MaintenanceRecord m = records.findById(recordId).orElseThrow(() -> new BusinessException("Record not found."));
        if (m.getStatus() != MaintenanceStatus.IN_PROGRESS) {
            throw new BusinessException("Start the service first.");
        }
        Vehicle v = m.getVehicle();
        int km = odometer == null ? v.getOdometer() : odometer;
        m.setStatus(MaintenanceStatus.COMPLETED);
        m.setCompletedDate(LocalDate.now());
        m.setOdometerAtService(km);
        m.setCost(cost == null ? BigDecimal.ZERO : cost);
        if (notes != null && !notes.isBlank()) {
            m.setNotes(notes);
        }
        records.save(m);
        v.setOdometer(Math.max(v.getOdometer(), km));
        v.setLastServiceKm(km);
        v.setLastServiceDate(LocalDate.now());
        v.setServiceAlertSent(false);
        v.setStatus(VehicleStatus.AVAILABLE);
        vehicles.save(v);
        vehicleService.refreshStatus(v);
    }
}
