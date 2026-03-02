package com.rlsf.harikaushal.service;

import com.rlsf.harikaushal.dto.BookingDTO;
import com.rlsf.harikaushal.dto.BookingRequestDTO;
import com.rlsf.harikaushal.exception.BookingException;
import com.rlsf.harikaushal.exception.ResourceNotFoundException;
import com.rlsf.harikaushal.model.Booking;
import com.rlsf.harikaushal.model.Shift;
import com.rlsf.harikaushal.model.Student;
import com.rlsf.harikaushal.model.enums.BookingStatus;
import com.rlsf.harikaushal.repository.BookingRepository;
import com.rlsf.harikaushal.repository.ShiftRepository;
import com.rlsf.harikaushal.repository.StudentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final StudentRepository studentRepository;
    private final ShiftRepository shiftRepository;

    public BookingDTO createBooking(BookingRequestDTO request) {
        log.info("Creating booking for student: {} and shift: {}",
                request.getStudentId(), request.getShiftId());

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Shift shift = shiftRepository.findById(request.getShiftId())
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found"));

        // Validate booking
        validateBooking(student, shift, request.getBookingMonth());

        // Check if student already has booking for this month
        if (bookingRepository.hasActiveBookingForMonth(student.getId(), request.getBookingMonth())) {
            throw new BookingException("Student already has active booking for this month");
        }

        // Check seat availability
        if (shift.getAvailableSeats() <= 0) {
            throw new BookingException("No seats available for this shift");
        }

        // Create booking
        Booking booking = Booking.builder()
                .student(student)
                .shift(shift)
                .bookingMonth(request.getBookingMonth())
                .bookingStatus(BookingStatus.PENDING)
                .build();

        // Allocate seat
        int seatNumber = shift.getTotalSeats() - shift.getAvailableSeats() + 1;
        booking.setSeatNumber(seatNumber);

        // Decrement available seats
        shift.decrementAvailableSeats();
        shiftRepository.save(shift);

        Booking saved = bookingRepository.save(booking);
        log.info("Booking created successfully with ID: {}", saved.getBookingId());

        return toDTO(saved);
    }

    private void validateBooking(Student student, Shift shift, LocalDate bookingMonth) {
        if (!student.getIsActive()) {
            throw new BookingException("Student account is not active");
        }

        if (!shift.getIsActive()) {
            throw new BookingException("Shift is not active");
        }

        if (bookingMonth.isBefore(LocalDate.now().withDayOfMonth(1))) {
            throw new BookingException("Cannot book for past months");
        }
    }

    public BookingDTO getBookingById(Long id) {
        log.debug("Fetching booking by ID: {}", id);
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        return toDTO(booking);
    }

    public List<BookingDTO> getStudentBookings(Long studentId) {
        log.debug("Fetching bookings for student: {}", studentId);
        return bookingRepository.findByStudentId(studentId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<BookingDTO> getBookingsByMonth(LocalDate month) {
        log.debug("Fetching bookings for month: {}", month);
        return bookingRepository.findByBookingMonth(month).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public BookingDTO confirmBooking(Long id) {
        log.info("Confirming booking with ID: {}", id);

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new BookingException("Only pending bookings can be confirmed");
        }

        booking.setBookingStatus(BookingStatus.CONFIRMED);
        Booking updated = bookingRepository.save(booking);

        log.info("Booking confirmed: {}", updated.getBookingId());
        return toDTO(updated);
    }

    public BookingDTO cancelBooking(Long id) {
        log.info("Cancelling booking with ID: {}", id);

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new BookingException("Booking already cancelled");
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);

        // Release seat
        Shift shift = booking.getShift();
        shift.incrementAvailableSeats();
        shiftRepository.save(shift);

        Booking updated = bookingRepository.save(booking);
        log.info("Booking cancelled: {}", updated.getBookingId());

        return toDTO(updated);
    }

    public void expirePendingBookings() {
        log.info("Checking for expired pending bookings");

        LocalDateTime expiryTime = LocalDateTime.now().minusHours(24);
        List<Booking> expiredBookings = bookingRepository.findExpiredPendingBookings(expiryTime);

        expiredBookings.forEach(booking -> {
            booking.setBookingStatus(BookingStatus.EXPIRED);

            // Release seat
            Shift shift = booking.getShift();
            shift.incrementAvailableSeats();
            shiftRepository.save(shift);

            bookingRepository.save(booking);
            log.info("Booking expired: {}", booking.getBookingId());
        });

        log.info("Expired {} pending bookings", expiredBookings.size());
    }

    private BookingDTO toDTO(Booking booking) {
        return BookingDTO.builder()
                .id(booking.getId())
                .bookingId(booking.getBookingId())
                .studentId(booking.getStudent().getId())
                .studentName(booking.getStudent().getName())
                .shiftId(booking.getShift().getId())
                .shiftType(booking.getShift().getShiftType().name())
                .bookingMonth(booking.getBookingMonth())
                .seatNumber(booking.getSeatNumber())
                .bookingStatus(booking.getBookingStatus())
                .bookingDate(booking.getBookingDate())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }
}
