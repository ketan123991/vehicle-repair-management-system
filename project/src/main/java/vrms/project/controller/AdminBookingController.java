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
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * BASE URL : /api/v1/admin/bookings
 * AUTH     : Bearer {token}  (ROLE_ADMIN only)
 *
 * Endpoints:
 *  GET   /api/v1/admin/bookings                         → All bookings (filter by status)
 *  GET   /api/v1/admin/bookings/{id}                    → Booking detail
 *  PATCH /api/v1/admin/bookings/{id}/assign-mechanic    → Assign mechanic
 *  PATCH /api/v1/admin/bookings/{id}/status             → Update status
 *  GET   /api/v1/admin/bookings/mechanic/{mechanicId}   → Bookings by mechanic
 */
@RestController
@RequestMapping("/api/v1/admin/bookings")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "A3. Admin – Booking Management", description = "View all bookings, assign mechanic, update status")
@SecurityRequirement(name = "bearerAuth")
public class AdminBookingController {

    private final BookingService bookingService;

    /* ── ALL BOOKINGS ────────────────────────────────────────────────────── */
    @GetMapping
    @Operation(summary = "Get all bookings",
               description = "Optional filter: status=PENDING|CONFIRMED|IN_PROGRESS|COMPLETED|CANCELLED")
    public ResponseEntity<ApiResponse<Page<BookingResponse>>> getAllBookings(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                ApiResponse.success(bookingService.getAllBookings(status, page, size)));
    }

    /* ── BOOKING DETAIL ──────────────────────────────────────────────────── */
    @GetMapping("/{bookingId}")
    @Operation(summary = "Get booking detail by ID")
    public ResponseEntity<ApiResponse<BookingResponse>> getBooking(
            @PathVariable Long bookingId) {
        return ResponseEntity.ok(
                ApiResponse.success(bookingService.getBookingById(bookingId)));
    }

    /* ── ASSIGN MECHANIC ─────────────────────────────────────────────────── */
    @PatchMapping("/{bookingId}/assign-mechanic")
    @Operation(summary = "Assign mechanic to a booking",
               description = "Body: { \"mechanicId\": 1 }")
    public ResponseEntity<ApiResponse<BookingResponse>> assignMechanic(
            @PathVariable Long bookingId,
            @Valid @RequestBody AssignMechanicRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Mechanic assigned", bookingService.assignMechanic(bookingId, request)));
    }

    /* ── UPDATE STATUS ───────────────────────────────────────────────────── */
    @PatchMapping("/{bookingId}/status")
    @Operation(summary = "Update booking status",
               description = "Flow: PENDING → CONFIRMED → IN_PROGRESS → COMPLETED. Body: status, technicianNotes, finalCost")
    public ResponseEntity<ApiResponse<BookingResponse>> updateStatus(
            @PathVariable Long bookingId,
            @Valid @RequestBody UpdateBookingStatusRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Status updated", bookingService.updateBookingStatus(bookingId, request)));
    }

    /* ── BOOKINGS BY MECHANIC ────────────────────────────────────────────── */
    @GetMapping("/mechanic/{mechanicId}")
    @Operation(summary = "Get all bookings assigned to a mechanic")
    public ResponseEntity<ApiResponse<Page<BookingResponse>>> getBookingsByMechanic(
            @PathVariable Long mechanicId,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                ApiResponse.success(bookingService.getBookingsByMechanic(mechanicId, page, size)));
    }
}