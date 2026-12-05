package com.driveeasy.crfms.billing;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;

@Component
@Order(30)
public class BranchChangeCharge extends ChargeCalculator {

    @Override
    public Optional<ChargeLine> calculate(BillingContext c) {
        BigDecimal fee = c.getBooking().getBranchChangeFee();
        if (fee == null || fee.signum() <= 0) {
            return Optional.empty();
        }
        return Optional.of(new ChargeLine("Return to a different branch fee", money(fee)));
    }
}
