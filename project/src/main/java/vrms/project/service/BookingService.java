package vrms.project.service;

import vrms.project.ApiResponse.*;
import vrms.project.Dto.*;  

import org.springframework.data.domain.Page;

public interface BookingService {

    // ── Customer ──────────────────────────────────────────────────────────────
    BookingResponse createBooking(Long userId, BookingRequest request);
    Page<BookingResponse> getMyBookings(Long userId, int page, int size);
    BookingResponse getMyBookingById(Long userId, Long bookingId);
    Page<BookingResponse> getMyServiceHistory(Long userId, int page, int size);
    void cancelBooking(Long userId, Long bookingId);

    // ── Admin ─────────────────────────────────────────────────────────────────
    Page<BookingResponse> getAllBookings(String status, int page, int size);
    BookingResponse getBookingById(Long bookingId);
    BookingResponse assignMechanic(Long bookingId, AssignMechanicRequest request);
    BookingResponse updateBookingStatus(Long bookingId, UpdateBookingStatusRequest request);
    Page<BookingResponse> getBookingsByMechanic(Long mechanicId, int page, int size);
}
