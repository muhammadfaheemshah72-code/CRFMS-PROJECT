package com.driveeasy.crfms.service;

import java.math.BigDecimal;

/** Price estimate shown before booking. */
public class Estimate {

    public long days;
    public BigDecimal rent = BigDecimal.ZERO;
    public BigDecimal driver = BigDecimal.ZERO;
    public BigDecimal branchFee = BigDecimal.ZERO;
    public BigDecimal total = BigDecimal.ZERO;
    public BigDecimal deposit = BigDecimal.ZERO;
}
