package com.driveeasy.crfms.service;

import com.driveeasy.crfms.domain.Vehicle;

import java.math.BigDecimal;

/** One vehicle in the search page with its live availability. */
public class SearchResult {

    public Vehicle vehicle;
    public boolean available;
    public String note;
    public BigDecimal estimate;
}
