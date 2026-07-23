package vrms.project.ApiResponse;



import vrms.project.entity.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponse {
    private Long id;
    private Long userId;
    private String ownerName;
    private String make;
    private String model;
    private Integer year;
    private String registrationNumber;
    private VehicleType vehicleType;
    private String color;
    private String fuelType;
    private Integer currentMileage;
    private boolean active;
    private LocalDateTime createdAt;
}
