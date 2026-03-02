package com.rlsf.harikaushal.model;


import com.rlsf.harikaushal.model.enums.ShiftType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shifts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shift {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "shift_type", nullable = false)
    @NotNull(message = "Shift type is required")
    private ShiftType shiftType;

    @Column(name = "start_time", nullable = false)
    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    @NotNull(message = "End time is required")
    private LocalTime endTime;

    @Column(name = "duration_hours", nullable = false)
    private Integer durationHours;

    @Column(name = "monthly_price", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Monthly price is required")
    @Min(value = 0, message = "Price must be positive")
    private BigDecimal monthlyPrice;

    @Column(name = "total_seats", nullable = false)
    @Min(value = 1, message = "Total seats must be at least 1")
    private Integer totalSeats;

    @Column(name = "available_seats", nullable = false)
    private Integer availableSeats;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @OneToMany(mappedBy = "shift", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Booking> bookings = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (durationHours == null && shiftType != null) {
            durationHours = shiftType.getHours();
        }
        if (availableSeats == null) {
            availableSeats = totalSeats;
        }
    }

    public void decrementAvailableSeats() {
        if (availableSeats > 0) {
            availableSeats--;
        }
    }

    public void incrementAvailableSeats() {
        if (availableSeats < totalSeats) {
            availableSeats++;
        }
    }
}
