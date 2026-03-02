package com.rlsf.harikaushal.controller;

import com.rlsf.harikaushal.dto.ApiResponse;
import com.rlsf.harikaushal.dto.PaymentDTO;
import com.rlsf.harikaushal.dto.PaymentRequestDTO;
import com.rlsf.harikaushal.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
//@Tag(name = "Payment Management", description = "APIs for managing payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
   // @Operation(summary = "Process payment")
    public ResponseEntity<ApiResponse<PaymentDTO>> processPayment(
            @Valid @RequestBody PaymentRequestDTO request) {
        log.info("REST request to process payment for booking: {}", request.getBookingId());
        PaymentDTO payment = paymentService.processPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(payment, "Payment processed successfully"));
    }

    @GetMapping("/{id}")
    //@Operation(summary = "Get payment by ID")
    public ResponseEntity<ApiResponse<PaymentDTO>> getPaymentById(@PathVariable Long id) {
        log.info("REST request to get payment: {}", id);
        PaymentDTO payment = paymentService.getPaymentById(id);
        return ResponseEntity.ok(ApiResponse.success(payment, "Payment retrieved successfully"));
    }

    @GetMapping("/booking/{bookingId}")
    //@Operation(summary = "Get booking payments")
    public ResponseEntity<ApiResponse<List<PaymentDTO>>> getBookingPayments(
            @PathVariable Long bookingId) {
        log.info("REST request to get payments for booking: {}", bookingId);
        List<PaymentDTO> payments = paymentService.getBookingPayments(bookingId);
        return ResponseEntity.ok(ApiResponse.success(payments,
                "Retrieved " + payments.size() + " payments"));
    }

    @GetMapping("/student/{studentId}")
   // @Operation(summary = "Get student payments")
    public ResponseEntity<ApiResponse<List<PaymentDTO>>> getStudentPayments(
            @PathVariable Long studentId) {
        log.info("REST request to get payments for student: {}", studentId);
        List<PaymentDTO> payments = paymentService.getStudentPayments(studentId);
        return ResponseEntity.ok(ApiResponse.success(payments,
                "Retrieved " + payments.size() + " payments"));
    }

    @PatchMapping("/{id}/refund")
    //@Operation(summary = "Refund payment")
    public ResponseEntity<ApiResponse<PaymentDTO>> refundPayment(@PathVariable Long id) {
        log.info("REST request to refund payment: {}", id);
        PaymentDTO refunded = paymentService.refundPayment(id);
        return ResponseEntity.ok(ApiResponse.success(refunded, "Payment refunded successfully"));
    }

    @GetMapping("/revenue")
  //  @Operation(summary = "Get total revenue")
    public ResponseEntity<ApiResponse<BigDecimal>> getTotalRevenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("REST request to get revenue from {} to {}", startDate, endDate);
        BigDecimal revenue = paymentService.getTotalRevenue(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(revenue, "Revenue calculated successfully"));
    }
}
