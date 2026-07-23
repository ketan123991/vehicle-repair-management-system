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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * BASE URL : /api/v1/customer/vehicles
 * AUTH     : Bearer {token}  (ROLE_CUSTOMER)
 *
 * Endpoints:
 *  POST   /api/v1/customer/vehicles          → Add vehicle
 *  GET    /api/v1/customer/vehicles          → List my vehicles
 *  GET    /api/v1/customer/vehicles/{id}     → Get single vehicle
 *  PUT    /api/v1/customer/vehicles/{id}     → Update vehicle
 *  DELETE /api/v1/customer/vehicles/{id}     → Remove vehicle (soft delete)
 */
@RestController
@RequestMapping("/api/v1/customer/vehicles")
@RequiredArgsConstructor
@Tag(name = "2. Customer – Vehicles", description = "Manage multiple vehicles (car / bike etc.)")
@SecurityRequirement(name = "bearerAuth")
public class VehicleController {

    private final VehicleService1 vehicleService;
    private final JwtSecurityUtils  securityUtils;

    /* ── ADD VEHICLE ─────────────────────────────────────────────────────── */
    @PostMapping
    @Operation(summary = "Add a new vehicle",
               description = "Body: make, model, year, registrationNumber, vehicleType (CAR/BIKE/SUV…), color, fuelType, currentMileage")
    public ResponseEntity<ApiResponse<VehicleResponse>> addVehicle(
            @Valid @RequestBody VehicleRequest request) {
        Long userId = securityUtils.getCurrentUserId();
        VehicleResponse response = vehicleService.addVehicle(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Vehicle added", response));
    }

    /* ── GET ALL MY VEHICLES ─────────────────────────────────────────────── */
    @GetMapping
    @Operation(summary = "Get all my vehicles")
    public ResponseEntity<ApiResponse<List<VehicleResponse>>> getMyVehicles() {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success(vehicleService.getMyVehicles(userId)));
    }

    /* ── GET SINGLE VEHICLE ──────────────────────────────────────────────── */
    @GetMapping("/{vehicleId}")
    @Operation(summary = "Get a specific vehicle by ID")
    public ResponseEntity<ApiResponse<VehicleResponse>> getVehicle(
            @PathVariable Long vehicleId) {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success(vehicleService.getVehicleById(userId, vehicleId)));
    }

    /* ── UPDATE VEHICLE ──────────────────────────────────────────────────── */
    @PutMapping("/{vehicleId}")
    @Operation(summary = "Update vehicle details")
    public ResponseEntity<ApiResponse<VehicleResponse>> updateVehicle(
            @PathVariable Long vehicleId,
            @Valid @RequestBody VehicleRequest request) {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success("Vehicle updated", vehicleService.updateVehicle(userId, vehicleId, request)));
    }

    /* ── DELETE VEHICLE ──────────────────────────────────────────────────── */
    @DeleteMapping("/{vehicleId}")
    @Operation(summary = "Remove a vehicle (soft delete)")
    public ResponseEntity<ApiResponse<Void>> deleteVehicle(
            @PathVariable Long vehicleId) {
        Long userId = securityUtils.getCurrentUserId();
        vehicleService.deleteVehicle(userId, vehicleId);
        return ResponseEntity.ok(ApiResponse.success("Vehicle removed", null));
    }
}
