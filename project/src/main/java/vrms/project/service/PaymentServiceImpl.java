package vrms.project.service;


import vrms.project.ApiResponse.*;
import vrms.project.Dto.*;
import vrms.project.entity.*;
import vrms.project.respo.*;
import vrms.project.Exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public PaymentResponse makePayment(Long userId, PaymentRequest request) {
        Booking booking = bookingRepository.findByIdAndUserId(request.getBookingId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new BadRequestException("Payment is only allowed for COMPLETED bookings. " +
                    "Current status: " + booking.getStatus());
        }

        if (paymentRepository.findByBookingId(booking.getId())
                .filter(p -> p.getStatus() == PaymentStatus.PAID).isPresent()) {
            throw new BadRequestException("Payment already completed for this booking");
        }

        BigDecimal amount = booking.getFinalCost() != null
                ? booking.getFinalCost()
                : booking.getEstimatedCost();

        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Payment payment = Payment.builder()
                .transactionId(transactionId)
                .booking(booking)
                .amount(amount)
                .status(PaymentStatus.PAID)
                .paymentMethod(request.getPaymentMethod())
                .paymentGatewayRef(request.getPaymentGatewayRef())
                .paidAt(LocalDateTime.now())
                .build();

        paymentRepository.save(payment);

        notificationService.createNotification(
                booking.getUser(),
                "Payment Successful",
                "Payment of ₹" + amount + " received for booking " + booking.getBookingNumber() +
                ". Transaction ID: " + transactionId,
                NotificationType.PAYMENT_SUCCESS,
                booking.getId()
        );

        return toResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByBooking(Long userId, Long bookingId) {
        Booking booking = bookingRepository.findByIdAndUserId(bookingId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        Payment payment = paymentRepository.findByBookingId(booking.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No payment found for this booking"));

        return toResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getMyPayments(Long userId) {
        return paymentRepository.findByBookingUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));
        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment p) {
        return PaymentResponse.builder()
                .id(p.getId())
                .transactionId(p.getTransactionId())
                .bookingId(p.getBooking().getId())
                .bookingNumber(p.getBooking().getBookingNumber())
                .amount(p.getAmount())
                .status(p.getStatus())
                .paymentMethod(p.getPaymentMethod())
                .paymentGatewayRef(p.getPaymentGatewayRef())
                .paidAt(p.getPaidAt())
                .remarks(p.getRemarks())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
