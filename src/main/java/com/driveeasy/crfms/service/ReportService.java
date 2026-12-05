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


/** CSV reports that can be exported. */
@Service
public class ReportService {

    private final InvoiceRepository invoices;
    private final VehicleRepository vehicles;
    private final MaintenanceService maintenance;

    public ReportService(InvoiceRepository invoices, VehicleRepository vehicles, MaintenanceService maintenance) {
        this.invoices = invoices;
        this.vehicles = vehicles;
        this.maintenance = maintenance;
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        String v = value.replace("\"", "\"\"");
        return "\"" + v + "\"";
    }

    public String revenuePerBranch() {
        StringBuilder s = new StringBuilder("Branch,Revenue (Rs)\n");
        for (Object[] row : invoices.revenuePerBranch()) {
            s.append(csv((String) row[0])).append(',').append(((Number) row[1]).doubleValue()).append('\n');
        }
        return s.toString();
    }

    public String invoicesReport() {
        StringBuilder s = new StringBuilder("Invoice,Date,Customer,Vehicle,Branch,Total,Deposit,Refund,Amount due\n");
        for (Invoice i : invoices.findAllByOrderByCreatedAtDesc()) {
            Booking b = i.getRental().getBooking();
            s.append(csv(i.getInvoiceNumber())).append(',')
                    .append(csv(i.getCreatedAt().toString())).append(',')
                    .append(csv(b.getCustomer().getName())).append(',')
                    .append(csv(b.getVehicle().getTitle())).append(',')
                    .append(csv(i.getBranch().getName())).append(',')
                    .append(i.getTotal()).append(',').append(i.getDepositPaid()).append(',')
                    .append(i.getRefundAmount()).append(',').append(i.getAmountDue()).append('\n');
        }
        return s.toString();
    }

    public String fleetReport() {
        StringBuilder s = new StringBuilder("Plate,Vehicle,Category,Branch,Status,Odometer,Fuel %,Last service km\n");
        for (Vehicle v : vehicles.findByActiveTrueOrderByMakeAscModelAsc()) {
            s.append(csv(v.getPlateNumber())).append(',').append(csv(v.getMake() + " " + v.getModel())).append(',')
                    .append(csv(v.getCategory().getName())).append(',').append(csv(v.getBranch().getName())).append(',')
                    .append(v.getStatus()).append(',').append(v.getOdometer()).append(',').append(v.getFuelLevel()).append(',')
                    .append(v.getLastServiceKm()).append('\n');
        }
        return s.toString();
    }

    public String maintenanceReport() {
        StringBuilder s = new StringBuilder("Vehicle,Reason\n");
        for (DueInfo d : maintenance.dueVehicles()) {
            s.append(csv(d.vehicle.getTitle())).append(',').append(csv(d.reason)).append('\n');
        }
        return s.toString();
    }
}
