package vrms.project.service;



import vrms.project.Dto.*;
import vrms.project.entity.*;
import vrms.project.ApiResponse.*;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ComplaintService {
    // Customer
    ComplaintResponse raiseComplaint(Long userId, ComplaintRequest request);
    List<ComplaintResponse> getMyComplaints(Long userId);
    ComplaintResponse getMyComplaintById(Long userId, Long complaintId);

    // Admin
    Page<ComplaintResponse> getAllComplaints(ComplaintStatus status, int page, int size);
    ComplaintResponse getComplaintById(Long complaintId);
    ComplaintResponse resolveComplaint(Long complaintId, Long adminId, ComplaintResolveRequest request);
}