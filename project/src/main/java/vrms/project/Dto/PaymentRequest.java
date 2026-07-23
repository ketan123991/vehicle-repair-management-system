package vrms.project.Dto;



import vrms.project.entity.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentRequest {

    @NotNull(message = "Booking ID is required")
    private Long bookingId;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    private String paymentGatewayRef;   // From frontend payment gateway
}
