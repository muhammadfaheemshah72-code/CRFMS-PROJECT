package com.driveeasy.crfms.web;

import com.driveeasy.crfms.config.CurrentUser;
import com.driveeasy.crfms.domain.*;
import com.driveeasy.crfms.repository.*;
import com.driveeasy.crfms.service.*;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;


/** Fleet manager pages: dashboard, vehicles, drivers, maintenance, feedback and reports. */
@Controller
@RequestMapping("/manager")
public class ManagerController {

    /** One booking that needs a driver, with the drivers that are free for it. */
    public static class DriverRow {
        public Booking booking;
        public List<AppUser> drivers;

        public DriverRow(Booking booking, List<AppUser> drivers) {
            this.booking = booking;
            this.drivers = drivers;
        }
    }

    private final DashboardService dashboard;
    private final VehicleService vehicleService;
    private final BookingService bookingService;
    private final MaintenanceService maintenance;
    private final ReportService reports;
    private final BookingRepository bookings;
    private final CategoryRepository categories;
    private final BranchRepository branches;
    private final VehicleRepository vehicles;
    private final FeedbackRepository feedbacks;

    public ManagerController(DashboardService dashboard, VehicleService vehicleService, BookingService bookingService,
                             MaintenanceService maintenance, ReportService reports, BookingRepository bookings,
                             CategoryRepository categories, BranchRepository branches, VehicleRepository vehicles,
                             FeedbackRepository feedbacks) {
        this.dashboard = dashboard;
        this.vehicleService = vehicleService;
        this.bookingService = bookingService;
        this.maintenance = maintenance;
        this.reports = reports;
        this.bookings = bookings;
        this.categories = categories;
        this.branches = branches;
        this.vehicles = vehicles;
        this.feedbacks = feedbacks;
    }

    @GetMapping("/dashboard")
    public String dashboardPage(Model model) {
        model.addAttribute("data", dashboard.analytics());
        model.addAttribute("title", "Fleet Manager Dashboard");
        return "manager/dashboard";
    }

    // ---------- vehicles ----------
    @GetMapping("/vehicles")
    public String vehiclesPage(Model model) {
        model.addAttribute("vehicles", vehicleService.all());
        return "manager/vehicles";
    }

    @GetMapping("/vehicles/new")
    public String newVehicle(Model model) {
        model.addAttribute("vehicle", new Vehicle());
        addVehicleFormData(model);
        return "manager/vehicle-form";
    }

    @GetMapping("/vehicles/{id}/edit")
    public String editVehicle(@PathVariable Long id, Model model) {
        model.addAttribute("vehicle", vehicleService.get(id));
        addVehicleFormData(model);
        return "manager/vehicle-form";
    }

    private void addVehicleFormData(Model model) {
        model.addAttribute("categories", categories.findByActiveTrueOrderByNameAsc());
        model.addAttribute("branches", branches.findByActiveTrueOrderByCityAscNameAsc());
        model.addAttribute("transmissions", Transmission.values());
    }

    @PostMapping("/vehicles/save")
    public String saveVehicle(@RequestParam(required = false) Long id, @RequestParam String plateNumber,
                              @RequestParam String make, @RequestParam String model,
                              @RequestParam int modelYear, @RequestParam Long categoryId, @RequestParam Long branchId,
                              @RequestParam BigDecimal dailyRate, @RequestParam Transmission transmission,
                              @RequestParam int fuelLevel, @RequestParam int odometer,
                              @RequestParam(defaultValue = "10000") int serviceIntervalKm,
                              @RequestParam(defaultValue = "180") int serviceIntervalDays,
                              @RequestParam(required = false) List<MultipartFile> photos, RedirectAttributes ra) {
        vehicleService.save(id, plateNumber, make, model, modelYear, categoryId, branchId, dailyRate, transmission,
                fuelLevel, odometer, serviceIntervalKm, serviceIntervalDays, photos);
        ra.addFlashAttribute("success", "Vehicle saved.");
        return "redirect:/manager/vehicles";
    }

