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
public interface MaintenanceRepository extends JpaRepository<MaintenanceRecord, Long> {

    List<MaintenanceRecord> findByVehicleOrderByScheduledDateDesc(Vehicle vehicle);

    List<MaintenanceRecord> findAllByOrderByScheduledDateDesc();

    List<MaintenanceRecord> findByStatusInOrderByScheduledDateAsc(List<MaintenanceStatus> statuses);

    @Query("select distinct m.vehicle.id from MaintenanceRecord m where m.status in (:statuses) and m.scheduledDate >= :fromDate and m.scheduledDate <= :toDate")
    List<Long> findBlockedVehicleIds(@Param("statuses") List<MaintenanceStatus> statuses,
                                     @Param("fromDate") LocalDate from,
                                     @Param("toDate") LocalDate to);
}
