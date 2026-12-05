# DriveEasy CRFMS - Car Rental & Fleet Management System

Working prototype for **DriveEasy Rentals** (Software Design and Analysis, Assignment 5).

- **Backend:** Java 17, Spring Boot 3 (Spring MVC, Spring Data JPA)
- **Frontend:** Thymeleaf + Bootstrap 5
- **Database:** MySQL (default) - sample data is created automatically on first start
- **Dashboards:** one for every role (Customer, Branch Staff, Driver, Fleet Manager, Admin)

## How to run

1. Install **JDK 17+**, **Maven** and **MySQL**.
2. Open `src/main/resources/application.properties` and write your MySQL password
   (`spring.datasource.password`). The database `crfms` is created automatically.
3. In the project folder run:

```
mvn spring-boot:run
```

4. Open http://localhost:8080

### Quick test without MySQL (H2 in memory)

```
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

## Demo accounts (password for all: `password123`)

| Role | Email |
|---|---|
| Admin | admin@driveeasy.pk |
| Fleet Manager | manager@driveeasy.pk |
| Branch Staff | staff1@driveeasy.pk (Peshawar), staff2@driveeasy.pk (Islamabad) |
| Driver | driver1@driveeasy.pk, driver2@driveeasy.pk |
| Customer (verified, can rent) | customer1@mail.com |
| Customer under 21 (self-drive blocked) | customer2@mail.com |
| Customer with expired license (self-drive blocked) | customer3@mail.com |
| Customer waiting for verification | customer4@mail.com |
| Blacklisted customer | customer5@mail.com |

Sample data: 4 branches in 3 cities, 5 categories, 17 vehicles, 9 completed rentals with invoices and
feedback (for the dashboard), one late active rental, one booking that needs a driver, one booking for pickup,
two vehicles with maintenance due.

## Required functionalities and where they are

| # | Functionality | Main code |
|---|---|---|
| 1 | Sign up, login, logout, 5 roles | `HomeController`, `AuthService`, `AuthInterceptor` |
| 2 | Admin: branches, users, categories, rates | `AdminController`, `AdminService` |
| 3 | Customer verification, under 21 / expired license rule, blacklist | `VerificationService`, `EligibilityService` |
| 4 | Fleet management and automatic vehicle status | `ManagerController`, `VehicleService.refreshStatus`, `ScheduledTasks` |
| 5 | Search, booking, deposit, cancel, no double booking | `SearchService`, `BookingService`, `AvailabilityService` |
| 6 | Driver assignment and trips | `BookingService.assignDriver`, `DriverController` |
| 7 | Pickup photos, fuel, odometer, digital agreement | `RentalService`, `AgreementService` |
| 8 | Return, billing, deposit refund, invoice | `RentalService.recordReturn`, `BillingService`, `billing/*Charge` |
| 9 | Maintenance schedule, alerts, history | `MaintenanceService` |
| 10 | In-app notifications | `NotificationService`, `notify/*` |
| 11 | Feedback and complaints | `FeedbackService` |
| 12 | Dashboards and CSV reports | `DashboardService`, `ReportService` |

## Design rules used

- **Abstraction / modularity:** packages `domain`, `repository`, `service`, `billing`, `notify`, `web`, `config`.
- **Inheritance + polymorphism + OCP:** abstract `ChargeCalculator` with subclasses `RentCharge`, `DriverCharge`,
  `BranchChangeCharge`, `LateReturnCharge`, `FuelShortfallCharge`, `ExtraMileageCharge`, `DamageCharge`.
  `BillingService` only calls `calculate()`. To add a Toll Tax charge, write one new `@Component` subclass.
- **SRP / cohesion:** one job per service (for example `EligibilityService` only decides rules,
  `AgreementService` only writes the agreement text, `FileStorageService` only saves files).
- **DIP:** services depend on the `Notifier` interface (`InAppNotifier`, `ConsoleNotifier`), not on one channel.
- **Low coupling:** controllers call services, services call repositories. Business rules are not in controllers.
- **No double booking:** `BookingService.create` locks the vehicle row (`findByIdForUpdate`) and checks overlap.

## Simulated parts

- Payment is simulated (`PaymentSimulator`). Any 16 digit card number works. A number ending in `0000` is declined.
- SMS / email are written to the log by `ConsoleNotifier`. In-app alerts are saved in the database.
