package vrms.project.service;

import vrms.project.ApiResponse.*;
import org.springframework.data.domain.Page;

public interface AdminUserService {
    Page<UserProfileResponse> getAllCustomers(int page, int size);
    UserProfileResponse getCustomerById(Long userId);
    void blockUser(Long userId);
    void unblockUser(Long userId);
    void deleteUser(Long userId);
}