package vrms.project.controller;



import vrms.project.Dto.*;
import vrms.project.Security.JwtSecurityUtils;

import vrms.project.service.*;
import vrms.project.ApiResponse.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * BASE URL : /api/v1/customer/payments
 * AUTH     : Bearer {token}  (ROLE_CUSTOMER)
 *
 * Endpoints:
 *  POST  /api/v1/customer/payments               → Make payment for a booking
 *  GET   /api/v1/customer/payments               → My payment history
 *  GET   /api/v1/customer/payments/{bookingId}   → Payment for a specific booking
 */
@RestController
@RequestMapping("/api/v1/customer/payments")
@RequiredArgsConstructor
@Tag(name = "4. Customer – Payments", description = "Make payment and view payment history")
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {

    private final PaymentService paymentService;
    private final JwtSecurityUtils  securityUtils;

    /* ── MAKE PAYMENT ────────────────────────────────────────────────────── */
    @PostMapping
    @Operation(summary = "Make payment for a completed booking",
               description = "Body: bookingId, paymentMethod (CASH/UPI/CREDIT_CARD/DEBIT_CARD/NET_BANKING/WALLET), paymentGatewayRef")
    public ResponseEntity<ApiResponse<PaymentResponse>> makePayment(
            @Valid @RequestBody PaymentRequest request) {
        Long userId = securityUtils.getCurrentUserId();
        PaymentResponse response = paymentService.makePayment(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment successful", response));
    }

    /* ── PAYMENT HISTORY ─────────────────────────────────────────────────── */
    @GetMapping
    @Operation(summary = "Get all payment history")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentHistory() {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success(paymentService.getMyPayments(userId)));
    }

    /* ── PAYMENT BY BOOKING ──────────────────────────────────────────────── */
    @GetMapping("/{bookingId}")
    @Operation(summary = "Get payment details for a specific booking")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByBooking(
            @PathVariable Long bookingId) {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success(paymentService.getPaymentByBooking(userId, bookingId)));
    }
}
