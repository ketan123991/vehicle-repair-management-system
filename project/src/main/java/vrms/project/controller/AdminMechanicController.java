package vrms.project.controller;


import vrms.project.Dto.*;
import vrms.project.ApiResponse.*;

import vrms.project.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * BASE URL : /api/v1/admin/mechanics
 * AUTH     : Bearer {token}  (ROLE_ADMIN only)
 *
 * Endpoints:
 *  POST   /api/v1/admin/mechanics                      → Add mechanic
 *  GET    /api/v1/admin/mechanics                      → All mechanics (paginated)
 *  GET    /api/v1/admin/mechanics/available            → Available mechanics
 *  GET    /api/v1/admin/mechanics/{id}                 → Mechanic detail
 *  PUT    /api/v1/admin/mechanics/{id}                 → Update mechanic
 *  PATCH  /api/v1/admin/mechanics/{id}/toggle-availability → Toggle available/busy
 *  DELETE /api/v1/admin/mechanics/{id}                 → Remove mechanic (soft delete)
 */
@RestController
@RequestMapping("/api/v1/admin/mechanics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "A4. Admin – Mechanic Management", description = "Add, update, assign and remove mechanics")
@SecurityRequirement(name = "bearerAuth")
public class AdminMechanicController {

    private final MechanicService mechanicService;

    /* ── ADD MECHANIC ────────────────────────────────────────────────────── */
    @PostMapping
    @Operation(summary = "Add a new mechanic",
               description = "Body: fullName, email, password, phone, specialization, experienceYears, address")
    public ResponseEntity<ApiResponse<MechanicResponse>> addMechanic(
            @Valid @RequestBody MechanicRequest request) {
        MechanicResponse response = mechanicService.addMechanic(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Mechanic added", response));
    }

    /* ── ALL MECHANICS ───────────────────────────────────────────────────── */
    @GetMapping
    @Operation(summary = "Get all active mechanics (paginated)")
    public ResponseEntity<ApiResponse<Page<MechanicResponse>>> getAllMechanics(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                ApiResponse.success(mechanicService.getAllMechanics(page, size)));
    }

    /* ── AVAILABLE MECHANICS ─────────────────────────────────────────────── */
    @GetMapping("/available")
    @Operation(summary = "Get all available mechanics (not busy)")
    public ResponseEntity<ApiResponse<List<MechanicResponse>>> getAvailableMechanics() {
        return ResponseEntity.ok(
                ApiResponse.success(mechanicService.getAvailableMechanics()));
    }

    /* ── MECHANIC DETAIL ─────────────────────────────────────────────────── */
    @GetMapping("/{mechanicId}")
    @Operation(summary = "Get mechanic detail by ID")
    public ResponseEntity<ApiResponse<MechanicResponse>> getMechanic(
            @PathVariable Long mechanicId) {
        return ResponseEntity.ok(
                ApiResponse.success(mechanicService.getMechanicById(mechanicId)));
    }

    /* ── UPDATE MECHANIC ─────────────────────────────────────────────────── */
    @PutMapping("/{mechanicId}")
    @Operation(summary = "Update mechanic info")
    public ResponseEntity<ApiResponse<MechanicResponse>> updateMechanic(
            @PathVariable Long mechanicId,
            @Valid @RequestBody MechanicRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Mechanic updated", mechanicService.updateMechanic(mechanicId, request)));
    }

    /* ── TOGGLE AVAILABILITY ─────────────────────────────────────────────── */
    @PatchMapping("/{mechanicId}/toggle-availability")
    @Operation(summary = "Toggle mechanic availability",
               description = "Query param: available=true|false")
    public ResponseEntity<ApiResponse<Void>> toggleAvailability(
            @PathVariable Long mechanicId,
            @RequestParam boolean available) {
        mechanicService.toggleAvailability(mechanicId, available);
        return ResponseEntity.ok(
                ApiResponse.success("Availability updated to: " + available, null));
    }

    /* ── REMOVE MECHANIC ─────────────────────────────────────────────────── */
    @DeleteMapping("/{mechanicId}")
    @Operation(summary = "Remove mechanic (soft delete – marks inactive)")
    public ResponseEntity<ApiResponse<Void>> removeMechanic(
            @PathVariable Long mechanicId) {
        mechanicService.removeMechanic(mechanicId);
        return ResponseEntity.ok(ApiResponse.success("Mechanic removed", null));
    }
}