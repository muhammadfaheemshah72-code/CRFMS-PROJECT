package com.driveeasy.crfms.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String plateNumber;

    private String make;

    private String model;

    private int modelYear;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private VehicleCategory category;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @Column(precision = 12, scale = 2)
    private BigDecimal dailyRate = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    private Transmission transmission = Transmission.MANUAL;

    @Enumerated(EnumType.STRING)
    private VehicleStatus status = VehicleStatus.AVAILABLE;

    private int fuelLevel = 100;

    private int odometer = 0;

    @Column(length = 1000)
    private String photos;

    private boolean active = true;

    private int serviceIntervalKm = 10000;

    private int serviceIntervalDays = 180;

    private int lastServiceKm = 0;

    private LocalDate lastServiceDate;

    private boolean serviceAlertSent = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }

    public String getMake() { return make; }
    public void setMake(String make) { this.make = make; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public int getModelYear() { return modelYear; }
    public void setModelYear(int modelYear) { this.modelYear = modelYear; }

    public VehicleCategory getCategory() { return category; }
    public void setCategory(VehicleCategory category) { this.category = category; }

    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }

    public BigDecimal getDailyRate() { return dailyRate; }
    public void setDailyRate(BigDecimal dailyRate) { this.dailyRate = dailyRate; }

    public Transmission getTransmission() { return transmission; }
    public void setTransmission(Transmission transmission) { this.transmission = transmission; }

    public VehicleStatus getStatus() { return status; }
    public void setStatus(VehicleStatus status) { this.status = status; }

    public int getFuelLevel() { return fuelLevel; }
    public void setFuelLevel(int fuelLevel) { this.fuelLevel = fuelLevel; }

    public int getOdometer() { return odometer; }
    public void setOdometer(int odometer) { this.odometer = odometer; }

    public String getPhotos() { return photos; }
    public void setPhotos(String photos) { this.photos = photos; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public int getServiceIntervalKm() { return serviceIntervalKm; }
    public void setServiceIntervalKm(int serviceIntervalKm) { this.serviceIntervalKm = serviceIntervalKm; }

    public int getServiceIntervalDays() { return serviceIntervalDays; }
    public void setServiceIntervalDays(int serviceIntervalDays) { this.serviceIntervalDays = serviceIntervalDays; }

    public int getLastServiceKm() { return lastServiceKm; }
    public void setLastServiceKm(int lastServiceKm) { this.lastServiceKm = lastServiceKm; }

    public LocalDate getLastServiceDate() { return lastServiceDate; }
    public void setLastServiceDate(LocalDate lastServiceDate) { this.lastServiceDate = lastServiceDate; }

    public boolean isServiceAlertSent() { return serviceAlertSent; }
    public void setServiceAlertSent(boolean serviceAlertSent) { this.serviceAlertSent = serviceAlertSent; }

    public List<String> getPhotoList() {
        List<String> list = new ArrayList<>();
        if (photos != null && !photos.isBlank()) {
            for (String p : photos.split(",")) {
                if (!p.isBlank()) list.add(p.trim());
            }
        }
        return list;
    }

    public String getFirstPhoto() {
        List<String> list = getPhotoList();
        return list.isEmpty() ? null : list.get(0);
    }

    public String getTitle() { return make + " " + model + " (" + plateNumber + ")"; }
}
