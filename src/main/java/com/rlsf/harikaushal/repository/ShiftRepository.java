package com.rlsf.harikaushal.repository;

import com.rlsf.harikaushal.model.Shift;
import com.rlsf.harikaushal.model.enums.ShiftType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ShiftRepository extends JpaRepository<Shift,Long> {

    List<Shift> findByShiftType(ShiftType shiftType);

    List<Shift> findByIsActive(Boolean isActive);

    @Query("SELECT s FROM Shift s WHERE s.availableSeats > 0 AND s.isActive = true")
    List<Shift> findAvailableShifts();

    @Query("SELECT s FROM Shift s WHERE s.shiftType = :shiftType AND s.availableSeats > 0 AND s.isActive = true")
    List<Shift> findAvailableShiftsByType(ShiftType shiftType);

    Optional<Shift> findByShiftTypeAndIsActive(ShiftType shiftType, Boolean isActive);

}
