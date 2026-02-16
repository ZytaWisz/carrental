package com.example.carrental.reservation;

import com.example.carrental.common.CarType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<Reservation, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT COUNT(r)
        FROM Reservation r
        WHERE r.carType = :type
        AND r.startDate < :end
        AND r.endDate > :start
    """)
    int countOverlapping(@Param("type") CarType type,
                         @Param("start") LocalDateTime start,
                         @Param("end") LocalDateTime end);
}
