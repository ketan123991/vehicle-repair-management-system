package vrms.project.controller;



import vrms.project.Dto.*;
import vrms.project.ApiResponse.*;

import vrms.project.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * BASE URL : /api/v1/admin/notifications
 * AUTH     : Bearer {token}  (ROLE_ADMIN only)
 *
 * Endpoints:
 *  POST /api/v1/admin/notifications/broadcast → Send notification to specific users or ALL customers
 */
@RestController
@RequestMapping("/api/v1/admin/notifications")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "A8. Admin – Notification Control", description = "Broadcast notifications to users")
@SecurityRequirement(name = "bearerAuth")
public class AdminNotificationController {

    private final NotificationService notificationService;

    /* ── BROADCAST ───────────────────────────────────────────────────────── */
    @PostMapping("/broadcast")
    @Operation(summary = "Broadcast notification to customers",
               description = "Body: userIds (null = all customers), title, message, type " +
                             "(BOOKING_CONFIRMED | SERVICE_COMPLETED | PAYMENT_SUCCESS | GENERAL), referenceId (optional)")
    public ResponseEntity<ApiResponse<Void>> broadcast(
            @Valid @RequestBody BroadcastNotificationRequest request) {
        notificationService.broadcast(request);
        return ResponseEntity.ok(
                ApiResponse.success("Notification broadcast successfully", null));
    }
}