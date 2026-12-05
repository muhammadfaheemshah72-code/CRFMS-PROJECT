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
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByRental(Rental rental);

    List<Invoice> findAllByOrderByCreatedAtDesc();

    @Query("select i.branch.name, sum(i.total) from Invoice i group by i.branch.name order by sum(i.total) desc")
    List<Object[]> revenuePerBranch();

    @Query("select sum(i.total) from Invoice i")
    java.math.BigDecimal totalRevenue();
}
