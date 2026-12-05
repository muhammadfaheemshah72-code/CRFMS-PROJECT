package com.driveeasy.crfms.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rentals")
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @Enumerated(EnumType.STRING)
    private RentalStatus status = RentalStatus.PICKUP_RECORDED;

    private int pickupOdometer = 0;

    private int pickupFuel = 0;

    @Column(length = 1000)
    private String pickupNotes;

    private boolean agreementAccepted = false;

    @Column(length = 4000)
    private String agreementText;

    private LocalDateTime pickupRecordedAt;

    private LocalDateTime acceptedAt;

    private Integer returnOdometer;

    private Integer returnFuel;

    @Column(length = 1000)
    private String returnNotes;

    @Column(precision = 12, scale = 2)
    private BigDecimal damageCost = BigDecimal.ZERO;

    @Column(length = 1000)
    private String damageNotes;

    private LocalDateTime returnedAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pickup_staff_id")
    private AppUser pickupStaff;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "return_staff_id")
    private AppUser returnStaff;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }

    public RentalStatus getStatus() { return status; }
    public void setStatus(RentalStatus status) { this.status = status; }

    public int getPickupOdometer() { return pickupOdometer; }
    public void setPickupOdometer(int pickupOdometer) { this.pickupOdometer = pickupOdometer; }

    public int getPickupFuel() { return pickupFuel; }
    public void setPickupFuel(int pickupFuel) { this.pickupFuel = pickupFuel; }

    public String getPickupNotes() { return pickupNotes; }
    public void setPickupNotes(String pickupNotes) { this.pickupNotes = pickupNotes; }

    public boolean isAgreementAccepted() { return agreementAccepted; }
    public void setAgreementAccepted(boolean agreementAccepted) { this.agreementAccepted = agreementAccepted; }

    public String getAgreementText() { return agreementText; }
    public void setAgreementText(String agreementText) { this.agreementText = agreementText; }

    public LocalDateTime getPickupRecordedAt() { return pickupRecordedAt; }
    public void setPickupRecordedAt(LocalDateTime pickupRecordedAt) { this.pickupRecordedAt = pickupRecordedAt; }

    public LocalDateTime getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(LocalDateTime acceptedAt) { this.acceptedAt = acceptedAt; }

    public Integer getReturnOdometer() { return returnOdometer; }
    public void setReturnOdometer(Integer returnOdometer) { this.returnOdometer = returnOdometer; }

    public Integer getReturnFuel() { return returnFuel; }
    public void setReturnFuel(Integer returnFuel) { this.returnFuel = returnFuel; }

    public String getReturnNotes() { return returnNotes; }
    public void setReturnNotes(String returnNotes) { this.returnNotes = returnNotes; }

    public BigDecimal getDamageCost() { return damageCost; }
    public void setDamageCost(BigDecimal damageCost) { this.damageCost = damageCost; }

    public String getDamageNotes() { return damageNotes; }
    public void setDamageNotes(String damageNotes) { this.damageNotes = damageNotes; }

    public LocalDateTime getReturnedAt() { return returnedAt; }
    public void setReturnedAt(LocalDateTime returnedAt) { this.returnedAt = returnedAt; }

    public AppUser getPickupStaff() { return pickupStaff; }
    public void setPickupStaff(AppUser pickupStaff) { this.pickupStaff = pickupStaff; }

    public AppUser getReturnStaff() { return returnStaff; }
    public void setReturnStaff(AppUser returnStaff) { this.returnStaff = returnStaff; }

}
