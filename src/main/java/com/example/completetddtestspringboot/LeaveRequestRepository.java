package com.example.completetddtestspringboot;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequestEntity, Long> {

    @Query("""
            SELECT COUNT(l) > 0
            FROM LeaveRequestEntity l
            WHERE l.employeeId = :employeeId
              AND l.status <> 'REJECTED'
              AND l.startDate <= :endDate
              AND l.endDate >= :startDate
            """)
    boolean existsOverlappingLeave(
            @Param("employeeId") String employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

}
