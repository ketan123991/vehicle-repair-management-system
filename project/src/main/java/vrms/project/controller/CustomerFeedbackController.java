package vrms.project.controller;


import vrms.project.Dto.*;
import vrms.project.Security.JwtSecurityUtils;

import vrms.project.service.FeedbackService;

import vrms.project.ApiResponse.*;



import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * BASE URL : /api/v1/customer/feedback
 * AUTH     : Bearer {token}  (ROLE_CUSTOMER)
 *
 * Endpoints:
 *  POST  /api/v1/customer/feedback        → Submit rating & review
 *  GET   /api/v1/customer/feedback        → My feedback list
 *  GET   /api/v1/customer/feedback/{id}   → Single feedback
 *  PUT   /api/v1/customer/feedback/{id}   → Update feedback
 */
@RestController
@RequestMapping("/api/v1/customer/feedback")
@RequiredArgsConstructor
@Tag(name = "5. Customer – Feedback", description = "Rate service, give review")
@SecurityRequirement(name = "bearerAuth")
public class CustomerFeedbackController {

    private final FeedbackService feedbackService;
    private final JwtSecurityUtils  securityUtils;

    /* ── SUBMIT FEEDBACK ─────────────────────────────────────────────────── */
    @PostMapping
    @Operation(summary = "Submit rating & review after service",
               description = "Body: bookingId, rating (1-5), review (optional). Booking must be COMPLETED.")
    public ResponseEntity<ApiResponse<FeedbackResponse>> submitFeedback(
            @Valid @RequestBody FeedbackRequest request) {
        Long userId = securityUtils.getCurrentUserId();
        FeedbackResponse response = feedbackService.submitFeedback(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Feedback submitted successfully", response));
    }

    /* ── MY FEEDBACK LIST ────────────────────────────────────────────────── */
    @GetMapping
    @Operation(summary = "Get all my feedback / reviews")
    public ResponseEntity<ApiResponse<Page<FeedbackResponse>>> getMyFeedback(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success(feedbackService.getMyFeedback(userId, page, size)));
    }

    /* ── SINGLE FEEDBACK ─────────────────────────────────────────────────── */
    @GetMapping("/{feedbackId}")
    @Operation(summary = "Get a specific feedback by ID")
    public ResponseEntity<ApiResponse<FeedbackResponse>> getFeedback(
            @PathVariable Long feedbackId) {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success(feedbackService.getMyFeedbackById(userId, feedbackId)));
    }

    /* ── UPDATE FEEDBACK ─────────────────────────────────────────────────── */
    @PutMapping("/{feedbackId}")
    @Operation(summary = "Update your existing feedback")
    public ResponseEntity<ApiResponse<FeedbackResponse>> updateFeedback(
            @PathVariable Long feedbackId,
            @Valid @RequestBody FeedbackRequest request) {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success("Feedback updated", feedbackService.updateFeedback(userId, feedbackId, request)));
    }
}