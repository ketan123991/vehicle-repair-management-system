package vrms.project.Dto;

import vrms.project.entity.BookingStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateBookingStatusRequest {

    @NotNull(message = "Status is required")
    private BookingStatus status;

    private String technicianNotes;

    /** Final cost set by admin when marking COMPLETED */
    private java.math.BigDecimal finalCost;
}