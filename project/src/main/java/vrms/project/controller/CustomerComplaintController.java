 package vrms.project.controller;


import vrms.project.ApiResponse.*;
import vrms.project.Security.*;
import vrms.project.service.ComplaintService;
import  vrms.project.Dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * BASE URL : /api/v1/customer/complaints
 * AUTH     : Bearer {token}  (ROLE_CUSTOMER)
 *
 * Endpoints:
 *  POST  /api/v1/customer/complaints        → Raise a complaint
 *  GET   /api/v1/customer/complaints        → My complaints list
 *  GET   /api/v1/customer/complaints/{id}   → Single complaint with admin response
 */
@RestController
@RequestMapping("/api/v1/customer/complaints")
@RequiredArgsConstructor
@Tag(name = "7. Customer – Complaints", description = "Raise and track complaints")
@SecurityRequirement(name = "bearerAuth")
public class CustomerComplaintController {

    private final ComplaintService complaintService;
    private final JwtSecurityUtils    securityUtils;

    /* ── RAISE COMPLAINT ─────────────────────────────────────────────────── */
    @PostMapping
    @Operation(summary = "Raise a complaint",
               description = "Body: bookingId (optional), subject, description")
    public ResponseEntity<ApiResponse<ComplaintResponse>> raiseComplaint(
            @Valid @RequestBody ComplaintRequest request) {
        Long userId = securityUtils.getCurrentUserId();
        ComplaintResponse response = complaintService.raiseComplaint(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Complaint submitted", response));
    }

    /* ── MY COMPLAINTS ───────────────────────────────────────────────────── */
    @GetMapping
    @Operation(summary = "Get all my complaints")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> getMyComplaints() {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success(complaintService.getMyComplaints(userId)));
    }

    /* ── SINGLE COMPLAINT ────────────────────────────────────────────────── */
    @GetMapping("/{complaintId}")
    @Operation(summary = "Get complaint details (includes admin response if resolved)")
    public ResponseEntity<ApiResponse<ComplaintResponse>> getComplaint(
            @PathVariable Long complaintId) {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success(complaintService.getMyComplaintById(userId, complaintId)));
    }
}