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
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByActiveTrueOrderByMakeAscModelAsc();

    List<Vehicle> findByActiveTrueAndBranchIdOrderByMakeAsc(Long branchId);

    long countByActiveTrueAndStatus(VehicleStatus status);

    long countByActiveTrue();

    Optional<Vehicle> findByPlateNumber(String plateNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Vehicle v where v.id = :id")
    Optional<Vehicle> findByIdForUpdate(@Param("id") Long id);
}
