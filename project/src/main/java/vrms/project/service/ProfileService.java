package vrms.project.service;



import vrms.project.Dto.*;
import vrms.project.ApiResponse.*;

public interface ProfileService {
    UserProfileResponse getProfile(Long userId);
    UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request);
    void changePassword(Long userId, ChangePasswordRequest request);
}