package com.driveeasy.crfms.config;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Small formatting helper used in the templates as @fmt. */
@Component("fmt")
public class Fmt {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter INPUT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public String dt(LocalDateTime value) {
        return value == null ? "-" : DT.format(value);
    }

    public String d(LocalDate value) {
        return value == null ? "-" : D.format(value);
    }

    public String input(LocalDateTime value) {
        return value == null ? "" : INPUT.format(value);
    }

    public String amount(double value) {
        return "Rs " + String.format("%,.0f", value);
    }

    public String money(BigDecimal value) {
        if (value == null) {
            return "Rs 0";
        }
        return "Rs " + String.format("%,.0f", value);
    }
}
