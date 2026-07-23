package vrms.project.ApiResponse;



import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MechanicResponse {
     private String accessToken;
    @Builder.Default
    private String tokenType = "Bearer";
    private Long id;
    private String fullName;
    private String email;
    private String password;
    private String phone;
    private String specialization;
    private Integer experienceYears;
    private String address;
    private boolean available;
    private boolean active;
    private int totalAssignedJobs;
    private LocalDateTime createdAt;
}
