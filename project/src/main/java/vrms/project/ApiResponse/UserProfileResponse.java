package vrms.project.ApiResponse;

import vrms.project.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String profileImageUrl;
    private Role role;
    private boolean active;
    private boolean emailVerified;
    private LocalDateTime createdAt;
    private int totalVehicles;
    private int totalBookings;
}
