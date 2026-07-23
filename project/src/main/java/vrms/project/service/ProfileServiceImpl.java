package vrms.project.service;



import vrms.project.Dto.*;
import vrms.project.entity.*;
import vrms.project.ApiResponse.*;
import vrms.project.respo.*;
import vrms.project.Exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long userId) {
        User user = findUser(userId);
        return toResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = findUser(userId);

        if (request.getPhone() != null &&
            !request.getPhone().equals(user.getPhone()) &&
            userRepository.existsByPhone(request.getPhone())) {
            throw new BadRequestException("Phone number already in use by another account");
        }

        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getPhone()    != null) user.setPhone(request.getPhone());
        if (request.getAddress()  != null) user.setAddress(request.getAddress());

        return toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("New password and confirm password do not match");
        }

        User user = findUser(userId);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BadRequestException("New password cannot be the same as current password");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    private UserProfileResponse toResponse(User u) {
        int totalVehicles = vehicleRepository.findByUserIdAndActiveTrue(u.getId()).size();
        return UserProfileResponse.builder()
                .id(u.getId())
                .fullName(u.getFullName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .address(u.getAddress())
                .profileImageUrl(u.getProfileImageUrl())
                .role(u.getRole())
                .active(u.isActive())
                .emailVerified(u.isEmailVerified())
                .createdAt(u.getCreatedAt())
                .totalVehicles(totalVehicles)
                .build();
    }
}