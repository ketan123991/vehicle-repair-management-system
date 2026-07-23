package vrms.project.Dto;



import vrms.project.entity.ComplaintStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ComplaintResolveRequest {

    @NotNull(message = "Status is required")
    private ComplaintStatus status;   // IN_REVIEW, RESOLVED, CLOSED

    @NotBlank(message = "Response is required")
    private String adminResponse;
}
