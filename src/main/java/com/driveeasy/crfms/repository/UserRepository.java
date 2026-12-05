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
public interface UserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmail(String email);

    boolean existsByEmail(String email);

    List<AppUser> findByRoleOrderByNameAsc(Role role);

    List<AppUser> findByRoleAndActiveTrueOrderByNameAsc(Role role);

    List<AppUser> findByVerificationStatusOrderByNameAsc(VerificationStatus status);

    List<AppUser> findByRoleAndBlacklistedTrueOrderByNameAsc(Role role);

    long countByRole(Role role);
}
