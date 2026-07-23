package vrms.project.controller;



import vrms.project.ApiResponse.*;
import vrms.project.Dto.*;
import vrms.project.entity.*;

import vrms.project.service.*;
import vrms.project.Security.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * BASE URL : /api/v1/admin/complaints
 * AUTH     : Bearer {token}  (ROLE_ADMIN only)
 *
 * Endpoints:
 *  GET   /api/v1/admin/complaints               → All complaints (filter by status)
 *  GET   /api/v1/admin/complaints/{id}          → Complaint detail
 *  PATCH /api/v1/admin/complaints/{id}/resolve  → Respond and resolve/close complaint
 */
@RestController
@RequestMapping("/api/v1/admin/complaints")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "A9. Admin – Complaint Handling", description = "View and resolve customer complaints")
@SecurityRequirement(name = "bearerAuth")
public class AdminComplaintController {

    private final ComplaintService complaintService;
    private final JwtSecurityUtils    securityUtils;

    /* ── ALL COMPLAINTS ──────────────────────────────────────────────────── */
    @GetMapping
    @Operation(summary = "Get all complaints",
               description = "Optional filter: status=OPEN|IN_REVIEW|RESOLVED|CLOSED")
    public ResponseEntity<ApiResponse<Page<ComplaintResponse>>> getAllComplaints(
            @RequestParam(required = false) ComplaintStatus status,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                ApiResponse.success(complaintService.getAllComplaints(status, page, size)));
    }

    /* ── COMPLAINT DETAIL ────────────────────────────────────────────────── */
    @GetMapping("/{complaintId}")
    @Operation(summary = "Get complaint detail by ID")
    public ResponseEntity<ApiResponse<ComplaintResponse>> getComplaint(
            @PathVariable Long complaintId) {
        return ResponseEntity.ok(
                ApiResponse.success(complaintService.getComplaintById(complaintId)));
    }

    /* ── RESOLVE COMPLAINT ───────────────────────────────────────────────── */
    @PatchMapping("/{complaintId}/resolve")
    @Operation(summary = "Respond to and resolve/close a complaint",
               description = "Body: status (IN_REVIEW|RESOLVED|CLOSED), adminResponse (required)")
    public ResponseEntity<ApiResponse<ComplaintResponse>> resolveComplaint(
            @PathVariable Long complaintId,
            @Valid @RequestBody ComplaintResolveRequest request) {
        Long adminId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success("Complaint updated",
                        complaintService.resolveComplaint(complaintId, adminId, request)));
    }
}