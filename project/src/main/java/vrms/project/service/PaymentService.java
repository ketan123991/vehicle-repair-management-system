package vrms.project.service;


import vrms.project.ApiResponse.*;
import vrms.project.Dto.*;

import java.util.List;

public interface PaymentService {
    PaymentResponse makePayment(Long userId, PaymentRequest request);
    PaymentResponse getPaymentByBooking(Long userId, Long bookingId);
    List<PaymentResponse> getMyPayments(Long userId);

    // Admin
    List<PaymentResponse> getAllPayments();
    PaymentResponse getPaymentById(Long paymentId);
}