package com.driveeasy.crfms.repository;

import com.driveeasy.crfms.domain.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    Optional<Feedback> findByBooking(Booking booking);

    List<Feedback> findAllByOrderByCreatedAtDesc();

    @Query("select avg(f.rating) from Feedback f")
    Double averageRating();
}
