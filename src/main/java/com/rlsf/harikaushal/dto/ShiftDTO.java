package com.rlsf.harikaushal.dto;



import com.rlsf.harikaushal.model.enums.ShiftType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShiftDTO {

    private Long id;

    @NotNull(message = "Shift type is required")
    private ShiftType shiftType;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;

    private Integer durationHours;

    @NotNull(message = "Monthly price is required")
    @Min(value = 0, message = "Price must be positive")
    private BigDecimal monthlyPrice;

    @NotNull(message = "Total seats is required")
    @Min(value = 1, message = "Total seats must be at least 1")
    private Integer totalSeats;

    private Integer availableSeats;

    private Boolean isActive;
}