package vrms.project.service;



import vrms.project.Dto.*;
import vrms.project.entity.*;
import vrms.project.ApiResponse.*;
import vrms.project.respo.*;
import vrms.project.Exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public ComplaintResponse raiseComplaint(Long userId, ComplaintRequest request) {
        User user = findUser(userId);

        Booking booking = null;
        if (request.getBookingId() != null) {
            booking = bookingRepository.findByIdAndUserId(request.getBookingId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        }

        Complaint complaint = Complaint.builder()
                .user(user)
                .booking(booking)
                .subject(request.getSubject())
                .description(request.getDescription())
                .status(ComplaintStatus.OPEN)
                .build();

        return toResponse(complaintRepository.save(complaint));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getMyComplaints(Long userId) {
        return complaintRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintResponse getMyComplaintById(Long userId, Long complaintId) {
        return toResponse(complaintRepository.findByIdAndUserId(complaintId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComplaintResponse> getAllComplaints(ComplaintStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        if (status != null) {
            return complaintRepository.findByStatus(status, pageable).map(this::toResponse);
        }
        return complaintRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintById(Long complaintId) {
        return toResponse(findComplaint(complaintId));
    }

    @Override
    @Transactional
    public ComplaintResponse resolveComplaint(Long complaintId, Long adminId, ComplaintResolveRequest request) {
        Complaint complaint = findComplaint(complaintId);

        if (complaint.getStatus() == ComplaintStatus.CLOSED)
            throw new BadRequestException("Complaint is already closed");

        User admin = findUser(adminId);

        complaint.setStatus(request.getStatus());
        complaint.setAdminResponse(request.getAdminResponse());
        complaint.setResolvedBy(admin);
        complaint.setResolvedAt(LocalDateTime.now());

        return toResponse(complaintRepository.save(complaint));
    }

    // ─── helpers ─────────────────────────────────────────────────────────────

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    private Complaint findComplaint(Long id) {
        return complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found: " + id));
    }

    private ComplaintResponse toResponse(Complaint c) {
        return ComplaintResponse.builder()
                .id(c.getId())
                .userId(c.getUser().getId())
                .customerName(c.getUser().getFullName())
                .customerEmail(c.getUser().getEmail())
                .bookingId(c.getBooking() != null ? c.getBooking().getId() : null)
                .bookingNumber(c.getBooking() != null ? c.getBooking().getBookingNumber() : null)
                .subject(c.getSubject())
                .description(c.getDescription())
                .status(c.getStatus())
                .adminResponse(c.getAdminResponse())
                .resolvedByName(c.getResolvedBy() != null ? c.getResolvedBy().getFullName() : null)
                .resolvedAt(c.getResolvedAt())
                .createdAt(c.getCreatedAt())
                .build();
    }
}