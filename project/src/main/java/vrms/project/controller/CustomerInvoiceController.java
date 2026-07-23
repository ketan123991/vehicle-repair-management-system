package vrms.project.controller;



import vrms.project.Security.*;
import vrms.project.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * BASE URL : /api/v1/customer/invoices
 * AUTH     : Bearer {token}  (ROLE_CUSTOMER)
 *
 * Endpoints:
 *  GET /api/v1/customer/invoices/{bookingId}/download → Download PDF invoice
 */
@RestController
@RequestMapping("/api/v1/customer/invoices")
@RequiredArgsConstructor
@Tag(name = "8. Customer – Invoices", description = "Download PDF invoice for completed & paid bookings")
@SecurityRequirement(name = "bearerAuth")
public class CustomerInvoiceController {

    private final InvoiceService invoiceService;
    private final JwtSecurityUtils  securityUtils;

    /* ── DOWNLOAD INVOICE PDF ────────────────────────────────────────────── */
    @GetMapping("/{bookingId}/download")
    @Operation(summary = "Download PDF invoice for a booking",
               description = "Returns a PDF file. Booking must be COMPLETED and payment must be PAID.")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Long bookingId) {
        Long userId = securityUtils.getCurrentUserId();
        byte[] pdfBytes = invoiceService.generateInvoiceForCustomer(bookingId, userId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"invoice-" + bookingId + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}