package vrms.project.service;


import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import vrms.project.entity.*;
import vrms.project.respo.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import vrms.project.Exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

@Service

@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {

    private final BookingRepository bookingRepository;

    private static final Font TITLE_FONT    = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD,   BaseColor.WHITE);
    private static final Font HEADER_FONT   = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD,   BaseColor.DARK_GRAY);
    private static final Font NORMAL_FONT   = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.DARK_GRAY);
    private static final Font BOLD_FONT     = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD,   BaseColor.DARK_GRAY);
    private static final Font SMALL_FONT    = new Font(Font.FontFamily.HELVETICA,  9, Font.NORMAL, BaseColor.GRAY);
    private static final Font TOTAL_FONT    = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD,   new BaseColor(0x1A, 0x73, 0xE8));

    private static final BaseColor BRAND_COLOR  = new BaseColor(0x1A, 0x73, 0xE8);
    private static final BaseColor TABLE_HEADER = new BaseColor(0x42, 0x85, 0xF4);
    private static final BaseColor TABLE_ALT    = new BaseColor(0xF8, 0xF9, 0xFF);

    @Override
    @Transactional(readOnly = true)
    public byte[] generateInvoice(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));
        return buildPdf(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generateInvoiceForCustomer(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findByIdAndUserId(bookingId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (booking.getPayment() == null)
            throw new BadRequestException("Invoice is available only after payment");
        return buildPdf(booking);
    }

    // ─────────────────────────────────────────────────────────────────────────

    private byte[] buildPdf(Booking booking) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter writer = PdfWriter.getInstance(doc, baos);
            doc.open();

            addHeader(doc, writer);
            addInvoiceMeta(doc, booking);
            addDivider(doc);
            addCustomerAndVehicle(doc, booking);
            addDivider(doc);
            addServiceTable(doc, booking);
            addPaymentSummary(doc, booking);
            addFooter(doc);

            doc.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate invoice PDF", e);
        }
    }

    private void addHeader(Document doc, PdfWriter writer) throws DocumentException {
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new float[]{3f, 1.5f});

        // Brand cell
        PdfPCell brandCell = new PdfPCell();
        brandCell.setBackgroundColor(BRAND_COLOR);
        brandCell.setPadding(15);
        brandCell.setBorder(Rectangle.NO_BORDER);

        Paragraph companyName = new Paragraph("🔧 AutoCare Services", TITLE_FONT);
        companyName.setSpacingAfter(4);
        brandCell.addElement(companyName);
        brandCell.addElement(new Paragraph("Professional Vehicle Service", new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.LIGHT_GRAY)));

        // Invoice label cell
        PdfPCell invoiceCell = new PdfPCell();
        invoiceCell.setBackgroundColor(BRAND_COLOR);
        invoiceCell.setPadding(15);
        invoiceCell.setBorder(Rectangle.NO_BORDER);
        invoiceCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Paragraph invoiceLabel = new Paragraph("INVOICE", new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.WHITE));
        invoiceLabel.setAlignment(Element.ALIGN_RIGHT);
        invoiceCell.addElement(invoiceLabel);

        headerTable.addCell(brandCell);
        headerTable.addCell(invoiceCell);
        doc.add(headerTable);
        doc.add(Chunk.NEWLINE);
    }

    private void addInvoiceMeta(Document doc, Booking booking) throws DocumentException {
        PdfPTable metaTable = new PdfPTable(2);
        metaTable.setWidthPercentage(100);

        PdfPCell left = new PdfPCell();
        left.setBorder(Rectangle.NO_BORDER);
        left.setPadding(5);
        left.addElement(labelValue("Invoice Number:", booking.getBookingNumber()));
        left.addElement(labelValue("Booking Date:", booking.getBookingDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))));
        left.addElement(labelValue("Booking Time:", booking.getBookingTime().format(DateTimeFormatter.ofPattern("hh:mm a"))));

        PdfPCell right = new PdfPCell();
        right.setBorder(Rectangle.NO_BORDER);
        right.setPadding(5);
        right.setHorizontalAlignment(Element.ALIGN_RIGHT);

        // String statusColor = switch (booking.getStatus()) {
        //     case COMPLETED -> "#27AE60";
        //     case CANCELLED -> "#E74C3C";
        //     default        -> "#F39C12";
        // };

        right.addElement(labelValue("Status:", booking.getStatus().name()));
        if (booking.getServiceCompletedAt() != null) {
            right.addElement(labelValue("Completed:",
                    booking.getServiceCompletedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy hh:mm a"))));
        }
        if (booking.getMechanic() != null) {
            right.addElement(labelValue("Mechanic:", booking.getMechanic().getFullName()));
        }

        metaTable.addCell(left);
        metaTable.addCell(right);
        doc.add(metaTable);
    }

    private void addCustomerAndVehicle(Document doc, Booking booking) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(8);

        // Customer info
        PdfPCell custCell = new PdfPCell();
        custCell.setBorderColor(new BaseColor(0xDD, 0xDD, 0xDD));
        custCell.setPadding(10);
        custCell.setBackgroundColor(TABLE_ALT);

        Paragraph custTitle = new Paragraph("CUSTOMER DETAILS", HEADER_FONT);
        custTitle.setSpacingAfter(6);
        custCell.addElement(custTitle);
        custCell.addElement(labelValue("Name:",  booking.getUser().getFullName()));
        custCell.addElement(labelValue("Email:", booking.getUser().getEmail()));
        custCell.addElement(labelValue("Phone:", booking.getUser().getPhone() != null ? booking.getUser().getPhone() : "N/A"));
        custCell.addElement(labelValue("Address:", booking.getPickupAddress()));

        // Vehicle info
        PdfPCell vehCell = new PdfPCell();
        vehCell.setBorderColor(new BaseColor(0xDD, 0xDD, 0xDD));
        vehCell.setPadding(10);
        vehCell.setBackgroundColor(TABLE_ALT);

        Paragraph vehTitle = new Paragraph("VEHICLE DETAILS", HEADER_FONT);
        vehTitle.setSpacingAfter(6);
        vehCell.addElement(vehTitle);
        vehCell.addElement(labelValue("Vehicle:", booking.getVehicle().getMake() + " " + booking.getVehicle().getModel()));
        vehCell.addElement(labelValue("Year:", String.valueOf(booking.getVehicle().getYear())));
        vehCell.addElement(labelValue("Reg. No:", booking.getVehicle().getRegistrationNumber()));
        vehCell.addElement(labelValue("Type:", booking.getVehicle().getVehicleType().name()));
        if (booking.getVehicle().getFuelType() != null) {
            vehCell.addElement(labelValue("Fuel:", booking.getVehicle().getFuelType()));
        }

        table.addCell(custCell);
        table.addCell(vehCell);
        doc.add(table);
    }

    private void addServiceTable(Document doc, Booking booking) throws DocumentException {
        doc.add(Chunk.NEWLINE);

        Paragraph sectionTitle = new Paragraph("SERVICE DETAILS", HEADER_FONT);
        sectionTitle.setSpacingAfter(8);
        doc.add(sectionTitle);

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3f, 1.5f, 1.5f, 1.5f});

        // Table headers
        addTableHeader(table, "Service");
        addTableHeader(table, "Duration (min)");
        addTableHeader(table, "Est. Cost (₹)");
        addTableHeader(table, "Final Cost (₹)");

        // Row
        PdfPCell serviceNameCell = new PdfPCell(new Phrase(booking.getServiceType().getName(), NORMAL_FONT));
        serviceNameCell.setPadding(8);
        serviceNameCell.setBorderColor(new BaseColor(0xDD, 0xDD, 0xDD));

        PdfPCell durationCell = new PdfPCell(new Phrase(
                booking.getEstimatedDurationMinutes() != null ? booking.getEstimatedDurationMinutes().toString() : "-",
                NORMAL_FONT));
        durationCell.setPadding(8);
        durationCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        durationCell.setBorderColor(new BaseColor(0xDD, 0xDD, 0xDD));

        BigDecimal estCost = booking.getEstimatedCost() != null ? booking.getEstimatedCost() : BigDecimal.ZERO;
        BigDecimal finalCost = booking.getFinalCost() != null ? booking.getFinalCost() : estCost;

        PdfPCell estCostCell = new PdfPCell(new Phrase("₹" + estCost, NORMAL_FONT));
        estCostCell.setPadding(8);
        estCostCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        estCostCell.setBorderColor(new BaseColor(0xDD, 0xDD, 0xDD));

        PdfPCell finalCostCell = new PdfPCell(new Phrase("₹" + finalCost, BOLD_FONT));
        finalCostCell.setPadding(8);
        finalCostCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        finalCostCell.setBorderColor(new BaseColor(0xDD, 0xDD, 0xDD));

        table.addCell(serviceNameCell);
        table.addCell(durationCell);
        table.addCell(estCostCell);
        table.addCell(finalCostCell);

        // Notes row if present
        if (booking.getTechnicianNotes() != null && !booking.getTechnicianNotes().isBlank()) {
            PdfPCell notesCell = new PdfPCell(new Phrase("Technician Notes: " + booking.getTechnicianNotes(), SMALL_FONT));
            notesCell.setColspan(4);
            notesCell.setPadding(8);
            notesCell.setBackgroundColor(TABLE_ALT);
            notesCell.setBorderColor(new BaseColor(0xDD, 0xDD, 0xDD));
            table.addCell(notesCell);
        }

        doc.add(table);
    }

    private void addPaymentSummary(Document doc, Booking booking) throws DocumentException {
        doc.add(Chunk.NEWLINE);

        PdfPTable summaryTable = new PdfPTable(2);
        summaryTable.setWidthPercentage(50);
        summaryTable.setHorizontalAlignment(Element.ALIGN_RIGHT);

        BigDecimal amount = booking.getFinalCost() != null ? booking.getFinalCost() :
                (booking.getEstimatedCost() != null ? booking.getEstimatedCost() : BigDecimal.ZERO);

        addSummaryRow(summaryTable, "Subtotal:", "₹" + amount);
        addSummaryRow(summaryTable, "Tax (GST 18%):", "₹" + amount.multiply(new BigDecimal("0.18")).setScale(2, java.math.RoundingMode.HALF_UP));

        BigDecimal total = amount.multiply(new BigDecimal("1.18")).setScale(2, java.math.RoundingMode.HALF_UP);

        // Total row with brand color
        PdfPCell totalLabelCell = new PdfPCell(new Phrase("TOTAL AMOUNT:", TOTAL_FONT));
        totalLabelCell.setPadding(10);
        totalLabelCell.setBackgroundColor(new BaseColor(0xE8, 0xF0, 0xFE));
        totalLabelCell.setBorder(Rectangle.NO_BORDER);

        PdfPCell totalValueCell = new PdfPCell(new Phrase("₹" + total, TOTAL_FONT));
        totalValueCell.setPadding(10);
       totalValueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        totalValueCell.setBackgroundColor(new BaseColor(0xE8, 0xF0, 0xFE));
        totalValueCell.setBorder(Rectangle.NO_BORDER);

        summaryTable.addCell(totalLabelCell);
        summaryTable.addCell(totalValueCell);

        // Payment info
        if (booking.getPayment() != null) {
            Payment p = booking.getPayment();
            addSummaryRow(summaryTable, "Payment Status:", p.getStatus().name());
            if (p.getPaymentMethod() != null)
                addSummaryRow(summaryTable, "Payment Method:", p.getPaymentMethod().name());
            if (p.getTransactionId() != null)
                addSummaryRow(summaryTable, "Transaction ID:", p.getTransactionId());
        }

        doc.add(summaryTable);
    }

    private void addFooter(Document doc) throws DocumentException {
        doc.add(Chunk.NEWLINE);
        addDivider(doc);
        Paragraph footer = new Paragraph(
                "Thank you for choosing AutoCare Services! For queries contact: support@autocare.in | +91-9999999999",
                SMALL_FONT);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(6);
        doc.add(footer);

        Paragraph terms = new Paragraph(
                "This is a computer-generated invoice and does not require a signature.",
                SMALL_FONT);
        terms.setAlignment(Element.ALIGN_CENTER);
        doc.add(terms);
    }

    // ─── Utility helpers ──────────────────────────────────────────────────────

    private Paragraph labelValue(String label, String value) {
        Paragraph p = new Paragraph();
        p.add(new Chunk(label + " ", BOLD_FONT));
        p.add(new Chunk(value, NORMAL_FONT));
        p.setSpacingAfter(3);
        return p;
    }

    private void addTableHeader(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE)));
        cell.setBackgroundColor(TABLE_HEADER);
        cell.setPadding(8);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorder(Rectangle.NO_BORDER);
        table.addCell(cell);
    }

    private void addSummaryRow(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, NORMAL_FONT));
        labelCell.setPadding(6);
        labelCell.setBorderColor(new BaseColor(0xDD, 0xDD, 0xDD));

        PdfPCell valueCell = new PdfPCell(new Phrase(value, NORMAL_FONT));
        valueCell.setPadding(6);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        valueCell.setBorderColor(new BaseColor(0xDD, 0xDD, 0xDD));

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private void addDivider(Document doc) throws DocumentException {
        LineSeparator line = new LineSeparator();
        line.setLineColor(new BaseColor(0xDD, 0xDD, 0xDD));
        doc.add(new Chunk(line));
        doc.add(Chunk.NEWLINE);
    }
}