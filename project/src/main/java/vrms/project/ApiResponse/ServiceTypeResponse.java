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
public class ServiceTypeResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal estimatedCost;
    private Integer estimatedDurationMinutes;
    private VehicleType applicableVehicleType;
    private boolean active;
    private Double averageRating;
    private LocalDateTime createdAt;
}
