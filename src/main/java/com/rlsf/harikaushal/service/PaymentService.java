package com.rlsf.harikaushal.service;

import com.rlsf.harikaushal.dto.PaymentDTO;
import com.rlsf.harikaushal.dto.PaymentRequestDTO;
import com.rlsf.harikaushal.exception.PaymentException;
import com.rlsf.harikaushal.exception.ResourceNotFoundException;
import com.rlsf.harikaushal.model.Booking;
import com.rlsf.harikaushal.model.Payment;
import com.rlsf.harikaushal.model.enums.BookingStatus;
import com.rlsf.harikaushal.model.enums.PaymentStatus;
import com.rlsf.harikaushal.repository.BookingRepository;
import com.rlsf.harikaushal.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;

    private static final int REFUND_ALLOWED_DAYS = 3;

    public PaymentDTO processPayment(PaymentRequestDTO request) {
        log.info("Processing payment for booking: {}", request.getBookingId());

        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        // Validate payment
        validatePayment(booking, request);

        // Check if payment already exists
        if (paymentRepository.findByBookingIdAndStatus(booking.getId(), PaymentStatus.SUCCESS).isPresent()) {
            throw new PaymentException("Payment already completed for this booking");
        }

        // Create payment
        Payment payment = Payment.builder()
                .booking(booking)
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .transactionReference(request.getTransactionReference())
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        try {
            // Simulate payment processing
            boolean paymentSuccess = processPaymentWithGateway(request);

            if (paymentSuccess) {
                payment.setPaymentStatus(PaymentStatus.SUCCESS);
                bookingService.confirmBooking(booking.getId());
                log.info("Payment successful for booking: {}", booking.getBookingId());
            } else {
                payment.setPaymentStatus(PaymentStatus.FAILED);
                log.error("Payment failed for booking: {}", booking.getBookingId());
            }
        } catch (Exception e) {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            log.error("Payment processing error: {}", e.getMessage());
        }

        Payment saved = paymentRepository.save(payment);
        return toDTO(saved);
    }

    private boolean processPaymentWithGateway(PaymentRequestDTO request) {
        // Simulate payment gateway processing
        log.debug("Processing payment with gateway...");

        // In real implementation, integrate with payment gateway
        // For now, return success
        return true;
    }

    private void validatePayment(Booking booking, PaymentRequestDTO request) {
        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new PaymentException("Cannot pay for cancelled booking");
        }

        if (booking.getBookingStatus() == BookingStatus.EXPIRED) {
            throw new PaymentException("Cannot pay for expired booking");
        }

        // Validate amount matches shift price
        BigDecimal expectedAmount = booking.getShift().getMonthlyPrice();
        if (request.getAmount().compareTo(expectedAmount) != 0) {
            throw new PaymentException("Payment amount does not match shift price");
        }
    }

    public PaymentDTO getPaymentById(Long id) {
        log.debug("Fetching payment by ID: {}", id);
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        return toDTO(payment);
    }

    public List<PaymentDTO> getBookingPayments(Long bookingId) {
        log.debug("Fetching payments for booking: {}", bookingId);
        return paymentRepository.findByBookingId(bookingId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<PaymentDTO> getStudentPayments(Long studentId) {
        log.debug("Fetching payments for student: {}", studentId);
        return paymentRepository.findByStudentId(studentId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public PaymentDTO refundPayment(Long paymentId) {
        log.info("Processing refund for payment: {}", paymentId);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        // Validate refund eligibility
        validateRefund(payment);

        payment.setPaymentStatus(PaymentStatus.REFUNDED);

        // Cancel the booking
        Booking booking = payment.getBooking();
        bookingService.cancelBooking(booking.getId());

        Payment updated = paymentRepository.save(payment);
        log.info("Refund processed for payment: {}", updated.getPaymentId());

        return toDTO(updated);
    }

    private void validateRefund(Payment payment) {
        if (payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
            throw new PaymentException("Only successful payments can be refunded");
        }

        long daysSincePayment = ChronoUnit.DAYS.between(
                payment.getPaymentDate().toLocalDate(),
                LocalDateTime.now().toLocalDate()
        );

        if (daysSincePayment > REFUND_ALLOWED_DAYS) {
            throw new PaymentException("Refund period expired. Refunds allowed within " +
                    REFUND_ALLOWED_DAYS + " days of payment");
        }
    }

    public BigDecimal getTotalRevenue(LocalDateTime  startDate, LocalDateTime endDate) {
        log.debug("Calculating total revenue from {} to {}", startDate, endDate);

        BigDecimal revenue = paymentRepository.getTotalRevenueForPeriod(startDate, endDate);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    public Long getSuccessfulPaymentCount(LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Counting successful payments from {} to {}", startDate, endDate);
        return paymentRepository.countSuccessfulPaymentsForPeriod(startDate, endDate);
    }

    private PaymentDTO toDTO(Payment payment) {
        return PaymentDTO.builder()
                .id(payment.getId())
                .paymentId(payment.getPaymentId())
                .bookingId(payment.getBooking().getId())
                .bookingReference(payment.getBooking().getBookingId())
                .amount(payment.getAmount())
                .paymentDate(payment.getPaymentDate())
                .paymentMethod(payment.getPaymentMethod())
                .paymentStatus(payment.getPaymentStatus())
                .transactionReference(payment.getTransactionReference())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