    @PostMapping("/vehicles/{id}/remove")
    public String removeVehicle(@PathVariable Long id, RedirectAttributes ra) {
        vehicleService.remove(id);
        ra.addFlashAttribute("success", "Vehicle removed from the fleet.");
        return "redirect:/manager/vehicles";
    }

    // ---------- drivers ----------
    @GetMapping("/drivers")
    public String drivers(Model model) {
        List<DriverRow> needed = new ArrayList<>();
        for (Booking b : bookings.findByWithDriverTrueAndDriverIsNullAndStatusOrderByStartTimeAsc(BookingStatus.CONFIRMED)) {
            needed.add(new DriverRow(b, bookingService.availableDrivers(b)));
        }
        List<Booking> assigned = new ArrayList<>();
        for (Booking b : bookings.findByStatusOrderByStartTimeAsc(BookingStatus.CONFIRMED)) {
            if (b.getDriver() != null) {
                assigned.add(b);
            }
        }
        for (Booking b : bookings.findByStatusOrderByStartTimeAsc(BookingStatus.ACTIVE)) {
            if (b.getDriver() != null) {
                assigned.add(b);
            }
        }
        model.addAttribute("needed", needed);
        model.addAttribute("assigned", assigned);
        return "manager/drivers";
    }

    @PostMapping("/drivers/assign")
    public String assign(@RequestParam Long bookingId, @RequestParam Long driverId, RedirectAttributes ra) {
        bookingService.assignDriver(bookingId, driverId);
        ra.addFlashAttribute("success", "Driver assigned.");
        return "redirect:/manager/drivers";
    }

    // ---------- maintenance ----------
    @GetMapping("/maintenance")
    public String maintenancePage(Model model) {
        model.addAttribute("due", maintenance.dueVehicles());
        model.addAttribute("open", maintenance.open());
        model.addAttribute("history", maintenance.all());
        model.addAttribute("vehicles", vehicleService.all());
        return "manager/maintenance";
    }

    @PostMapping("/maintenance/schedule")
    public String schedule(@RequestParam Long vehicleId, @RequestParam String type,
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                           @RequestParam(required = false) Integer dueKm, @RequestParam(required = false) String notes,
                           RedirectAttributes ra) {
        maintenance.schedule(vehicleId, type, date, dueKm, notes);
        ra.addFlashAttribute("success", "Service scheduled. The vehicle cannot be booked on that date.");
        return "redirect:/manager/maintenance";
    }

    @PostMapping("/maintenance/{id}/start")
    public String start(@PathVariable Long id, RedirectAttributes ra) {
        maintenance.start(id);
        ra.addFlashAttribute("success", "Service started. The vehicle is now Under Maintenance.");
        return "redirect:/manager/maintenance";
    }

    @PostMapping("/maintenance/{id}/complete")
    public String complete(@PathVariable Long id, @RequestParam(required = false) Integer odometer,
                           @RequestParam(required = false) BigDecimal cost, @RequestParam(required = false) String notes,
                           RedirectAttributes ra) {
        maintenance.complete(id, odometer, cost, notes);
        ra.addFlashAttribute("success", "Service completed. The vehicle is available again.");
        return "redirect:/manager/maintenance";
    }

    // ---------- feedback ----------
    @GetMapping("/feedback")
    public String feedbackPage(Model model) {
        model.addAttribute("items", feedbacks.findAllByOrderByCreatedAtDesc());
        model.addAttribute("average", feedbacks.averageRating());
        return "manager/feedback";
    }

    // ---------- reports ----------
    @GetMapping("/reports")
    public String reportsPage() {
        return "manager/reports";
    }

    @GetMapping("/reports/{name}.csv")
    public void export(@PathVariable String name, HttpServletResponse response) throws IOException {
        String content;
        switch (name) {
            case "revenue":
                content = reports.revenuePerBranch();
                break;
            case "invoices":
                content = reports.invoicesReport();
                break;
            case "fleet":
                content = reports.fleetReport();
                break;
            case "maintenance":
                content = reports.maintenanceReport();
                break;
            default:
                throw new BusinessException("Unknown report.");
        }
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + name + "-report.csv\"");
        response.getWriter().write(content);
    }
}
