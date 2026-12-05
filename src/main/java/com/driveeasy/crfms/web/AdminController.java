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


/** Admin pages: dashboard, branches, user accounts, vehicle categories and rental rates. */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CurrentUser currentUser;
    private final AdminService admin;
    private final DashboardService dashboard;
    private final BranchRepository branches;
    private final UserRepository users;
    private final CategoryRepository categories;

    public AdminController(CurrentUser currentUser, AdminService admin, DashboardService dashboard,
                           BranchRepository branches, UserRepository users, CategoryRepository categories) {
        this.currentUser = currentUser;
        this.admin = admin;
        this.dashboard = dashboard;
        this.branches = branches;
        this.users = users;
        this.categories = categories;
    }

    @GetMapping("/dashboard")
    public String dashboardPage(Model model) {
        model.addAttribute("data", dashboard.analytics());
        model.addAttribute("title", "Admin Dashboard");
        return "admin/dashboard";
    }

    // ---------- branches ----------
    @GetMapping("/branches")
    public String branchesPage(Model model) {
        model.addAttribute("branches", branches.findAll());
        return "admin/branches";
    }

    @PostMapping("/branches/save")
    public String saveBranch(@RequestParam(required = false) Long id, @RequestParam String name, @RequestParam String city,
                             @RequestParam(required = false) String address, @RequestParam(required = false) String phone,
                             RedirectAttributes ra) {
        admin.saveBranch(id, name, city, address, phone);
        ra.addFlashAttribute("success", "Branch saved.");
        return "redirect:/admin/branches";
    }

    @PostMapping("/branches/{id}/toggle")
    public String toggleBranch(@PathVariable Long id, @RequestParam boolean active, RedirectAttributes ra) {
        admin.setBranchActive(id, active);
        ra.addFlashAttribute("success", active ? "Branch activated." : "Branch deactivated.");
        return "redirect:/admin/branches";
    }

    // ---------- users ----------
    @GetMapping("/users")
    public String usersPage(Model model) {
        model.addAttribute("users", users.findAll());
        model.addAttribute("branches", branches.findByActiveTrueOrderByCityAscNameAsc());
        model.addAttribute("roles", Role.values());
        return "admin/users";
    }

    @PostMapping("/users/create")
    public String createUser(@RequestParam String name, @RequestParam String email, @RequestParam(required = false) String phone,
                             @RequestParam String password, @RequestParam Role role,
                             @RequestParam(required = false) Long branchId, RedirectAttributes ra) {
        admin.createUser(name, email, phone, password, role, branchId);
        ra.addFlashAttribute("success", "Account created.");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, @RequestParam boolean active, HttpSession session, RedirectAttributes ra) {
        admin.setUserActive(currentUser.require(session), id, active);
        ra.addFlashAttribute("success", active ? "Account enabled." : "Account disabled.");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/reset")
    public String resetPassword(@PathVariable Long id, @RequestParam String password, RedirectAttributes ra) {
        admin.resetPassword(id, password);
        ra.addFlashAttribute("success", "Password changed.");
        return "redirect:/admin/users";
    }

    // ---------- categories ----------
    @GetMapping("/categories")
    public String categoriesPage(Model model) {
        model.addAttribute("categories", categories.findAll());
        return "admin/categories";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@RequestParam(required = false) Long id, @RequestParam String name,
                               @RequestParam BigDecimal dailyRate, @RequestParam BigDecimal driverDailyCharge,
                               @RequestParam BigDecimal lateFinePerHour, @RequestParam int freeKmPerDay,
                               @RequestParam BigDecimal extraKmRate, @RequestParam BigDecimal fuelRate,
                               @RequestParam BigDecimal securityDeposit,
                               @RequestParam(defaultValue = "false") boolean selfDriveAllowed, RedirectAttributes ra) {
        admin.saveCategory(id, name, dailyRate, driverDailyCharge, lateFinePerHour, freeKmPerDay, extraKmRate, fuelRate,
                securityDeposit, selfDriveAllowed);
        ra.addFlashAttribute("success", "Category and rates saved.");
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/toggle")
    public String toggleCategory(@PathVariable Long id, @RequestParam boolean active, RedirectAttributes ra) {
        admin.setCategoryActive(id, active);
        ra.addFlashAttribute("success", active ? "Category activated." : "Category deactivated.");
        return "redirect:/admin/categories";
    }
}
