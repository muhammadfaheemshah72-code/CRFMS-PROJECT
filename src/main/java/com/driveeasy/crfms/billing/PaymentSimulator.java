package com.driveeasy.crfms.billing;

import com.driveeasy.crfms.service.BusinessException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/** Simulated payment. No real money is moved. A card number ending in 0000 is declined for the demo. */
@Component
public class PaymentSimulator {

    public String pay(BigDecimal amount, String cardNumber) {
        String digits = cardNumber == null ? "" : cardNumber.replaceAll("[^0-9]", "");
        if (digits.length() != 16) {
            throw new BusinessException("Enter a 16 digit card number for the simulated payment.");
        }
        if (digits.endsWith("0000")) {
            throw new BusinessException("Payment declined (simulated). Use another card number.");
        }
        return "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
