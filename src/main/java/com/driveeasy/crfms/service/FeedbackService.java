package com.driveeasy.crfms.service;

import com.driveeasy.crfms.domain.*;
import com.driveeasy.crfms.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;


/** Ratings and complaints. */
@Service
public class FeedbackService {

    private final FeedbackRepository feedbacks;
    private final ComplaintRepository complaints;
    private final BookingRepository bookings;
    private final NotificationService notifications;

    public FeedbackService(FeedbackRepository feedbacks, ComplaintRepository complaints, BookingRepository bookings,
                           NotificationService notifications) {
        this.feedbacks = feedbacks;
        this.complaints = complaints;
        this.bookings = bookings;
        this.notifications = notifications;
    }

    @Transactional
    public void rate(AppUser customer, Long bookingId, int rating, String comment) {
        Booking b = bookings.findById(bookingId).orElseThrow(() -> new BusinessException("Booking not found."));
        if (!b.getCustomer().getId().equals(customer.getId())) {
            throw new BusinessException("This is not your booking.");
        }
        if (b.getStatus() != BookingStatus.COMPLETED) {
            throw new BusinessException("You can rate a rental after it is completed.");
        }
        if (rating < 1 || rating > 5) {
            throw new BusinessException("Rating must be from 1 to 5.");
        }
        if (feedbacks.findByBooking(b).isPresent()) {
            throw new BusinessException("You already rated this rental.");
        }
        Feedback f = new Feedback();
        f.setBooking(b);
        f.setCustomer(customer);
        f.setRating(rating);
        f.setCommentText(comment);
        f.setCreatedAt(LocalDateTime.now());
        feedbacks.save(f);
    }

    @Transactional
    public Complaint fileComplaint(AppUser customer, Long bookingId, String subject, String description) {
        if (subject == null || subject.isBlank() || description == null || description.isBlank()) {
            throw new BusinessException("Write the subject and the details of the complaint.");
        }
        Complaint c = new Complaint();
        c.setCustomer(customer);
        if (bookingId != null) {
            Booking b = bookings.findById(bookingId).orElseThrow(() -> new BusinessException("Booking not found."));
            if (!b.getCustomer().getId().equals(customer.getId())) {
                throw new BusinessException("This is not your booking.");
            }
            c.setBooking(b);
        }
        c.setSubject(subject.trim());
        c.setDescription(description.trim());
        c.setStatus(ComplaintStatus.OPEN);
        c.setCreatedAt(LocalDateTime.now());
        c = complaints.save(c);
        notifications.notifyRole(Role.STAFF, "COMPLAINT", "New complaint from " + customer.getName() + ": " + c.getSubject(), "/staff/complaints");
        return c;
    }

    @Transactional
    public void resolve(AppUser staff, Long complaintId, String resolution) {
        if (resolution == null || resolution.isBlank()) {
            throw new BusinessException("Write how the complaint was resolved.");
        }
        Complaint c = complaints.findById(complaintId).orElseThrow(() -> new BusinessException("Complaint not found."));
        if (c.getStatus() == ComplaintStatus.RESOLVED) {
            throw new BusinessException("This complaint is already resolved.");
        }
        c.setStatus(ComplaintStatus.RESOLVED);
        c.setResolution(resolution.trim());
        c.setResolvedBy(staff);
        c.setResolvedAt(LocalDateTime.now());
        complaints.save(c);
        notifications.notifyUser(c.getCustomer(), "COMPLAINT", "Your complaint \"" + c.getSubject() + "\" is resolved: " + c.getResolution(), "/customer/complaints");
    }
}
