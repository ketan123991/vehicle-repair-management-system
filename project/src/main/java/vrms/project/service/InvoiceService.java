package vrms.project.service;



public interface InvoiceService {
    byte[] generateInvoice(Long bookingId);
    byte[] generateInvoiceForCustomer(Long bookingId, Long userId);
}
