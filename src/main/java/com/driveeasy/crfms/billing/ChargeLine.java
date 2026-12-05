package com.driveeasy.crfms.billing;

import java.math.BigDecimal;

/** One line of the invoice: description and amount. */
public class ChargeLine {

    private final String description;
    private final BigDecimal amount;

    public ChargeLine(String description, BigDecimal amount) {
        this.description = description;
        this.amount = amount;
    }

    public String getDescription() { return description; }

    public BigDecimal getAmount() { return amount; }
}
