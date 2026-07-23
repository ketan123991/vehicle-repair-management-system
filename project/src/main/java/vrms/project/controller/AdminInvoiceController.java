package vrms.project.controller;



import vrms.project.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * BASE URL : /api/v1/admin/invoices
 * AUTH     : Bearer {token}  (ROLE_ADMIN only)
 *
 * Endpoints:
 *  GET /api/v1/admin/invoices/{bookingId}/download → Download any booking's invoice
 */
@RestController
@RequestMapping("/api/v1/admin/invoices")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "A7. Admin – Invoice Generation", description = "Generate and download PDF invoice for any booking")
@SecurityRequirement(name = "bearerAuth")
public class AdminInvoiceController {

    private final InvoiceService invoiceService;

    /* ── DOWNLOAD INVOICE ────────────────────────────────────────────────── */
    @GetMapping("/{bookingId}/download")
    @Operation(summary = "Download PDF invoice for any booking",
               description = "Admin can generate invoice for any booking. " +
                             "Returns a PDF file download.")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Long bookingId) {
        byte[] pdfBytes = invoiceService.generateInvoice(bookingId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"invoice-" + bookingId + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}