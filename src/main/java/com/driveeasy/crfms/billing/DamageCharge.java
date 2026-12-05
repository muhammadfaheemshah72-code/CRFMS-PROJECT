package com.driveeasy.crfms.billing;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;

@Component
@Order(70)
public class DamageCharge extends ChargeCalculator {

    @Override
    public Optional<ChargeLine> calculate(BillingContext c) {
        BigDecimal cost = c.getRental().getDamageCost();
        if (cost == null || cost.signum() <= 0) {
            return Optional.empty();
        }
        String notes = c.getRental().getDamageNotes();
        String text = (notes == null || notes.isBlank()) ? "Damage charges" : "Damage charges: " + notes;
        return Optional.of(new ChargeLine(text, money(cost)));
    }
}
