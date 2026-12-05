package com.driveeasy.crfms.service;

import com.driveeasy.crfms.domain.Booking;
import com.driveeasy.crfms.domain.Rental;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

/** Only job: write the text of the digital rental agreement. */
@Service
public class AgreementService {

    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    public String build(Booking b, Rental r) {
        StringBuilder s = new StringBuilder();
        s.append("DRIVEEASY RENTALS - RENTAL AGREEMENT\n");
        s.append("Booking #").append(b.getId()).append("\n");
        s.append("Customer: ").append(b.getCustomer().getName()).append(" (CNIC ").append(b.getCustomer().getCnic()).append(")\n");
        s.append("Vehicle: ").append(b.getVehicle().getTitle()).append("\n");
        s.append("Type: ").append(b.isWithDriver() ? "With driver" : "Self-drive").append("\n");
        s.append("Period: ").append(F.format(b.getStartTime())).append(" to ").append(F.format(b.getEndTime())).append("\n");
        s.append("Pickup branch: ").append(b.getPickupBranch().getName()).append(", return branch: ").append(b.getReturnBranch().getName()).append("\n");
        s.append("Odometer at pickup: ").append(r.getPickupOdometer()).append(" km, fuel at pickup: ").append(r.getPickupFuel()).append("%\n");
        s.append("Security deposit: Rs ").append(b.getDepositAmount().setScale(0, java.math.RoundingMode.HALF_UP)).append("\n\n");
        s.append("TERMS\n");
        s.append("1. The customer will return the vehicle on time. Every late hour has a late fine.\n");
        s.append("2. The vehicle must be returned with the same fuel level. A fuel shortfall is charged.\n");
        s.append("3. Kilometres above the free limit are charged per extra km.\n");
        s.append("4. The customer pays for any damage found in the return inspection.\n");
        s.append("5. The final bill is deducted from the security deposit and the rest is refunded.\n");
        s.append("6. Only the customer named above may drive a self-drive vehicle.\n");
        return s.toString();
    }
}
