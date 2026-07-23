package vrms.project.Dto;


import vrms.project.entity.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class BroadcastNotificationRequest {

    /** If null → send to ALL active customers */
    private List<Long> userIds;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Message is required")
    private String message;

    @NotNull(message = "Type is required")
    private NotificationType type;

    private Long referenceId;       // optional booking/payment id for deep link
}
