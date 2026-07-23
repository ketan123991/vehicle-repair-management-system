package vrms.project.Dto;



import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignMechanicRequest {

    @NotNull(message = "Mechanic ID is required")
    private Long mechanicId;
}