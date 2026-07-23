package vrms.project.controller;



import vrms.project.entity.*;

import vrms.project.service.*;
import vrms.project.ApiResponse.*;
import vrms.project.Security.*;
import vrms.project.Dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * BASE URL : /api/v1/customer/bookings
 * AUTH     : Bearer {token}  (ROLE_CUSTOMER)
 *
 * Endpoints:
 *  GET    /api/v1/customer/bookings/estimate              → Estimated cost & time by vehicle type
 *  POST   /api/v1/customer/bookings                       → Create booking
 *  GET    /api/v1/customer/bookings                       → All my bookings (paginated)
 *  GET    /api/v1/customer/bookings/history               → Service history (COMPLETED only)
 *  GET    /api/v1/customer/bookings/{id}                  → Single booking detail
 *  PATCH  /api/v1/customer/bookings/{id}/cancel           → Cancel booking
 */
@RestController
@RequestMapping("/api/v1/customer/bookings")
@RequiredArgsConstructor
@Tag(name = "3. Customer – Bookings", description = "Create bookings, view history, cancel")
@SecurityRequirement(name = "bearerAuth")
public class BookingController {

    private final BookingService    bookingService;
    private final ServiceTypeService serviceTypeService;
    private final JwtSecurityUtils     securityUtils;

    /* ── ESTIMATED COST & TIME ───────────────────────────────────────────── */
    @GetMapping("/estimate")
    @Operation(summary = "Get estimated cost & time before booking",
               description = "Query param: vehicleType (CAR, BIKE, SUV, TRUCK…)  – leave blank for all services")
    public ResponseEntity<ApiResponse<List<ServiceTypeResponse>>> getEstimate(
            @RequestParam(required = false) VehicleType vehicleType) {

        List<ServiceTypeResponse> services = vehicleType != null
                ? serviceTypeService.getServicesForVehicleType(vehicleType)
                : serviceTypeService.getAllServices();
        return ResponseEntity.ok(ApiResponse.success("Available services with estimated cost & time", services));
    }

    /* ── CREATE BOOKING ──────────────────────────────────────────────────── */
    @PostMapping
    @Operation(summary = "Create a new booking",
               description = "Body: vehicleId, serviceTypeId, bookingDate (YYYY-MM-DD), bookingTime (HH:MM), pickupAddress, customerNotes")
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @Valid @RequestBody BookingRequest request) {
        Long userId = securityUtils.getCurrentUserId();
        BookingResponse response = bookingService.createBooking(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Booking created successfully", response));
    }

    /* ── GET ALL MY BOOKINGS ─────────────────────────────────────────────── */
    @GetMapping
    @Operation(summary = "Get all my bookings (paginated)")
    public ResponseEntity<ApiResponse<Page<BookingResponse>>> getMyBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success(bookingService.getMyBookings(userId, page, size)));
    }

    /* ── SERVICE HISTORY (COMPLETED) ─────────────────────────────────────── */
    @GetMapping("/history")
    @Operation(summary = "Get service history – completed bookings only")
    public ResponseEntity<ApiResponse<Page<BookingResponse>>> getServiceHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success(bookingService.getMyServiceHistory(userId, page, size)));
    }

    /* ── SINGLE BOOKING ──────────────────────────────────────────────────── */
    @GetMapping("/{bookingId}")
    @Operation(summary = "Get booking detail by ID (with tracking status)")
    public ResponseEntity<ApiResponse<BookingResponse>> getBooking(
            @PathVariable Long bookingId) {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success(bookingService.getMyBookingById(userId, bookingId)));
    }

    /* ── CANCEL BOOKING ──────────────────────────────────────────────────── */
    @PatchMapping("/{bookingId}/cancel")
    @Operation(summary = "Cancel a booking (only PENDING or CONFIRMED)")
    public ResponseEntity<ApiResponse<Void>> cancelBooking(
            @PathVariable Long bookingId) {
        Long userId = securityUtils.getCurrentUserId();
        bookingService.cancelBooking(userId, bookingId);
        return ResponseEntity.ok(ApiResponse.success("Booking cancelled", null));
    }
}
