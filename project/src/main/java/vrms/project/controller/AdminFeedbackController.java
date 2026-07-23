package vrms.project.controller;






import vrms.project.service.*;
import vrms.project.ApiResponse.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * BASE URL : /api/v1/admin/feedback
 * AUTH     : Bearer {token}  (ROLE_ADMIN only)
 *
 * Endpoints:
 *  GET    /api/v1/admin/feedback                    → All feedback (paginated)
 *  GET    /api/v1/admin/feedback/{id}               → Single feedback
 *  PATCH  /api/v1/admin/feedback/{id}/toggle-visible → Show/hide a review
 */
@RestController
@RequestMapping("/api/v1/admin/feedback")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "A10. Admin – Feedback & Ratings", description = "View all customer reviews and ratings")
@SecurityRequirement(name = "bearerAuth")
public class AdminFeedbackController {

    private final FeedbackService feedbackService;

    /* ── ALL FEEDBACK ────────────────────────────────────────────────────── */
    @GetMapping
    @Operation(summary = "Get all customer feedback (paginated)",
               description = "Sorted newest first. Query params: page, size")
    public ResponseEntity<ApiResponse<Page<FeedbackResponse>>> getAllFeedback(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                ApiResponse.success(feedbackService.getAllFeedback(page, size)));
    }

    /* ── SINGLE FEEDBACK ─────────────────────────────────────────────────── */
    @GetMapping("/{feedbackId}")
    @Operation(summary = "Get feedback detail by ID")
    public ResponseEntity<ApiResponse<FeedbackResponse>> getFeedback(
            @PathVariable Long feedbackId) {
        return ResponseEntity.ok(
                ApiResponse.success(feedbackService.getFeedbackById(feedbackId)));
    }

    /* ── TOGGLE VISIBLE ──────────────────────────────────────────────────── */
    @PatchMapping("/{feedbackId}/toggle-visible")
    @Operation(summary = "Show or hide a review",
               description = "Query param: visible=true|false. Hides inappropriate reviews from public.")
    public ResponseEntity<ApiResponse<Void>> toggleVisibility(
            @PathVariable Long feedbackId,
            @RequestParam boolean visible) {
        feedbackService.toggleVisibility(feedbackId, visible);
        return ResponseEntity.ok(
                ApiResponse.success("Review " + (visible ? "visible" : "hidden"), null));
    }
}