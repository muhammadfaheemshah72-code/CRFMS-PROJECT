package com.driveeasy.crfms.billing;

import com.driveeasy.crfms.domain.Booking;
import com.driveeasy.crfms.domain.Rental;
import com.driveeasy.crfms.domain.Vehicle;
import com.driveeasy.crfms.domain.VehicleCategory;

import java.time.Duration;
import java.time.LocalDateTime;

/** All the data a charge needs to calculate its amount. */
public class BillingContext {

    private final Rental rental;

    public BillingContext(Rental rental) {
        this.rental = rental;
    }

    public Rental getRental() { return rental; }

    public Booking getBooking() { return rental.getBooking(); }

    public Vehicle getVehicle() { return rental.getBooking().getVehicle(); }

    public VehicleCategory getCategory() { return getVehicle().getCategory(); }

    public LocalDateTime getReturnedAt() { return rental.getReturnedAt(); }

    /** Number of rental days booked (every started 24 hours counts, minimum 1). */
    public long getRentalDays() {
        long minutes = Duration.between(getBooking().getStartTime(), getBooking().getEndTime()).toMinutes();
        long days = (minutes + 1439) / 1440;
        return Math.max(1, days);
    }
}
