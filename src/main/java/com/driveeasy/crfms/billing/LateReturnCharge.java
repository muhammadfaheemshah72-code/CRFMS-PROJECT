package com.driveeasy.crfms.billing;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;

@Component
@Order(40)
public class LateReturnCharge extends ChargeCalculator {

    @Override
    public Optional<ChargeLine> calculate(BillingContext c) {
        if (c.getReturnedAt() == null || !c.getReturnedAt().isAfter(c.getBooking().getEndTime())) {
            return Optional.empty();
        }
        long minutesLate = Duration.between(c.getBooking().getEndTime(), c.getReturnedAt()).toMinutes();
        long hoursLate = (minutesLate + 59) / 60;
        BigDecimal rate = c.getCategory().getLateFinePerHour();
        BigDecimal amount = money(rate.multiply(BigDecimal.valueOf(hoursLate)));
        return Optional.of(new ChargeLine("Late return fine: " + hoursLate + " hour(s) x Rs " + rate.setScale(0, java.math.RoundingMode.HALF_UP), amount));
    }
}
