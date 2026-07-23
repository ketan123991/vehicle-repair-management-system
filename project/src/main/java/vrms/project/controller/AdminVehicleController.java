package vrms.project.controller;



import vrms.project.ApiResponse.*;


import vrms.project.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * BASE URL : /api/v1/admin/vehicles
 * AUTH     : Bearer {token}  (ROLE_ADMIN only)
 *
 * Endpoints:
 *  GET /api/v1/admin/vehicles           → All registered vehicles (paginated)
 *  GET /api/v1/admin/vehicles/{id}      → Vehicle detail
 *  GET /api/v1/admin/vehicles/user/{userId} → Vehicles of a specific user
 */
@RestController
@RequestMapping("/api/v1/admin/vehicles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "A2. Admin – Vehicle Management", description = "View all registered vehicles")
@SecurityRequirement(name = "bearerAuth")
public class AdminVehicleController {

    private final VehicleService1 vehicleService;

    /* ── ALL VEHICLES ────────────────────────────────────────────────────── */
    @GetMapping
    @Operation(summary = "Get all registered vehicles (paginated)")
    public ResponseEntity<ApiResponse<Page<VehicleResponse>>> getAllVehicles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                ApiResponse.success(vehicleService.getAllVehicles(page, size)));
    }

    /* ── VEHICLE BY ID ───────────────────────────────────────────────────── */
    @GetMapping("/{vehicleId}")
    @Operation(summary = "Get vehicle detail by ID")
    public ResponseEntity<ApiResponse<VehicleResponse>> getVehicle(
            @PathVariable Long vehicleId) {
        return ResponseEntity.ok(
                ApiResponse.success(vehicleService.getVehicleByIdAdmin(vehicleId)));
    }

    /* ── VEHICLES BY USER ────────────────────────────────────────────────── */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get all vehicles of a specific customer")
    public ResponseEntity<ApiResponse<java.util.List<VehicleResponse>>> getVehiclesByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(
                ApiResponse.success(vehicleService.getMyVehicles(userId)));
    }
}