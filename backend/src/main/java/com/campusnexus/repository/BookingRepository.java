package com.campusnexus.repository;

import com.campusnexus.entity.Booking;
import com.campusnexus.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("""
            SELECT b FROM Booking b
            WHERE b.resource.id = :resourceId
              AND b.date = :date
              AND b.status IN :statuses
              AND b.startTime < :endTime
              AND :startTime < b.endTime
            """)
    List<Booking> findOverlaps(@Param("resourceId") Long resourceId,
                               @Param("date") LocalDate date,
                               @Param("startTime") LocalTime startTime,
                               @Param("endTime") LocalTime endTime,
                               @Param("statuses") List<BookingStatus> statuses);

    Optional<Booking> findByQrToken(String qrToken);
}
