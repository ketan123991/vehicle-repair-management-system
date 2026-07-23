package vrms.project.controller;



import vrms.project.Dto.*;
import vrms.project.ApiResponse.*;

import vrms.project.entity.*;

import vrms.project.service.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * BASE URL : /api/v1/admin/services
 * AUTH     : Bearer {token}  (ROLE_ADMIN only)
 *
 * Endpoints:
 *  POST   /api/v1/admin/services                     → Create service type
 *  GET    /api/v1/admin/services                     → All services
 *  GET    /api/v1/admin/services/{id}                → Service detail
 *  PUT    /api/v1/admin/services/{id}                → Update service + pricing
 *  PATCH  /api/v1/admin/services/{id}/toggle-active  → Enable / disable
 *  DELETE /api/v1/admin/services/{id}                → Delete service
 *
 * Public (no auth):
 *  GET    /api/v1/services/public                    → Active services (for customers)
 *  GET    /api/v1/services/public?vehicleType=CAR    → Filter by vehicle type
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "A5. Admin – Service Management", description = "Add service types, set pricing & duration")
@SecurityRequirement(name = "bearerAuth")
public class AdminServiceTypeController {

    private final ServiceTypeService serviceTypeService;

    /* ══════════════════════════ PUBLIC ENDPOINTS ═══════════════════════════ */

    @GetMapping("/api/v1/services/public")
    @Operation(summary = "Public: Get all active services (optionally filter by vehicleType)",
               description = "No auth needed. Query param: vehicleType (CAR, BIKE, SUV, TRUCK, VAN, SCOOTER)")
    public ResponseEntity<ApiResponse<List<ServiceTypeResponse>>> getPublicServices(
            @RequestParam(required = false) VehicleType vehicleType) {
        List<ServiceTypeResponse> services = vehicleType != null
                ? serviceTypeService.getServicesForVehicleType(vehicleType)
                : serviceTypeService.getAllServices();
        return ResponseEntity.ok(ApiResponse.success("Available services", services));
    }

    /* ══════════════════════════ ADMIN ENDPOINTS ════════════════════════════ */

    @PostMapping("/api/v1/admin/services")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create new service type",
               description = "Body: name, description, estimatedCost, estimatedDurationMinutes, applicableVehicleType (null=all)")
    public ResponseEntity<ApiResponse<ServiceTypeResponse>> createService(
            @Valid @RequestBody ServiceTypeRequest request) {
        ServiceTypeResponse response = serviceTypeService.createService(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Service created", response));
    }

    @GetMapping("/api/v1/admin/services")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get ALL services (including inactive)")
    public ResponseEntity<ApiResponse<List<ServiceTypeResponse>>> getAllServices() {
        return ResponseEntity.ok(
                ApiResponse.success(serviceTypeService.getAllServices()));
    }

    @GetMapping("/api/v1/admin/services/{serviceId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get service detail by ID")
    public ResponseEntity<ApiResponse<ServiceTypeResponse>> getService(
            @PathVariable Long serviceId) {
        return ResponseEntity.ok(
                ApiResponse.success(serviceTypeService.getServiceById(serviceId)));
    }

    @PutMapping("/api/v1/admin/services/{serviceId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update service name, description, pricing, duration")
    public ResponseEntity<ApiResponse<ServiceTypeResponse>> updateService(
            @PathVariable Long serviceId,
            @Valid @RequestBody ServiceTypeRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Service updated", serviceTypeService.updateService(serviceId, request)));
    }

    @PatchMapping("/api/v1/admin/services/{serviceId}/toggle-active")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Enable or disable a service",
               description = "Query param: active=true|false")
    public ResponseEntity<ApiResponse<Void>> toggleActive(
            @PathVariable Long serviceId,
            @RequestParam boolean active) {
        serviceTypeService.toggleServiceActive(serviceId, active);
        return ResponseEntity.ok(
                ApiResponse.success("Service " + (active ? "enabled" : "disabled"), null));
    }

    @DeleteMapping("/api/v1/admin/services/{serviceId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Permanently delete a service type")
    public ResponseEntity<ApiResponse<Void>> deleteService(@PathVariable Long serviceId) {
        serviceTypeService.deleteService(serviceId);
        return ResponseEntity.ok(ApiResponse.success("Service deleted", null));
    }
}