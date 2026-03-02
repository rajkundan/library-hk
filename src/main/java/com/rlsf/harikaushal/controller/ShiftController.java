package com.rlsf.harikaushal.controller;

import com.rlsf.harikaushal.dto.ApiResponse;
import com.rlsf.harikaushal.dto.ShiftDTO;
import com.rlsf.harikaushal.model.enums.ShiftType;
import com.rlsf.harikaushal.service.ShiftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shifts")
@RequiredArgsConstructor
@Slf4j
//@Tag(name = "Shift Management", description = "APIs for managing library shifts")
public class ShiftController {

    private final ShiftService shiftService;

    @PostMapping
   // @Operation(summary = "Create new shift")
    public ResponseEntity<ApiResponse<ShiftDTO>> createShift(@Valid @RequestBody ShiftDTO dto) {
        log.info("REST request to create shift: {}", dto.getShiftType());
        ShiftDTO created = shiftService.createShift(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Shift created successfully"));
    }

    @GetMapping("/{id}")
    //@Operation(summary = "Get shift by ID")
    public ResponseEntity<ApiResponse<ShiftDTO>> getShiftById(@PathVariable Long id) {
        log.info("REST request to get shift: {}", id);
        ShiftDTO shift = shiftService.getShiftById(id);
        return ResponseEntity.ok(ApiResponse.success(shift, "Shift retrieved successfully"));
    }

    @GetMapping
    //@Operation(summary = "Get all shifts")
    public ResponseEntity<ApiResponse<List<ShiftDTO>>> getAllShifts() {
        log.info("REST request to get all shifts");
        List<ShiftDTO> shifts = shiftService.getAllShifts();
        return ResponseEntity.ok(ApiResponse.success(shifts,
                "Retrieved " + shifts.size() + " shifts"));
    }

    @GetMapping("/available")
    //@Operation(summary = "Get available shifts")
    public ResponseEntity<ApiResponse<List<ShiftDTO>>> getAvailableShifts() {
        log.info("REST request to get available shifts");
        List<ShiftDTO> shifts = shiftService.getAvailableShifts();
        return ResponseEntity.ok(ApiResponse.success(shifts,
                "Found " + shifts.size() + " available shifts"));
    }

    @GetMapping("/type/{type}")
   // @Operation(summary = "Get shifts by type")
    public ResponseEntity<ApiResponse<List<ShiftDTO>>> getShiftsByType(
            @PathVariable ShiftType type) {
        log.info("REST request to get shifts by type: {}", type);
        List<ShiftDTO> shifts = shiftService.getShiftsByType(type);
        return ResponseEntity.ok(ApiResponse.success(shifts,
                "Found " + shifts.size() + " shifts"));
    }

    @PutMapping("/{id}")
   // @Operation(summary = "Update shift")
    public ResponseEntity<ApiResponse<ShiftDTO>> updateShift(
            @PathVariable Long id,
            @Valid @RequestBody ShiftDTO dto) {
        log.info("REST request to update shift: {}", id);
        ShiftDTO updated = shiftService.updateShift(id, dto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Shift updated successfully"));
    }

    @DeleteMapping("/{id}")
   // @Operation(summary = "Delete shift")
    public ResponseEntity<ApiResponse<Void>> deleteShift(@PathVariable Long id) {
        log.info("REST request to delete shift: {}", id);
        shiftService.deleteShift(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Shift deleted successfully"));
    }
}
