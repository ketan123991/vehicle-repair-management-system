package vrms.project.service;



import vrms.project.ApiResponse.*;
import vrms.project.Dto.*;
import org.springframework.data.domain.Page;



public interface FeedbackService {
    // Customer
    FeedbackResponse submitFeedback(Long userId, FeedbackRequest request);
    Page<FeedbackResponse> getMyFeedback(Long userId, int page, int size);
    FeedbackResponse getMyFeedbackById(Long userId, Long feedbackId);
    FeedbackResponse updateFeedback(Long userId, Long feedbackId, FeedbackRequest request);

    // Admin
    Page<FeedbackResponse> getAllFeedback(int page, int size);
    FeedbackResponse getFeedbackById(Long feedbackId);
    void toggleVisibility(Long feedbackId, boolean visible);
}
