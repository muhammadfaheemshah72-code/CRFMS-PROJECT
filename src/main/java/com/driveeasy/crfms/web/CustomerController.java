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


@Controller
@RequestMapping("/customer")
public class CustomerController {

    private final CurrentUser currentUser;
    private final BookingRepository bookings;
    private final RentalRepository rentals;
    private final PaymentRepository payments;
    private final InvoiceRepository invoices;
    private final FeedbackRepository feedbacks;
    private final ComplaintRepository complaints;
    private final BranchRepository branches;
    private final VehicleService vehicleService;
    private final BookingService bookingService;
    private final RentalService rentalService;
    private final VerificationService verification;
    private final FeedbackService feedbackService;
    private final NotificationService notifications;

    public CustomerController(CurrentUser currentUser, BookingRepository bookings, RentalRepository rentals,
                              PaymentRepository payments, InvoiceRepository invoices, FeedbackRepository feedbacks,
                              ComplaintRepository complaints, BranchRepository branches, VehicleService vehicleService,
                              BookingService bookingService, RentalService rentalService, VerificationService verification,
                              FeedbackService feedbackService, NotificationService notifications) {
        this.currentUser = currentUser;
        this.bookings = bookings;
        this.rentals = rentals;
        this.payments = payments;
        this.invoices = invoices;
        this.feedbacks = feedbacks;
        this.complaints = complaints;
        this.branches = branches;
        this.vehicleService = vehicleService;
        this.bookingService = bookingService;
        this.rentalService = rentalService;
        this.verification = verification;
        this.feedbackService = feedbackService;
        this.notifications = notifications;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        AppUser u = currentUser.require(session);
        List<Booking> mine = bookings.findByCustomerOrderByStartTimeDesc(u);
        model.addAttribute("bookings", mine);
        long active = mine.stream().filter(b -> b.getStatus() == BookingStatus.ACTIVE).count();
        long upcoming = mine.stream().filter(b -> b.getStatus() == BookingStatus.CONFIRMED).count();
        long done = mine.stream().filter(b -> b.getStatus() == BookingStatus.COMPLETED).count();
        model.addAttribute("activeCount", active);
        model.addAttribute("upcomingCount", upcoming);
        model.addAttribute("doneCount", done);
        List<Notification> recent = notifications.forUser(u);
        model.addAttribute("recent", recent.size() > 5 ? recent.subList(0, 5) : recent);
        return "customer/dashboard";
    }

    @GetMapping("/verification")
    public String verificationPage() {
        return "customer/verification";
    }

    @PostMapping("/verification")
    public String submitVerification(@RequestParam String cnic, @RequestParam String licenseNumber,
                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate licenseExpiry,
                                     @RequestParam(required = false) MultipartFile cnicFile,
                                     @RequestParam(required = false) MultipartFile licenseFile,
                                     HttpSession session, RedirectAttributes ra) {
        AppUser u = currentUser.require(session);
        verification.submit(u, cnic, licenseNumber, licenseExpiry, cnicFile, licenseFile);
        ra.addFlashAttribute("success", "Documents submitted. Branch staff will check them.");
        return "redirect:/customer/verification";
    }

    @GetMapping("/book/{vehicleId}")
    public String bookPage(@PathVariable Long vehicleId,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
                           @RequestParam(defaultValue = "false") boolean withDriver,
                           @RequestParam(required = false) Long returnBranchId,
                           Model model) {
        Vehicle v = vehicleService.get(vehicleId);
        model.addAttribute("vehicle", v);
        model.addAttribute("branches", branches.findByActiveTrueOrderByCityAscNameAsc());
        model.addAttribute("start", start);
        model.addAttribute("end", end);
        model.addAttribute("withDriver", withDriver);
        model.addAttribute("returnBranchId", returnBranchId == null ? v.getBranch().getId() : returnBranchId);
        if (start != null && end != null && end.isAfter(start)) {
            model.addAttribute("estimate", bookingService.estimate(v, start, end, withDriver, returnBranchId));
        }
        return "customer/book";
    }

