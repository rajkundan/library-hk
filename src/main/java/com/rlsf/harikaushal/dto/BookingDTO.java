package com.rlsf.harikaushal.dto;

import com.rlsf.harikaushal.model.enums.BookingStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingDTO {

    private Long id;

    private String bookingId;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    private String studentName;

    @NotNull(message = "Shift ID is required")
    private Long shiftId;

    private String shiftType;

    @NotNull(message = "Booking month is required")
    private LocalDate bookingMonth;

    private Integer seatNumber;

    private BookingStatus bookingStatus;

    private LocalDateTime bookingDate;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}

