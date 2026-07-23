package vrms.project.controller;



import  vrms.project.ApiResponse.*;

import vrms.project.service.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * BASE URL : /api/v1/admin/users
 * AUTH     : Bearer {token}  (ROLE_ADMIN only)
 *
 * Endpoints:
 *  GET    /api/v1/admin/users              → All customers (paginated)
 *  GET    /api/v1/admin/users/{id}         → Customer detail
 *  PATCH  /api/v1/admin/users/{id}/block   → Block user
 *  PATCH  /api/v1/admin/users/{id}/unblock → Unblock user
 *  DELETE /api/v1/admin/users/{id}         → Delete user
 */
@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "A1. Admin – User Management", description = "View, block, delete customers")
@SecurityRequirement(name = "bearerAuth")
public class AdminUserController {

    private final AdminUserService adminUserService;

    /* ── ALL CUSTOMERS ───────────────────────────────────────────────────── */
    @GetMapping
    @Operation(summary = "Get all customers (paginated)",
               description = "Query params: page (default 0), size (default 10)")
    public ResponseEntity<ApiResponse<Page<UserProfileResponse>>> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                ApiResponse.success(adminUserService.getAllCustomers(page, size)));
    }

    /* ── CUSTOMER DETAIL ─────────────────────────────────────────────────── */
    @GetMapping("/{userId}")
    @Operation(summary = "Get customer detail by ID")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCustomer(
            @PathVariable Long userId) {
        return ResponseEntity.ok(
                ApiResponse.success(adminUserService.getCustomerById(userId)));
    }

    /* ── BLOCK USER ──────────────────────────────────────────────────────── */
    @PatchMapping("/{userId}/block")
    @Operation(summary = "Block a customer account")
    public ResponseEntity<ApiResponse<Void>> blockUser(@PathVariable Long userId) {
        adminUserService.blockUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User blocked successfully", null));
    }

    /* ── UNBLOCK USER ────────────────────────────────────────────────────── */
    @PatchMapping("/{userId}/unblock")
    @Operation(summary = "Unblock a customer account")
    public ResponseEntity<ApiResponse<Void>> unblockUser(@PathVariable Long userId) {
        adminUserService.unblockUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User unblocked successfully", null));
    }

    /* ── DELETE USER ─────────────────────────────────────────────────────── */
    @DeleteMapping("/{userId}")
    @Operation(summary = "Permanently delete a customer",
               description = "Warning: This will delete all associated data (vehicles, bookings, etc.)")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long userId) {
        adminUserService.deleteUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User deleted", null));
    }
}
