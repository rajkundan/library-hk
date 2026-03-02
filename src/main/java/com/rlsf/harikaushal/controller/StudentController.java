package com.rlsf.harikaushal.controller;

import com.rlsf.harikaushal.dto.ApiResponse;
import com.rlsf.harikaushal.dto.StudentDTO;
import com.rlsf.harikaushal.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Slf4j
//@Tag(name = "Student Management", description = "APIs for managing students")
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    //@Operation(summary = "Register new student")
    public ResponseEntity<ApiResponse<StudentDTO>> createStudent(@Valid @RequestBody StudentDTO dto) {
        log.info("REST request to create student: {}", dto.getEmail());
        StudentDTO created = studentService.createStudent(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Student registered successfully"));
    }

    @GetMapping("/{id}")
    //@Operation(summary = "Get student by ID")
    public ResponseEntity<ApiResponse<StudentDTO>> getStudentById(@PathVariable Long id) {
        log.info("REST request to get student: {}", id);
        StudentDTO student = studentService.getStudentById(id);
        return ResponseEntity.ok(ApiResponse.success(student, "Student retrieved successfully"));
    }

    @GetMapping
    //@Operation(summary = "Get all students")
    public ResponseEntity<ApiResponse<List<StudentDTO>>> getAllStudents(
            @RequestParam(required = false) Boolean active) {
        log.info("REST request to get all students, active: {}", active);

        List<StudentDTO> students = active != null && active
                ? studentService.getActiveStudents()
                : studentService.getAllStudents();

        return ResponseEntity.ok(ApiResponse.success(students,
                "Retrieved " + students.size() + " students"));
    }

    @GetMapping("/search")
    //@Operation(summary = "Search students")
    public ResponseEntity<ApiResponse<List<StudentDTO>>> searchStudents(
            @RequestParam String q) {
        log.info("REST request to search students: {}", q);
        List<StudentDTO> students = studentService.searchStudents(q);
        return ResponseEntity.ok(ApiResponse.success(students,
                "Found " + students.size() + " students"));
    }

    @PutMapping("/{id}")
    //@Operation(summary = "Update student")
    public ResponseEntity<ApiResponse<StudentDTO>> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentDTO dto) {
        log.info("REST request to update student: {}", id);
        StudentDTO updated = studentService.updateStudent(id, dto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Student updated successfully"));
    }

    @DeleteMapping("/{id}")
    //@Operation(summary = "Delete student")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long id) {
        log.info("REST request to delete student: {}", id);
        studentService.deleteStudent(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Student deleted successfully"));
    }

    @PatchMapping("/{id}/deactivate")
    //@Operation(summary = "Deactivate student")
    public ResponseEntity<ApiResponse<Void>> deactivateStudent(@PathVariable Long id) {
        log.info("REST request to deactivate student: {}", id);
        studentService.deactivateStudent(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Student deactivated successfully"));
    }
}

