package vrms.project.service;



import vrms.project.ApiResponse.*;

import vrms.project.entity.*;
import vrms.project.respo.*;
import vrms.project.Exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<UserProfileResponse> getAllCustomers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return userRepository.findAll(pageable)
                .map(this::toProfileResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCustomerById(Long userId) {
        User user = findUser(userId);
        return toProfileResponse(user);
    }

    @Override
    @Transactional
    public void blockUser(Long userId) {
        User user = findUser(userId);
        if (user.getRole() == Role.ROLE_ADMIN) throw new BadRequestException("Cannot block an admin");
        user.setActive(false);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void unblockUser(Long userId) {
        User user = findUser(userId);
        user.setActive(true);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User user = findUser(userId);
        if (user.getRole() == Role.ROLE_ADMIN) throw new BadRequestException("Cannot delete an admin account");
        userRepository.delete(user);
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }

    private UserProfileResponse toProfileResponse(User u) {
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