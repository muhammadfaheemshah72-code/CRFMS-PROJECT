package com.driveeasy.crfms.billing;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;

@Component
@Order(20)
public class DriverCharge extends ChargeCalculator {

    @Override
    public Optional<ChargeLine> calculate(BillingContext c) {
        if (!c.getBooking().isWithDriver()) {
            return Optional.empty();
        }
        long days = c.getRentalDays();
        BigDecimal rate = c.getCategory().getDriverDailyCharge();
        BigDecimal amount = money(rate.multiply(BigDecimal.valueOf(days)));
        return Optional.of(new ChargeLine("Driver charges: " + days + " day(s) x Rs " + rate.setScale(0, java.math.RoundingMode.HALF_UP), amount));
    }
}
