package vrms.project.service;


import vrms.project.ApiResponse.*;
import vrms.project.Dto.*;
import vrms.project.entity.*;
import vrms.project.respo.*;
import vrms.project.Exception.*;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final MechanicRepository mechanicRepository;
    private final NotificationService notificationService;
    private final BookingNumberGenerator bookingNumberGenerator;

    // ─────────────────────────────────────────────────────────────────────────
    // CUSTOMER
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public BookingResponse createBooking(Long userId, BookingRequest request) {
        User user = findUser(userId);

        Vehicle vehicle = vehicleRepository.findByIdAndUserId(request.getVehicleId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found or does not belong to you"));

        ServiceType serviceType = serviceTypeRepository.findById(request.getServiceTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Service type not found"));

        if (!serviceType.isActive()) throw new BadRequestException("Service is currently unavailable");

        Booking booking = Booking.builder()
                .bookingNumber(bookingNumberGenerator.generate())
                .user(user)
                .vehicle(vehicle)
                .serviceType(serviceType)
                .bookingDate(request.getBookingDate())
                .bookingTime(request.getBookingTime())
                .status(BookingStatus.PENDING)
                .estimatedCost(serviceType.getEstimatedCost())
                .estimatedDurationMinutes(serviceType.getEstimatedDurationMinutes())
                .pickupAddress(request.getPickupAddress())
                .customerNotes(request.getCustomerNotes())
                .build();

        bookingRepository.save(booking);

        notificationService.createNotification(user,
                "Booking Received",
                "Your booking " + booking.getBookingNumber() + " for " + serviceType.getName() +
                " on " + request.getBookingDate() + " has been received and is pending confirmation.",
                NotificationType.BOOKING_CONFIRMED, booking.getId());

        return toResponse(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookingResponse> getMyBookings(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getMyBookingById(Long userId, Long bookingId) {
        Booking booking = bookingRepository.findByIdAndUserId(bookingId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        return toResponse(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookingResponse> getMyServiceHistory(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return bookingRepository.findByUserIdAndStatusOrderByCreatedAtDesc(
                userId, BookingStatus.COMPLETED, pageable).map(this::toResponse);
    }

    @Override
    @Transactional
    public void cancelBooking(Long userId, Long bookingId) {
        Booking booking = bookingRepository.findByIdAndUserId(bookingId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getStatus() == BookingStatus.COMPLETED ||
            booking.getStatus() == BookingStatus.IN_PROGRESS ||
            booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking cannot be cancelled in status: " + booking.getStatus());
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        // Free mechanic if assigned
        if (booking.getMechanic() != null) {
            Mechanic mechanic = booking.getMechanic();
            mechanic.setAvailable(true);
            mechanicRepository.save(mechanic);
        }

        notificationService.createNotification(booking.getUser(),
                "Booking Cancelled",
                "Your booking " + booking.getBookingNumber() + " has been cancelled.",
                NotificationType.BOOKING_CANCELLED, booking.getId());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ADMIN
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Page<BookingResponse> getAllBookings(String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        if (status != null && !status.isBlank()) {
            BookingStatus bookingStatus = BookingStatus.valueOf(status.toUpperCase());
            return bookingRepository.findByStatus(bookingStatus, pageable).map(this::toResponse);
        }
        return bookingRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long bookingId) {
        return toResponse(findBooking(bookingId));
    }

    @Override
    @Transactional
    public BookingResponse assignMechanic(Long bookingId, AssignMechanicRequest request) {
        Booking booking = findBooking(bookingId);

        if (booking.getStatus() == BookingStatus.COMPLETED ||
            booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Cannot assign mechanic to a " + booking.getStatus() + " booking");
        }

        // Free previous mechanic if re-assigning
        if (booking.getMechanic() != null && !booking.getMechanic().getId().equals(request.getMechanicId())) {
            Mechanic prev = booking.getMechanic();
            prev.setAvailable(true);
            mechanicRepository.save(prev);
        }

        Mechanic mechanic = mechanicRepository.findById(request.getMechanicId())
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found"));

        if (!mechanic.isActive()) throw new BadRequestException("Mechanic is not active");

        booking.setMechanic(mechanic);
        mechanic.setAvailable(false);
        mechanicRepository.save(mechanic);
        bookingRepository.save(booking);

        notificationService.createNotification(booking.getUser(),
                "Mechanic Assigned",
                "Your booking " + booking.getBookingNumber() + " has been assigned to " + mechanic.getFullName() +
                ". Contact: " + mechanic.getPhone(),
                NotificationType.BOOKING_CONFIRMED, booking.getId());

        return toResponse(booking);
    }

    @Override
    @Transactional
    public BookingResponse updateBookingStatus(Long bookingId, UpdateBookingStatusRequest request) {
        Booking booking = findBooking(bookingId);
        BookingStatus newStatus = request.getStatus();

        validateStatusTransition(booking.getStatus(), newStatus);

        booking.setStatus(newStatus);

        if (request.getTechnicianNotes() != null) booking.setTechnicianNotes(request.getTechnicianNotes());

        if (newStatus == BookingStatus.IN_PROGRESS) {
            booking.setServiceStartedAt(LocalDateTime.now());
        }

        if (newStatus == BookingStatus.COMPLETED) {
            booking.setServiceCompletedAt(LocalDateTime.now());
            if (request.getFinalCost() != null) booking.setFinalCost(request.getFinalCost());

            // Free mechanic
            if (booking.getMechanic() != null) {
                Mechanic mechanic = booking.getMechanic();
                mechanic.setAvailable(true);
                mechanicRepository.save(mechanic);
            }

            notificationService.createNotification(booking.getUser(),
                    "Service Completed",
                    "Your vehicle service (" + booking.getBookingNumber() + ") is complete. " +
                    "Please proceed with payment of ₹" + (booking.getFinalCost() != null ?
                            booking.getFinalCost() : booking.getEstimatedCost()),
                    NotificationType.SERVICE_COMPLETED, booking.getId());
        }

        if (newStatus == BookingStatus.CONFIRMED) {
            notificationService.createNotification(booking.getUser(),
                    "Booking Confirmed",
                    "Your booking " + booking.getBookingNumber() + " has been confirmed for " + booking.getBookingDate(),
                    NotificationType.BOOKING_CONFIRMED, booking.getId());
        }

        bookingRepository.save(booking);
        return toResponse(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookingResponse> getBookingsByMechanic(Long mechanicId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return bookingRepository.findByMechanicIdOrderByCreatedAtDesc(mechanicId, pageable).map(this::toResponse);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────────────────

    private void validateStatusTransition(BookingStatus current, BookingStatus next) {
        boolean valid = switch (current) {
            case PENDING  -> next == BookingStatus.CONFIRMED || next == BookingStatus.CANCELLED;
            case CONFIRMED -> next == BookingStatus.IN_PROGRESS || next == BookingStatus.CANCELLED;
            case IN_PROGRESS -> next == BookingStatus.COMPLETED;
            default -> false;
        };
        if (!valid) throw new BadRequestException(
                "Invalid status transition: " + current + " → " + next);
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Booking findBooking(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));
    }

    public BookingResponse toResponse(Booking b) {
        BookingResponse.BookingResponseBuilder res = BookingResponse.builder()
                .id(b.getId())
                .bookingNumber(b.getBookingNumber())
                .userId(b.getUser().getId())
                .customerName(b.getUser().getFullName())
                .customerEmail(b.getUser().getEmail())
                .customerPhone(b.getUser().getPhone())
                .vehicleId(b.getVehicle().getId())
                .vehicleMake(b.getVehicle().getMake())
                .vehicleModel(b.getVehicle().getModel())
                .registrationNumber(b.getVehicle().getRegistrationNumber())
                .serviceTypeId(b.getServiceType().getId())
                .serviceName(b.getServiceType().getName())
                .estimatedDurationMinutes(b.getEstimatedDurationMinutes())
                .bookingDate(b.getBookingDate())
                .bookingTime(b.getBookingTime())
                .status(b.getStatus())
                .estimatedCost(b.getEstimatedCost())
                .finalCost(b.getFinalCost())
                .pickupAddress(b.getPickupAddress())
                .customerNotes(b.getCustomerNotes())
                .technicianNotes(b.getTechnicianNotes())
                .serviceStartedAt(b.getServiceStartedAt())
                .serviceCompletedAt(b.getServiceCompletedAt())
                .createdAt(b.getCreatedAt());

        if (b.getMechanic() != null) {
            res.mechanicId(b.getMechanic().getId())
               .mechanicName(b.getMechanic().getFullName())
               .mechanicPhone(b.getMechanic().getPhone());
        }

        if (b.getPayment() != null) {
            Payment p = b.getPayment();
            res.payment(PaymentResponse.builder()
                    .id(p.getId())
                    .transactionId(p.getTransactionId())
                    .bookingId(b.getId())
                    .bookingNumber(b.getBookingNumber())
                    .amount(p.getAmount())
                    .status(p.getStatus())
                    .paymentMethod(p.getPaymentMethod())
                    .paidAt(p.getPaidAt())
                    .createdAt(p.getCreatedAt())
                    .build());
        }

        return res.build();
    }
}