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
@RequestMapping("/staff")
public class StaffController {

    private final CurrentUser currentUser;
    private final UserRepository users;
    private final BookingRepository bookings;
    private final RentalRepository rentals;
    private final ComplaintRepository complaints;
    private final VerificationService verification;
    private final RentalService rentalService;
    private final FeedbackService feedbackService;

    public StaffController(CurrentUser currentUser, UserRepository users, BookingRepository bookings,
                           RentalRepository rentals, ComplaintRepository complaints, VerificationService verification,
                           RentalService rentalService, FeedbackService feedbackService) {
        this.currentUser = currentUser;
        this.users = users;
        this.bookings = bookings;
        this.rentals = rentals;
        this.complaints = complaints;
        this.verification = verification;
        this.rentalService = rentalService;
        this.feedbackService = feedbackService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        LocalDateTime now = LocalDateTime.now();
        List<Booking> pickups = new ArrayList<>();
        for (Booking b : bookings.findByStatusOrderByStartTimeAsc(BookingStatus.CONFIRMED)) {
            if (b.getStartTime().isBefore(now.plusHours(24)) && b.getEndTime().isAfter(now)) {
                pickups.add(b);
            }
        }
        List<Rental> returns = rentals.findByStatusOrderByPickupRecordedAtDesc(RentalStatus.ACTIVE);
        long late = returns.stream().filter(r -> r.getBooking().getEndTime().isBefore(now)).count();
        model.addAttribute("pickups", pickups);
        model.addAttribute("returns", returns);
        model.addAttribute("lateCount", late);
        model.addAttribute("pendingCount", users.findByVerificationStatusOrderByNameAsc(VerificationStatus.PENDING).size());
        model.addAttribute("openComplaints", complaints.countByStatus(ComplaintStatus.OPEN));
        return "staff/dashboard";
    }

    @GetMapping("/verifications")
    public String verifications(Model model) {
        model.addAttribute("pending", users.findByVerificationStatusOrderByNameAsc(VerificationStatus.PENDING));
        return "staff/verifications";
    }

    @PostMapping("/verifications/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes ra) {
        verification.approve(id);
        ra.addFlashAttribute("success", "Customer approved.");
        return "redirect:/staff/verifications";
    }

    @PostMapping("/verifications/{id}/reject")
    public String reject(@PathVariable Long id, @RequestParam String remark, RedirectAttributes ra) {
        verification.reject(id, remark);
        ra.addFlashAttribute("success", "Customer rejected.");
        return "redirect:/staff/verifications";
    }

    @GetMapping("/customers")
    public String customers(Model model) {
        model.addAttribute("customers", users.findByRoleOrderByNameAsc(Role.CUSTOMER));
        return "staff/customers";
    }

    @PostMapping("/customers/{id}/blacklist")
    public String blacklist(@PathVariable Long id, @RequestParam String reason, RedirectAttributes ra) {
        verification.blacklist(id, reason);
        ra.addFlashAttribute("success", "Customer blacklisted.");
        return "redirect:/staff/customers";
    }

    @PostMapping("/customers/{id}/unblacklist")
    public String unblacklist(@PathVariable Long id, RedirectAttributes ra) {
        verification.unblacklist(id);
        ra.addFlashAttribute("success", "Customer removed from the blacklist.");
        return "redirect:/staff/customers";
    }

    @GetMapping("/pickups")
    public String pickups(Model model) {
        model.addAttribute("bookings", bookings.findByStatusOrderByStartTimeAsc(BookingStatus.CONFIRMED));
        return "staff/pickups";
    }

    @GetMapping("/pickup/{bookingId}")
    public String pickupForm(@PathVariable Long bookingId, Model model) {
        Booking b = bookings.findById(bookingId).orElseThrow(() -> new BusinessException("Booking not found."));
        model.addAttribute("booking", b);
        model.addAttribute("rental", rentals.findByBooking(b).orElse(null));
        return "staff/pickup-form";
    }

    @PostMapping("/pickup/{bookingId}")
    public String pickup(@PathVariable Long bookingId, @RequestParam int odometer, @RequestParam int fuel,
                         @RequestParam(required = false) String notes,
                         @RequestParam(required = false) List<MultipartFile> photos,
                         HttpSession session, RedirectAttributes ra) {
        rentalService.recordPickup(currentUser.require(session), bookingId, odometer, fuel, notes, photos);
        ra.addFlashAttribute("success", "Pickup recorded. The customer must now accept the digital agreement in his account.");
        return "redirect:/staff/pickup/" + bookingId;
    }

    @GetMapping("/returns")
    public String returns(Model model) {
        model.addAttribute("rentals", rentals.findByStatusOrderByPickupRecordedAtDesc(RentalStatus.ACTIVE));
        model.addAttribute("waiting", rentals.findByStatusOrderByPickupRecordedAtDesc(RentalStatus.PICKUP_RECORDED));
        model.addAttribute("now", LocalDateTime.now());
        return "staff/returns";
    }

    @GetMapping("/return/{rentalId}")
    public String returnForm(@PathVariable Long rentalId, Model model) {
        Rental r = rentals.findById(rentalId).orElseThrow(() -> new BusinessException("Rental not found."));
        model.addAttribute("rental", r);
        model.addAttribute("booking", r.getBooking());
        model.addAttribute("photos", rentalService.photosOf(r));
        return "staff/return-form";
    }

    @PostMapping("/return/{rentalId}")
    public String doReturn(@PathVariable Long rentalId, @RequestParam int odometer, @RequestParam int fuel,
                           @RequestParam(required = false) BigDecimal damageCost,
                           @RequestParam(required = false) String damageNotes,
                           @RequestParam(required = false) String notes,
                           @RequestParam(required = false) List<MultipartFile> photos,
                           HttpSession session, RedirectAttributes ra) {
        Invoice invoice = rentalService.recordReturn(currentUser.require(session), rentalId, odometer, fuel, damageCost, damageNotes, notes, photos);
        ra.addFlashAttribute("success", "Return recorded and invoice generated.");
        return "redirect:/invoice/" + invoice.getId();
    }

    @GetMapping("/complaints")
    public String complaintsPage(Model model) {
        model.addAttribute("complaints", complaints.findAllByOrderByCreatedAtDesc());
        return "staff/complaints";
    }

    @PostMapping("/complaints/{id}/resolve")
    public String resolve(@PathVariable Long id, @RequestParam String resolution, HttpSession session, RedirectAttributes ra) {
        feedbackService.resolve(currentUser.require(session), id, resolution);
        ra.addFlashAttribute("success", "Complaint resolved.");
        return "redirect:/staff/complaints";
    }
}