    @PostMapping("/book/{vehicleId}")
    public String book(@PathVariable Long vehicleId,
                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
                       @RequestParam(defaultValue = "false") boolean withDriver,
                       @RequestParam(required = false) Long returnBranchId,
                       @RequestParam String cardNumber,
                       HttpSession session, RedirectAttributes ra) {
        AppUser u = currentUser.require(session);
        Booking b = bookingService.create(u, vehicleId, start, end, withDriver, returnBranchId, cardNumber);
        ra.addFlashAttribute("success", "Booking confirmed. Security deposit paid (simulated).");
        return "redirect:/customer/bookings/" + b.getId();
    }

    @GetMapping("/bookings")
    public String bookingsPage(HttpSession session, Model model) {
        model.addAttribute("bookings", bookings.findByCustomerOrderByStartTimeDesc(currentUser.require(session)));
        return "customer/bookings";
    }

    @GetMapping("/bookings/{id}")
    public String bookingDetail(@PathVariable Long id, HttpSession session, Model model) {
        AppUser u = currentUser.require(session);
        Booking b = bookings.findById(id).orElseThrow(() -> new BusinessException("Booking not found."));
        if (!b.getCustomer().getId().equals(u.getId())) {
            throw new BusinessException("This is not your booking.");
        }
        model.addAttribute("booking", b);
        model.addAttribute("payments", payments.findByBookingOrderByCreatedAtAsc(b));
        Rental r = rentals.findByBooking(b).orElse(null);
        model.addAttribute("rental", r);
        if (r != null) {
            model.addAttribute("photos", rentalService.photosOf(r));
            model.addAttribute("invoice", invoices.findByRental(r).orElse(null));
        }
        model.addAttribute("feedback", feedbacks.findByBooking(b).orElse(null));
        return "customer/booking-detail";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        bookingService.cancel(currentUser.require(session), id);
        ra.addFlashAttribute("success", "Booking cancelled. The refund is shown in the payments list.");
        return "redirect:/customer/bookings/" + id;
    }

    @PostMapping("/rentals/{rentalId}/accept")
    public String accept(@PathVariable Long rentalId, HttpSession session, RedirectAttributes ra) {
        AppUser u = currentUser.require(session);
        rentalService.acceptAgreement(u, rentalId);
        Rental r = rentals.findById(rentalId).orElseThrow(() -> new BusinessException("Rental not found."));
        ra.addFlashAttribute("success", "Agreement accepted. Your rental is active.");
        return "redirect:/customer/bookings/" + r.getBooking().getId();
    }

    @PostMapping("/bookings/{id}/feedback")
    public String feedback(@PathVariable Long id, @RequestParam int rating, @RequestParam(required = false) String comment,
                           HttpSession session, RedirectAttributes ra) {
        feedbackService.rate(currentUser.require(session), id, rating, comment);
        ra.addFlashAttribute("success", "Thank you for your feedback.");
        return "redirect:/customer/bookings/" + id;
    }

    @GetMapping("/complaints")
    public String complaintsPage(HttpSession session, Model model) {
        AppUser u = currentUser.require(session);
        model.addAttribute("complaints", complaints.findByCustomerOrderByCreatedAtDesc(u));
        model.addAttribute("bookings", bookings.findByCustomerOrderByStartTimeDesc(u));
        return "customer/complaints";
    }

    @PostMapping("/complaints")
    public String fileComplaint(@RequestParam(required = false) Long bookingId, @RequestParam String subject,
                                @RequestParam String description, HttpSession session, RedirectAttributes ra) {
        feedbackService.fileComplaint(currentUser.require(session), bookingId, subject, description);
        ra.addFlashAttribute("success", "Complaint filed. Staff will resolve it.");
        return "redirect:/customer/complaints";
    }
}
