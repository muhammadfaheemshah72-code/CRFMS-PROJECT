package com.driveeasy.crfms.service;

import com.driveeasy.crfms.domain.Vehicle;

/** A vehicle whose service is due and the reason. */
public class DueInfo {

    public Vehicle vehicle;
    public String reason;

    public DueInfo(Vehicle vehicle, String reason) {
        this.vehicle = vehicle;
        this.reason = reason;
    }
}
