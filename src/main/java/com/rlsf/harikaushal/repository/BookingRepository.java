package com.rlsf.harikaushal.repository;

import com.rlsf.harikaushal.model.Booking;
import com.rlsf.harikaushal.model.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking,Long> {

    Optional<Booking> findByBookingId(String bookingId);

    List<Booking> findByStudentId(Long studentId);

    List<Booking> findByShiftId(Long shiftId);

    List<Booking> findByBookingStatus(BookingStatus status);

    @Query("SELECT b FROM Booking b WHERE b.student.id = :studentId AND b.bookingStatus = :status")
    List<Booking> findByStudentIdAndStatus(@Param("studentId") Long studentId,
                                           @Param("status") BookingStatus status);

    @Query("SELECT b FROM Booking b WHERE b.bookingMonth = :month")
    List<Booking> findByBookingMonth(@Param("month") LocalDate month);

    @Query("SELECT b FROM Booking b WHERE b.student.id = :studentId AND " +
            "b.shift.id = :shiftId AND b.bookingMonth = :month")
    Optional<Booking> findByStudentAndShiftAndMonth(@Param("studentId") Long studentId,
                                                    @Param("shiftId") Long shiftId,
                                                    @Param("month") LocalDate month);

    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM Booking b " +
            "WHERE b.student.id = :studentId AND b.bookingMonth = :month AND " +
            "b.bookingStatus IN ('CONFIRMED', 'PENDING')")
    boolean hasActiveBookingForMonth(@Param("studentId") Long studentId,
                                     @Param("month") LocalDate month);

    @Query("SELECT b FROM Booking b WHERE b.bookingStatus = 'PENDING' AND " +
            "b.bookingDate < :expiryTime")
    List<Booking> findExpiredPendingBookings(@Param("expiryTime") LocalDateTime expiryTime);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.shift.id = :shiftId AND " +
            "b.bookingMonth = :month AND b.bookingStatus = 'CONFIRMED'")
    Long countConfirmedBookingsForShiftAndMonth(@Param("shiftId") Long shiftId,
                                                @Param("month") LocalDate month);
}
