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
@RequestMapping("/driver")
public class DriverController {

    private final CurrentUser currentUser;
    private final BookingRepository bookings;
    private final BookingService bookingService;

    public DriverController(CurrentUser currentUser, BookingRepository bookings, BookingService bookingService) {
        this.currentUser = currentUser;
        this.bookings = bookings;
        this.bookingService = bookingService;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        AppUser d = currentUser.require(session);
        List<Booking> trips = new ArrayList<>();
        for (Booking b : bookings.findByDriverOrderByStartTimeDesc(d)) {
            if (b.getStatus() != BookingStatus.CANCELLED) {
                trips.add(b);
            }
        }
        model.addAttribute("trips", trips);
        return "driver/dashboard";
    }

    @PostMapping("/trips/{bookingId}/status")
    public String update(@PathVariable Long bookingId, @RequestParam TripStatus status, HttpSession session, RedirectAttributes ra) {
        bookingService.updateTripStatus(currentUser.require(session), bookingId, status);
        ra.addFlashAttribute("success", "Trip status updated to " + status + ".");
        return "redirect:/driver/dashboard";
    }
}
