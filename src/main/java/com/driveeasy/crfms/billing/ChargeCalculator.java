package com.driveeasy.crfms.billing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * Abstract parent of all charges. Each subclass has its own formula in calculate().
 * BillingService only knows this class, so a new charge (for example Toll Tax)
 * is added by writing a new subclass and no old code changes (OCP).
 */
public abstract class ChargeCalculator {

    /** Returns the invoice line, or empty when this charge does not apply. */
    public abstract Optional<ChargeLine> calculate(BillingContext context);

    protected BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    protected BigDecimal money(long value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }
}
