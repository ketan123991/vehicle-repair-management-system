package vrms.project.controller;



import vrms.project.ApiResponse.*;
import vrms.project.Security.*;
import vrms.project.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * BASE URL : /api/v1/customer/notifications
 * AUTH     : Bearer {token}  (ROLE_CUSTOMER)
 *
 * Endpoints:
 *  GET   /api/v1/customer/notifications             → My notifications (paginated)
 *  GET   /api/v1/customer/notifications/unread-count → Unread badge count
 *  PATCH /api/v1/customer/notifications/{id}/read   → Mark single as read
 *  PATCH /api/v1/customer/notifications/read-all    → Mark all as read
 */
@RestController
@RequestMapping("/api/v1/customer/notifications")
@RequiredArgsConstructor
@Tag(name = "6. Customer – Notifications", description = "Booking confirmed, service completed, payment success alerts")
@SecurityRequirement(name = "bearerAuth")
public class CustomerNotificationController {

    private final NotificationService notificationService;
    private final JwtSecurityUtils   securityUtils;

    /* ── GET ALL NOTIFICATIONS ───────────────────────────────────────────── */
    @GetMapping
    @Operation(summary = "Get my notifications (paginated)")
    public ResponseEntity<ApiResponse<Page<NotificationResponse>>> getNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success(notificationService.getMyNotifications(userId, page, size)));
    }

    /* ── UNREAD COUNT ────────────────────────────────────────────────────── */
    @GetMapping("/unread-count")
    @Operation(summary = "Get unread notification count (for badge)")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount() {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success(notificationService.getUnreadCount(userId)));
    }

    /* ── MARK SINGLE AS READ ─────────────────────────────────────────────── */
    @PatchMapping("/{notificationId}/read")
    @Operation(summary = "Mark a single notification as read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(
            @PathVariable Long notificationId) {
        Long userId = securityUtils.getCurrentUserId();
        notificationService.markAsRead(notificationId, userId);
        return ResponseEntity.ok(ApiResponse.success("Marked as read", null));
    }

    /* ── MARK ALL AS READ ────────────────────────────────────────────────── */
    @PatchMapping("/read-all")
    @Operation(summary = "Mark all notifications as read")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead() {
        Long userId = securityUtils.getCurrentUserId();
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok(ApiResponse.success("All marked as read", null));
    }
}