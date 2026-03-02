package com.rlsf.harikaushal.service;

import com.rlsf.harikaushal.dto.StudentDTO;
import com.rlsf.harikaushal.exception.ResourceNotFoundException;
import com.rlsf.harikaushal.model.Student;
import com.rlsf.harikaushal.repository.StudentRepository;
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
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentDTO createStudent(StudentDTO dto) {
        log.info("Creating new student with email: {}", dto.getEmail());

        if (studentRepository.existsByEmail(dto.getEmail())) {
            log.error("Student with email {} already exists", dto.getEmail());
            throw new IllegalArgumentException("Email already registered");
        }

        Student student = Student.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .build();

        Student saved = studentRepository.save(student);
        log.info("Student created successfully with ID: {}", saved.getStudentId());

        return toDTO(saved);
    }

    public StudentDTO getStudentById(Long id) {
        log.debug("Fetching student by ID: {}", id);
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        return toDTO(student);
    }

    public StudentDTO getStudentByStudentId(String studentId) {
        log.debug("Fetching student by student ID: {}", studentId);
        Student student = studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        return toDTO(student);
    }

    public List<StudentDTO> getAllStudents() {
        log.debug("Fetching all students");
        return studentRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<StudentDTO> getActiveStudents() {
        log.debug("Fetching active students");
        return studentRepository.findByIsActive(true).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public StudentDTO updateStudent(Long id, StudentDTO dto) {
        log.info("Updating student with ID: {}", id);

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));

        if (!student.getEmail().equals(dto.getEmail()) &&
                studentRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email already in use");
        }

        student.setName(dto.getName());
        student.setEmail(dto.getEmail());
        student.setPhone(dto.getPhone());
        student.setAddress(dto.getAddress());

        Student updated = studentRepository.save(student);
        log.info("Student updated successfully: {}", updated.getStudentId());

        return toDTO(updated);
    }

    public void deactivateStudent(Long id) {
        log.info("Deactivating student with ID: {}", id);

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));

        student.setIsActive(false);
        studentRepository.save(student);

        log.info("Student deactivated: {}", student.getStudentId());
    }

    public void deleteStudent(Long id) {
        log.warn("Deleting student with ID: {}", id);

        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student not found with ID: " + id);
        }

        studentRepository.deleteById(id);
        log.info("Student deleted with ID: {}", id);
    }

    public List<StudentDTO> searchStudents(String searchTerm) {
        log.debug("Searching students with term: {}", searchTerm);
        return studentRepository.searchStudents(searchTerm).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private StudentDTO toDTO(Student student) {
        return StudentDTO.builder()
                .id(student.getId())
                .studentId(student.getStudentId())
                .name(student.getName())
                .email(student.getEmail())
                .phone(student.getPhone())
                .address(student.getAddress())
                .registrationDate(student.getRegistrationDate())
                .isActive(student.getIsActive())
                .createdAt(student.getCreatedAt())
                .updatedAt(student.getUpdatedAt())
                .build();
    }
}