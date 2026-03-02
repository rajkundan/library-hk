package com.rlsf.harikaushal.controller;

import com.rlsf.harikaushal.dto.ApiResponse;
import com.rlsf.harikaushal.dto.BookingDTO;
import com.rlsf.harikaushal.dto.BookingRequestDTO;
import com.rlsf.harikaushal.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Slf4j
//@Tag(name = "Booking Management", description = "APIs for managing bookings")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
   // @Operation(summary = "Create new booking")
    public ResponseEntity<ApiResponse<BookingDTO>> createBooking(
            @Valid @RequestBody BookingRequestDTO request) {
        log.info("REST request to create booking for student: {}", request.getStudentId());
        BookingDTO created = bookingService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Booking created successfully"));
    }

    @GetMapping("/{id}")
    //@Operation(summary = "Get booking by ID")
    public ResponseEntity<ApiResponse<BookingDTO>> getBookingById(@PathVariable Long id) {
        log.info("REST request to get booking: {}", id);
        BookingDTO booking = bookingService.getBookingById(id);
        return ResponseEntity.ok(ApiResponse.success(booking, "Booking retrieved successfully"));
    }

    @GetMapping("/student/{studentId}")
    //@Operation(summary = "Get student bookings")
    public ResponseEntity<ApiResponse<List<BookingDTO>>> getStudentBookings(
            @PathVariable Long studentId) {
        log.info("REST request to get bookings for student: {}", studentId);
        List<BookingDTO> bookings = bookingService.getStudentBookings(studentId);
        return ResponseEntity.ok(ApiResponse.success(bookings,
                "Retrieved " + bookings.size() + " bookings"));
    }

    @GetMapping("/month/{month}")
    //@Operation(summary = "Get bookings by month")
    public ResponseEntity<ApiResponse<List<BookingDTO>>> getBookingsByMonth(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate month) {
        log.info("REST request to get bookings for month: {}", month);
        List<BookingDTO> bookings = bookingService.getBookingsByMonth(month);
        return ResponseEntity.ok(ApiResponse.success(bookings,
                "Retrieved " + bookings.size() + " bookings"));
    }

    @PatchMapping("/{id}/confirm")
   // @Operation(summary = "Confirm booking")
    public ResponseEntity<ApiResponse<BookingDTO>> confirmBooking(@PathVariable Long id) {
        log.info("REST request to confirm booking: {}", id);
        BookingDTO confirmed = bookingService.confirmBooking(id);
        return ResponseEntity.ok(ApiResponse.success(confirmed, "Booking confirmed successfully"));
    }

    @PatchMapping("/{id}/cancel")
   // @Operation(summary = "Cancel booking")
    public ResponseEntity<ApiResponse<BookingDTO>> cancelBooking(@PathVariable Long id) {
        log.info("REST request to cancel booking: {}", id);
        BookingDTO cancelled = bookingService.cancelBooking(id);
        return ResponseEntity.ok(ApiResponse.success(cancelled, "Booking cancelled successfully"));
    }
}
