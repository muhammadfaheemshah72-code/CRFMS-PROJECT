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
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByCustomerOrderByStartTimeDesc(AppUser customer);

    List<Booking> findByStatusOrderByStartTimeAsc(BookingStatus status);

    List<Booking> findByDriverOrderByStartTimeDesc(AppUser driver);

    List<Booking> findByWithDriverTrueAndDriverIsNullAndStatusOrderByStartTimeAsc(BookingStatus status);

    List<Booking> findByVehicleIdAndStatus(Long vehicleId, BookingStatus status);

    List<Booking> findByStatusAndEndTimeBefore(BookingStatus status, LocalDateTime time);

    List<Booking> findByStatusAndStartTimeBetween(BookingStatus status, LocalDateTime from, LocalDateTime to);

    List<Booking> findByStatusAndEndTimeBetween(BookingStatus status, LocalDateTime from, LocalDateTime to);

    @Query("select distinct b.vehicle.id from Booking b where b.status in (:statuses) and b.startTime < :endTime and b.endTime > :startTime")
    List<Long> findBusyVehicleIds(@Param("statuses") List<BookingStatus> statuses,
                                  @Param("startTime") LocalDateTime start,
                                  @Param("endTime") LocalDateTime end);

    @Query("select count(b) from Booking b where b.vehicle.id = :vehicleId and b.status in (:statuses) and b.startTime < :endTime and b.endTime > :startTime")
    long countVehicleOverlap(@Param("vehicleId") Long vehicleId,
                             @Param("statuses") List<BookingStatus> statuses,
                             @Param("startTime") LocalDateTime start,
                             @Param("endTime") LocalDateTime end);

    @Query("select count(b) from Booking b where b.driver.id = :driverId and b.status in (:statuses) and b.startTime < :endTime and b.endTime > :startTime")
    long countDriverOverlap(@Param("driverId") Long driverId,
                            @Param("statuses") List<BookingStatus> statuses,
                            @Param("startTime") LocalDateTime start,
                            @Param("endTime") LocalDateTime end);

    @Query("select count(b) from Booking b where b.vehicle.id = :vehicleId and b.status = :status and b.endTime > :currentTime")
    long countFutureByVehicle(@Param("vehicleId") Long vehicleId, @Param("status") BookingStatus status, @Param("currentTime") LocalDateTime now);

    @Query("select concat(b.vehicle.make, ' ', b.vehicle.model, ' (', b.vehicle.plateNumber, ')'), count(b) from Booking b where b.status in (:statuses) group by b.vehicle.id, b.vehicle.make, b.vehicle.model, b.vehicle.plateNumber order by count(b) desc")
    List<Object[]> mostRentedVehicles(@Param("statuses") List<BookingStatus> statuses);
}
