package vrms.project.ApiResponse;



import vrms.project.entity.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {
    private Long id;
    private String bookingNumber;

    // Customer info (for admin view)
    private Long userId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;

    // Vehicle info
    private Long vehicleId;
    private String vehicleMake;
    private String vehicleModel;
    private String registrationNumber;

    // Service info
    private Long serviceTypeId;
    private String serviceName;
    private Integer estimatedDurationMinutes;

    // Mechanic info (null until assigned)
    private Long mechanicId;
    private String mechanicName;
    private String mechanicPhone;

    // Booking details
    private LocalDate bookingDate;
    private LocalTime bookingTime;
    private BookingStatus status;
    private BigDecimal estimatedCost;
    private BigDecimal finalCost;
    private String pickupAddress;
    private String customerNotes;
    private String technicianNotes;

    // Timestamps
    private LocalDateTime serviceStartedAt;
    private LocalDateTime serviceCompletedAt;
    private LocalDateTime createdAt;

    // Payment info
    private PaymentResponse payment;
}
