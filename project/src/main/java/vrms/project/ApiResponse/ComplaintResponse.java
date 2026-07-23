package vrms.project.ApiResponse;



import vrms.project.entity.ComplaintStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintResponse {
    private Long id;
    private Long userId;
    private String customerName;
    private String customerEmail;
    private Long bookingId;
    private String bookingNumber;
    private String subject;
    private String description;
    private ComplaintStatus status;
    private String adminResponse;
    private String resolvedByName;
    private LocalDateTime resolvedAt;
    private LocalDateTime createdAt;
}