package com.driveeasy.crfms.web;

import com.driveeasy.crfms.config.CurrentUser;
import com.driveeasy.crfms.domain.*;
import com.driveeasy.crfms.repository.*;
import com.driveeasy.crfms.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import jakarta.servlet.http.HttpServletRequest;

/** Public pages: home, search, sign up, login, notifications and invoices. */
@Controller
public class HomeController {

    private final CurrentUser currentUser;
    private final AuthService auth;
    private final SearchService search;
    private final BranchRepository branches;
    private final CategoryRepository categories;
    private final NotificationService notifications;
    private final InvoiceRepository invoices;
    private final RentalService rentalService;
    private final PaymentRepository payments;

    public HomeController(CurrentUser currentUser, AuthService auth, SearchService search, BranchRepository branches,
                          CategoryRepository categories, NotificationService notifications, InvoiceRepository invoices,
                          RentalService rentalService, PaymentRepository payments) {
        this.currentUser = currentUser;
        this.auth = auth;
        this.search = search;
        this.branches = branches;
        this.categories = categories;
        this.notifications = notifications;
        this.invoices = invoices;
        this.rentalService = rentalService;
        this.payments = payments;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("branches", branches.findByActiveTrueOrderByCityAscNameAsc());
        model.addAttribute("categories", categories.findByActiveTrueOrderByNameAsc());
        return "index";
    }

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String city,
                         @RequestParam(required = false) Long branchId,
                         @RequestParam(required = false) Long categoryId,
                         @RequestParam(required = false) BigDecimal minPrice,
                         @RequestParam(required = false) BigDecimal maxPrice,
                         @RequestParam(required = false) Transmission transmission,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
                         Model model) {
        boolean hasDates = start != null && end != null;
        if (hasDates && !end.isAfter(start)) {
            throw new BusinessException("Return time must be after the pickup time.");
        }
        model.addAttribute("results", search.search(city, branchId, categoryId, minPrice, maxPrice, transmission, start, end));
        model.addAttribute("branches", branches.findByActiveTrueOrderByCityAscNameAsc());
        model.addAttribute("categories", categories.findByActiveTrueOrderByNameAsc());
        model.addAttribute("city", city);
        model.addAttribute("branchId", branchId);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("transmission", transmission);
        model.addAttribute("start", start);
        model.addAttribute("end", end);
        model.addAttribute("transmissions", Transmission.values());
        return "search";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password, HttpServletRequest request) {
        AppUser user = auth.login(email, password);
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        HttpSession fresh = request.getSession(true);
        currentUser.login(fresh, user);
        return "redirect:/dashboard";
    }

    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam String name, @RequestParam String email, @RequestParam(required = false) String phone,
                         @RequestParam String password,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOfBirth,
                         HttpSession session, RedirectAttributes ra) {
        AppUser u = auth.register(name, email, phone, password, dateOfBirth);
        currentUser.login(session, u);
        ra.addFlashAttribute("success", "Account created. Upload your CNIC and license to start renting.");
        return "redirect:/customer/verification";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        currentUser.logout(session);
        return "redirect:/";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session) {
        AppUser u = currentUser.require(session);
        switch (u.getRole()) {
            case ADMIN:
                return "redirect:/admin/dashboard";
            case MANAGER:
                return "redirect:/manager/dashboard";
            case STAFF:
                return "redirect:/staff/dashboard";
            case DRIVER:
                return "redirect:/driver/dashboard";
            default:
                return "redirect:/customer/dashboard";
        }
    }

    @GetMapping("/access-denied")
    public String denied() {
        return "access-denied";
    }

    @GetMapping("/notifications")
    public String notificationsPage(HttpSession session, Model model) {
        AppUser u = currentUser.require(session);
        model.addAttribute("items", notifications.forUser(u));
        return "notifications";
    }

    @PostMapping("/notifications/read")
    public String markRead(HttpSession session) {
        notifications.markAllRead(currentUser.require(session));
        return "redirect:/notifications";
    }

    @GetMapping("/invoice/{id}")
    public String invoice(@PathVariable Long id, HttpSession session, Model model) {
        AppUser u = currentUser.require(session);
        Invoice invoice = invoices.findById(id).orElseThrow(() -> new BusinessException("Invoice not found."));
        Booking b = invoice.getRental().getBooking();
        if (u.getRole() == Role.CUSTOMER && !b.getCustomer().getId().equals(u.getId())) {
            throw new BusinessException("This invoice is not yours.");
        }
        if (u.getRole() == Role.DRIVER) {
            throw new BusinessException("Drivers cannot open invoices.");
        }
        model.addAttribute("invoice", invoice);
        model.addAttribute("booking", b);
        model.addAttribute("rental", invoice.getRental());
        model.addAttribute("payments", payments.findByBookingOrderByCreatedAtAsc(b));
        return "invoice";
    }
}
