package com.rlsf.harikaushal.service;

import com.rlsf.harikaushal.dto.ShiftDTO;
import com.rlsf.harikaushal.exception.ResourceNotFoundException;
import com.rlsf.harikaushal.model.Shift;
import com.rlsf.harikaushal.model.enums.ShiftType;
import com.rlsf.harikaushal.repository.ShiftRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ShiftService {

    private final ShiftRepository shiftRepository;

    public ShiftDTO createShift(ShiftDTO dto) {
        log.info("Creating new shift: {}", dto.getShiftType());

        Shift shift = Shift.builder()
                .shiftType(dto.getShiftType())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .monthlyPrice(dto.getMonthlyPrice())
                .totalSeats(dto.getTotalSeats())
                .build();

        Shift saved = shiftRepository.save(shift);
        log.info("Shift created successfully with ID: {}", saved.getId());

        return toDTO(saved);
    }

    public ShiftDTO getShiftById(Long id) {
        log.debug("Fetching shift by ID: {}", id);
        Shift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with ID: " + id));
        return toDTO(shift);
    }

    public List<ShiftDTO> getAllShifts() {
        log.debug("Fetching all shifts");
        return shiftRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<ShiftDTO> getAvailableShifts() {
        log.debug("Fetching available shifts");
        return shiftRepository.findAvailableShifts().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<ShiftDTO> getShiftsByType(ShiftType type) {
        log.debug("Fetching shifts by type: {}", type);
        return shiftRepository.findByShiftType(type).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public ShiftDTO updateShift(Long id, ShiftDTO dto) {
        log.info("Updating shift with ID: {}", id);

        Shift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with ID: " + id));

        shift.setStartTime(dto.getStartTime());
        shift.setEndTime(dto.getEndTime());
        shift.setMonthlyPrice(dto.getMonthlyPrice());
        shift.setTotalSeats(dto.getTotalSeats());
        shift.setIsActive(dto.getIsActive());

        Shift updated = shiftRepository.save(shift);
        log.info("Shift updated successfully: {}", updated.getId());

        return toDTO(updated);
    }

    public void deleteShift(Long id) {
        log.warn("Deleting shift with ID: {}", id);

        if (!shiftRepository.existsById(id)) {
            throw new ResourceNotFoundException("Shift not found with ID: " + id);
        }

        shiftRepository.deleteById(id);
        log.info("Shift deleted with ID: {}", id);
    }

    private ShiftDTO toDTO(Shift shift) {
        return ShiftDTO.builder()
                .id(shift.getId())
                .shiftType(shift.getShiftType())
                .startTime(shift.getStartTime())
                .endTime(shift.getEndTime())
                .durationHours(shift.getDurationHours())
                .monthlyPrice(shift.getMonthlyPrice())
                .totalSeats(shift.getTotalSeats())
                .availableSeats(shift.getAvailableSeats())
                .isActive(shift.getIsActive())
                .build();
    }
}

