package vrms.project.Dto;



import vrms.project.entity.VehicleType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ServiceTypeRequest {

    @NotBlank(message = "Service name is required")
    @Size(max = 100)
    private String name;

    private String description;

    @NotNull(message = "Estimated cost is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Cost must be greater than 0")
    private BigDecimal estimatedCost;

    @NotNull(message = "Estimated duration is required")
    @Min(value = 15, message = "Minimum 15 minutes")
    private Integer estimatedDurationMinutes;

    /** null = applicable to ALL vehicle types */
    private VehicleType applicableVehicleType;
}
