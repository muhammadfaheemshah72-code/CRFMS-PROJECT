package com.driveeasy.crfms.billing;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;

@Component
@Order(50)
public class FuelShortfallCharge extends ChargeCalculator {

    @Override
    public Optional<ChargeLine> calculate(BillingContext c) {
        Integer returnFuel = c.getRental().getReturnFuel();
        if (returnFuel == null) {
            return Optional.empty();
        }
        int shortfall = c.getRental().getPickupFuel() - returnFuel;
        if (shortfall <= 0) {
            return Optional.empty();
        }
        BigDecimal rate = c.getCategory().getFuelShortfallRatePerPercent();
        BigDecimal amount = money(rate.multiply(BigDecimal.valueOf(shortfall)));
        return Optional.of(new ChargeLine("Fuel shortfall: " + shortfall + "% x Rs " + rate.setScale(0, java.math.RoundingMode.HALF_UP), amount));
    }
}
