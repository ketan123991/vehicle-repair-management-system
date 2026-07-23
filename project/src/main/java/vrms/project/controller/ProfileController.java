package vrms.project.controller;



import vrms.project.service.*;
import vrms.project.ApiResponse.*;
import vrms.project.Security.*;
import vrms.project.Dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * BASE URL : /api/v1/customer/profile
 * AUTH     : Bearer {token}  (ROLE_CUSTOMER)
 *
 * Endpoints:
 *  GET    /api/v1/customer/profile          → Get my profile
 *  PUT    /api/v1/customer/profile          → Update name / phone / address
 *  PUT    /api/v1/customer/profile/password → Change password
 */
@RestController
@RequestMapping("/api/v1/customer/profile")
@RequiredArgsConstructor
@Tag(name = "1. Customer – Profile", description = "View and update customer profile")
@SecurityRequirement(name = "bearerAuth")
public class ProfileController {

    private final ProfileService profileService;
    private final JwtSecurityUtils  securityUtils;

    /* ── GET MY PROFILE ──────────────────────────────────────────────────── */
    @GetMapping
    @Operation(summary = "Get my profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile() {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success(profileService.getProfile(userId)));
    }

    /* ── UPDATE PROFILE ──────────────────────────────────────────────────── */
    @PutMapping
    @Operation(summary = "Update name / phone / address")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request) {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success("Profile updated", profileService.updateProfile(userId, request)));
    }

    /* ── CHANGE PASSWORD ─────────────────────────────────────────────────── */
    @PutMapping("/password")
    @Operation(summary = "Change password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) {
        Long userId = securityUtils.getCurrentUserId();
        profileService.changePassword(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));
    }
}
