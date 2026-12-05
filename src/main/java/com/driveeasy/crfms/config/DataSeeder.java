package com.driveeasy.crfms.config;

import com.driveeasy.crfms.domain.*;
import com.driveeasy.crfms.repository.*;
import com.driveeasy.crfms.service.BillingService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Puts sample data in the database the first time the system starts (for the demo). All passwords: password123 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final BranchRepository branches;
    private final CategoryRepository categories;
    private final VehicleRepository vehicles;
    private final BookingRepository bookings;
    private final RentalRepository rentals;
    private final PaymentRepository payments;
    private final FeedbackRepository feedbacks;
    private final BillingService billing;
    private final InvoiceRepository invoices;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, BranchRepository branches, CategoryRepository categories,
                      VehicleRepository vehicles, BookingRepository bookings, RentalRepository rentals,
                      PaymentRepository payments, FeedbackRepository feedbacks, BillingService billing,
                      InvoiceRepository invoices, PasswordEncoder encoder) {
        this.users = users;
        this.branches = branches;
        this.categories = categories;
        this.vehicles = vehicles;
        this.bookings = bookings;
        this.rentals = rentals;
        this.payments = payments;
        this.feedbacks = feedbacks;
        this.billing = billing;
        this.invoices = invoices;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) {
            return;
        }
        Branch pesh1 = branch("Hayatabad Branch", "Peshawar", "Phase 3, Hayatabad", "091-1111111");
        Branch pesh2 = branch("University Road Branch", "Peshawar", "University Road", "091-2222222");
        Branch isb = branch("F-10 Branch", "Islamabad", "F-10 Markaz", "051-3333333");
        Branch lhr = branch("Gulberg Branch", "Lahore", "Main Boulevard Gulberg", "042-4444444");

        VehicleCategory eco = category("Economy", 4500, 2500, 400, 150, 20, 60, 15000, true);
        VehicleCategory sedan = category("Sedan", 7000, 3000, 600, 150, 25, 80, 25000, true);
        VehicleCategory suv = category("SUV", 12000, 3500, 1000, 150, 35, 120, 40000, true);
        VehicleCategory van = category("Van", 10000, 3500, 800, 200, 30, 110, 35000, true);
        VehicleCategory lux = category("Luxury", 25000, 4000, 2000, 150, 60, 200, 100000, false);

        AppUser admin = user("Admin User", "admin@driveeasy.pk", Role.ADMIN, null);
        AppUser manager = user("Fleet Manager Ali", "manager@driveeasy.pk", Role.MANAGER, null);
        user("Staff Sara", "staff1@driveeasy.pk", Role.STAFF, pesh1);
        AppUser staff2 = user("Staff Bilal", "staff2@driveeasy.pk", Role.STAFF, isb);
        user("Driver Khan", "driver1@driveeasy.pk", Role.DRIVER, pesh1);
        user("Driver Gul", "driver2@driveeasy.pk", Role.DRIVER, pesh1);

        AppUser c1 = customer("Ahmed Raza", "customer1@mail.com", LocalDate.of(1995, 4, 12), VerificationStatus.APPROVED, LocalDate.now().plusYears(3));
        AppUser c2 = customer("Zain Ali (age 19)", "customer2@mail.com", LocalDate.now().minusYears(19), VerificationStatus.APPROVED, LocalDate.now().plusYears(2));
        AppUser c3 = customer("Hina Shah (expired license)", "customer3@mail.com", LocalDate.of(1990, 8, 3), VerificationStatus.APPROVED, LocalDate.now().minusMonths(2));
        AppUser c4 = customer("Usman Tariq (pending)", "customer4@mail.com", LocalDate.of(1998, 1, 20), VerificationStatus.PENDING, LocalDate.now().plusYears(1));
        AppUser c5 = customer("Bad Customer (blacklisted)", "customer5@mail.com", LocalDate.of(1992, 6, 9), VerificationStatus.APPROVED, LocalDate.now().plusYears(1));
        c5.setBlacklisted(true);
        c5.setBlacklistReason("Returned a vehicle with unpaid damage");
        users.save(c5);

        List<Vehicle> fleet = new ArrayList<>();
        fleet.add(vehicle("PEW-101", "Suzuki", "Alto", 2022, eco, pesh1, Transmission.MANUAL, 12000, 90));
        fleet.add(vehicle("PEW-102", "Suzuki", "Cultus", 2021, eco, pesh1, Transmission.MANUAL, 25000, 80));
        fleet.add(vehicle("PEW-103", "Toyota", "Vitz", 2020, eco, pesh2, Transmission.AUTOMATIC, 40000, 70));
        fleet.add(vehicle("PEW-201", "Honda", "City", 2022, sedan, pesh1, Transmission.AUTOMATIC, 18000, 100));
        fleet.add(vehicle("PEW-202", "Toyota", "Corolla", 2021, sedan, pesh2, Transmission.AUTOMATIC, 35000, 85));
        fleet.add(vehicle("PEW-301", "Toyota", "Fortuner", 2022, suv, pesh1, Transmission.AUTOMATIC, 22000, 95));
        fleet.add(vehicle("PEW-302", "Kia", "Sportage", 2023, suv, pesh2, Transmission.AUTOMATIC, 9000, 100));
        fleet.add(vehicle("PEW-401", "Toyota", "HiAce", 2020, van, pesh1, Transmission.MANUAL, 60000, 60));
        fleet.add(vehicle("PEW-501", "Mercedes", "E-Class", 2023, lux, pesh1, Transmission.AUTOMATIC, 8000, 100));
        fleet.add(vehicle("ISB-101", "Suzuki", "Wagon R", 2022, eco, isb, Transmission.MANUAL, 15000, 75));
        fleet.add(vehicle("ISB-201", "Honda", "Civic", 2021, sedan, isb, Transmission.AUTOMATIC, 30000, 90));
        fleet.add(vehicle("ISB-301", "Toyota", "Prado", 2021, suv, isb, Transmission.AUTOMATIC, 45000, 80));
        fleet.add(vehicle("ISB-501", "BMW", "5 Series", 2022, lux, isb, Transmission.AUTOMATIC, 12000, 100));
        fleet.add(vehicle("LHR-101", "Suzuki", "Mehran", 2019, eco, lhr, Transmission.MANUAL, 80000, 65));
        fleet.add(vehicle("LHR-201", "Hyundai", "Elantra", 2022, sedan, lhr, Transmission.AUTOMATIC, 20000, 100));
        fleet.add(vehicle("LHR-301", "Haval", "H6", 2023, suv, lhr, Transmission.AUTOMATIC, 7000, 100));
        fleet.add(vehicle("LHR-401", "Toyota", "Coaster", 2020, van, lhr, Transmission.MANUAL, 70000, 55));

        // Two vehicles show the maintenance alerts: one due by distance, one due by date.
        Vehicle dueKm = fleet.get(13);
        dueKm.setLastServiceKm(68000);
        vehicles.save(dueKm);
        Vehicle dueDate = fleet.get(7);
        dueDate.setLastServiceDate(LocalDate.now().minusDays(200));
        vehicles.save(dueDate);

        // History of completed rentals (revenue, most rented vehicles, feedback)
        completed(c1, fleet.get(3), 25, 3, false, 450, 20, 0, 0, 5);
        completed(c1, fleet.get(5), 20, 2, true, 100, 0, 0, 3, 4);
        completed(c2, fleet.get(4), 18, 2, true, 600, 10, 15000, 0, 3);
        completed(c3, fleet.get(8), 15, 2, true, 200, 0, 0, 0, 5);
        completed(c1, fleet.get(9), 12, 4, false, 700, 30, 0, 5, 4);
        completed(c3, fleet.get(10), 10, 2, true, 250, 0, 0, 0, 5);
        completed(c1, fleet.get(3), 8, 1, false, 100, 0, 0, 0, 5);
        completed(c2, fleet.get(14), 6, 5, true, 800, 15, 0, 2, 4);
        completed(c1, fleet.get(11), 4, 3, false, 300, 0, 8000, 0, 4);

        // One late active rental (shows on the dashboard) - the customer has already accepted the agreement
        Vehicle lateCar = fleet.get(6);
        LocalDateTime lateStart = LocalDateTime.now().minusDays(2).minusHours(5);
        Booking lateB = booking(c1, lateCar, lateStart, LocalDateTime.now().minusHours(5), false, BookingStatus.ACTIVE);
        Rental lateR = new Rental();
        lateR.setBooking(lateB);
        lateR.setStatus(RentalStatus.ACTIVE);
        lateR.setPickupOdometer(lateCar.getOdometer());
        lateR.setPickupFuel(100);
        lateR.setPickupNotes("No scratches");
        lateR.setAgreementAccepted(true);
        lateR.setAgreementText("DRIVEEASY RENTALS - RENTAL AGREEMENT (sample)");
        lateR.setPickupRecordedAt(lateStart);
        lateR.setAcceptedAt(lateStart);
        rentals.save(lateR);
        lateCar.setStatus(VehicleStatus.RENTED);
        vehicles.save(lateCar);

        // A confirmed booking with driver that still needs a driver
        booking(c1, fleet.get(12), LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(4), true, BookingStatus.CONFIRMED);
        // A confirmed self-drive booking for tomorrow (use it for the pickup demo)
        booking(c1, fleet.get(1), LocalDateTime.now().plusHours(3), LocalDateTime.now().plusDays(2), false, BookingStatus.CONFIRMED);
    }

    private Branch branch(String name, String city, String address, String phone) {
        Branch b = new Branch();
        b.setName(name);
        b.setCity(city);
        b.setAddress(address);
        b.setPhone(phone);
        return branches.save(b);
    }

    private VehicleCategory category(String name, int rate, int driver, int late, int freeKm, int extraKm, int fuel, int deposit, boolean selfDrive) {
        VehicleCategory c = new VehicleCategory();
        c.setName(name);
        c.setDailyRate(BigDecimal.valueOf(rate));
        c.setDriverDailyCharge(BigDecimal.valueOf(driver));
        c.setLateFinePerHour(BigDecimal.valueOf(late));
        c.setFreeKmPerDay(freeKm);
        c.setExtraKmRate(BigDecimal.valueOf(extraKm));
        c.setFuelShortfallRatePerPercent(BigDecimal.valueOf(fuel));
        c.setSecurityDeposit(BigDecimal.valueOf(deposit));
        c.setSelfDriveAllowed(selfDrive);
        return categories.save(c);
    }

    private AppUser user(String name, String email, Role role, Branch branch) {
        AppUser u = new AppUser();
        u.setName(name);
        u.setEmail(email);
        u.setPhone("0300-1234567");
        u.setPasswordHash(encoder.encode("password123"));
        u.setRole(role);
        u.setBranch(branch);
        return users.save(u);
    }

    private AppUser customer(String name, String email, LocalDate dob, VerificationStatus status, LocalDate licenseExpiry) {
        AppUser u = user(name, email, Role.CUSTOMER, null);
        u.setDateOfBirth(dob);
        u.setCnic("1730112345671");
        u.setLicenseNumber("LIC-" + Math.abs(email.hashCode() % 100000));
        u.setLicenseExpiry(licenseExpiry);
        u.setVerificationStatus(status);
        return users.save(u);
    }

    private Vehicle vehicle(String plate, String make, String model, int year, VehicleCategory cat, Branch branch,
                            Transmission t, int odo, int fuel) {
        Vehicle v = new Vehicle();
        v.setPlateNumber(plate);
        v.setMake(make);
        v.setModel(model);
        v.setModelYear(year);
        v.setCategory(cat);
        v.setBranch(branch);
        v.setDailyRate(cat.getDailyRate());
        v.setTransmission(t);
        v.setOdometer(odo);
        v.setFuelLevel(fuel);
        v.setLastServiceKm(odo - 2000);
        v.setLastServiceDate(LocalDate.now().minusDays(60));
        return vehicles.save(v);
    }

    private Booking booking(AppUser customer, Vehicle v, LocalDateTime start, LocalDateTime end, boolean withDriver, BookingStatus status) {
        Booking b = new Booking();
        b.setCustomer(customer);
        b.setVehicle(v);
        b.setPickupBranch(v.getBranch());
        b.setReturnBranch(v.getBranch());
        b.setStartTime(start);
        b.setEndTime(end);
        b.setWithDriver(withDriver);
        b.setStatus(status);
        b.setDepositAmount(v.getCategory().getSecurityDeposit());
        long days = Math.max(1, (java.time.Duration.between(start, end).toMinutes() + 1439) / 1440);
        b.setEstimatedAmount(v.getDailyRate().multiply(BigDecimal.valueOf(days)));
        b.setBranchChangeFee(BigDecimal.ZERO);
        b.setCreatedAt(start.minusDays(1));
        b = bookings.save(b);
        Payment p = new Payment();
        p.setBooking(b);
        p.setType(PaymentType.DEPOSIT);
        p.setAmount(b.getDepositAmount());
        p.setReferenceNo("PAY-SEED" + b.getId());
        p.setNote("Security deposit (simulated payment)");
        p.setCreatedAt(b.getCreatedAt());
        payments.save(p);
        return b;
    }

    private void completed(AppUser customer, Vehicle v, int daysAgo, int days, boolean withDriver, int extraKm,
                           int fuelShort, int damage, int lateHours, int rating) {
        LocalDateTime start = LocalDateTime.now().minusDays(daysAgo);
        LocalDateTime end = start.plusDays(days);
        Booking b = booking(customer, v, start, end, withDriver, BookingStatus.COMPLETED);
        Rental r = new Rental();
        r.setBooking(b);
        r.setStatus(RentalStatus.RETURNED);
        r.setPickupOdometer(1000);
        r.setPickupFuel(100);
        r.setPickupNotes("Vehicle in good condition");
        r.setAgreementAccepted(true);
        r.setAgreementText("DRIVEEASY RENTALS - RENTAL AGREEMENT (sample)");
        r.setPickupRecordedAt(start);
        r.setAcceptedAt(start);
        r.setReturnOdometer(1000 + days * v.getCategory().getFreeKmPerDay() + extraKm);
        r.setReturnFuel(100 - fuelShort);
        r.setDamageCost(BigDecimal.valueOf(damage));
        r.setDamageNotes(damage > 0 ? "Scratch on the rear bumper" : null);
        r.setReturnedAt(end.plusHours(lateHours));
        r = rentals.save(r);
        billing.generateInvoice(r);
        Feedback f = new Feedback();
        f.setBooking(b);
        f.setCustomer(customer);
        f.setRating(rating);
        f.setCommentText(rating >= 4 ? "Good service and clean vehicle." : "Vehicle was ok but pickup was slow.");
        f.setCreatedAt(end.plusDays(1));
        feedbacks.save(f);
    }
}
