package com.driveeasy.crfms.billing;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;

@Component
@Order(60)
public class ExtraMileageCharge extends ChargeCalculator {

    @Override
    public Optional<ChargeLine> calculate(BillingContext c) {
        Integer returnOdometer = c.getRental().getReturnOdometer();
        if (returnOdometer == null) {
            return Optional.empty();
        }
        long driven = returnOdometer - c.getRental().getPickupOdometer();
        long allowed = (long) c.getCategory().getFreeKmPerDay() * c.getRentalDays();
        long extra = driven - allowed;
        if (extra <= 0) {
            return Optional.empty();
        }
        BigDecimal rate = c.getCategory().getExtraKmRate();
        BigDecimal amount = money(rate.multiply(BigDecimal.valueOf(extra)));
        return Optional.of(new ChargeLine("Extra mileage: " + extra + " km x Rs " + rate.setScale(0, java.math.RoundingMode.HALF_UP) + " (driven " + driven + " km, free " + allowed + " km)", amount));
    }
}
