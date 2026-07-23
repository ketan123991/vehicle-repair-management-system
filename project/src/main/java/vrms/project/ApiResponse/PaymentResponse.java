package vrms.project.ApiResponse;



import vrms.project.entity.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private Long id;
    private String transactionId;
    private Long bookingId;
    private String bookingNumber;
    private BigDecimal amount;
    private PaymentStatus status;
    private PaymentMethod paymentMethod;
    private String paymentGatewayRef;
    private LocalDateTime paidAt;
    private String remarks;
    private LocalDateTime createdAt;
}