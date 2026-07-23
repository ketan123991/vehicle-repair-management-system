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




@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final BookingRepository  bookingRepository;
    private final UserRepository     userRepository;

    // ── Customer ──────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public FeedbackResponse submitFeedback(Long userId, FeedbackRequest request) {
        Booking booking = bookingRepository.findByIdAndUserId(request.getBookingId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getStatus() != BookingStatus.COMPLETED)
            throw new BadRequestException("Feedback can only be submitted for COMPLETED bookings");

        if (feedbackRepository.existsByBookingId(booking.getId()))
            throw new BadRequestException("Feedback already submitted for this booking");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Feedback1 feedback = Feedback1.builder()
                .booking(booking)
                .user(user)
                .rating(request.getRating())
                .review(request.getReview())
                .visible(true)
                .build();

        return toResponse(feedbackRepository.save(feedback));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FeedbackResponse> getMyFeedback(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return feedbackRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public FeedbackResponse getMyFeedbackById(Long userId, Long feedbackId) {
        Feedback1 feedback = feedbackRepository.findById(feedbackId)
                .filter(f -> f.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found: " + feedbackId));
        return toResponse(feedback);
    }

    @Override
    @Transactional
    public FeedbackResponse updateFeedback(Long userId, Long feedbackId, FeedbackRequest request) {
        Feedback1 feedback = feedbackRepository.findById(feedbackId)
                .filter(f -> f.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found"));

        feedback.setRating(request.getRating());
        feedback.setReview(request.getReview());
        return toResponse(feedbackRepository.save(feedback));
    }

    // ── Admin ─────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Page<FeedbackResponse> getAllFeedback(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return feedbackRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public FeedbackResponse getFeedbackById(Long feedbackId) {
        return toResponse(feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found: " + feedbackId)));
    }

    @Override
    @Transactional
    public void toggleVisibility(Long feedbackId, boolean visible) {
        Feedback1 feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found: " + feedbackId));
        feedback.setVisible(visible);
        feedbackRepository.save(feedback);
    }

    // ── Mapper ────────────────────────────────────────────────────────────────

    private FeedbackResponse toResponse(Feedback1 f) {
        return FeedbackResponse.builder()
                .id(f.getId())
                .bookingId(f.getBooking().getId())
                .bookingNumber(f.getBooking().getBookingNumber())
                .userId(f.getUser().getId())
                .customerName(f.getUser().getFullName())
                .serviceName(f.getBooking().getServiceType().getName())
                .rating(f.getRating())
                .review(f.getReview())
                .visible(f.isVisible())
                .createdAt(f.getCreatedAt())
                .build();
    }
}