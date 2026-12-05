package com.driveeasy.crfms.billing;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;

@Component
@Order(10)
public class RentCharge extends ChargeCalculator {

    @Override
    public Optional<ChargeLine> calculate(BillingContext c) {
        long days = c.getRentalDays();
        BigDecimal rate = c.getVehicle().getDailyRate();
        BigDecimal amount = money(rate.multiply(BigDecimal.valueOf(days)));
        return Optional.of(new ChargeLine("Rent: " + days + " day(s) x Rs " + rate.setScale(0, java.math.RoundingMode.HALF_UP), amount));
    }
}
