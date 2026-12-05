package com.driveeasy.crfms.service;

/** A label and a number for dashboard tables and bars. */
public class Stat {

    public String label;
    public double value;
    public double percent;

    public Stat(String label, double value) {
        this.label = label;
        this.value = value;
    }
}
