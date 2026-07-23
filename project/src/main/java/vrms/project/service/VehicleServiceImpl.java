package vrms.project.service;


import vrms.project.Dto.*;
import vrms.project.entity.*;
import vrms.project.ApiResponse.*;
import vrms.project.respo.*;
import vrms.project.Exception.*;
import lombok.RequiredArgsConstructor;


import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import org.springframework.data.domain.Page;

import org.springframework.data.domain.Sort;

@Service
@RequiredArgsConstructor
public class VehicleServiceImpl implements VehicleService1 {

    private final VehicleRepository vehicleRepository;
    private final UserRepository    userRepository;

    // ── Customer ──────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public VehicleResponse addVehicle(Long userId, VehicleRequest request) {
        if (vehicleRepository.existsByRegistrationNumber(request.getRegistrationNumber()))
            throw new BadRequestException("Vehicle with registration number " +
                    request.getRegistrationNumber() + " already exists");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Vehicle vehicle = Vehicle.builder()
                .user(user)
                .make(request.getMake())
                .model(request.getModel())
                .year(request.getYear())
                .registrationNumber(request.getRegistrationNumber().toUpperCase())
                .vehicleType(request.getVehicleType())
                .color(request.getColor())
                .fuelType(request.getFuelType())
                .currentMileage(request.getCurrentMileage())
                .active(true)
                .build();

        return toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    @Transactional
    public VehicleResponse updateVehicle(Long userId, Long vehicleId, VehicleRequest request) {
        Vehicle vehicle = vehicleRepository.findByIdAndUserId(vehicleId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (vehicleRepository.existsByRegistrationNumberAndIdNot(
                request.getRegistrationNumber(), vehicleId))
            throw new BadRequestException("Registration number already used by another vehicle");

        vehicle.setMake(request.getMake());
        vehicle.setModel(request.getModel());
        vehicle.setYear(request.getYear());
        vehicle.setRegistrationNumber(request.getRegistrationNumber().toUpperCase());
        vehicle.setVehicleType(request.getVehicleType());
        vehicle.setColor(request.getColor());
        vehicle.setFuelType(request.getFuelType());
        vehicle.setCurrentMileage(request.getCurrentMileage());

        return toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(Long userId, Long vehicleId) {
        return toResponse(vehicleRepository.findByIdAndUserId(vehicleId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> getMyVehicles(Long userId) {
        return vehicleRepository.findByUserIdAndActiveTrue(userId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public void deleteVehicle(Long userId, Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findByIdAndUserId(vehicleId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
        vehicle.setActive(false);
        vehicleRepository.save(vehicle);
    }

    // ── Admin ─────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Page<VehicleResponse> getAllVehicles(int page, int size) {
        return vehicleRepository.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending()))
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleByIdAdmin(Long vehicleId) {
        return toResponse(vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + vehicleId)));
    }

    // ── Mapper ────────────────────────────────────────────────────────────────

    private VehicleResponse toResponse(Vehicle v) {
        return VehicleResponse.builder()
                .id(v.getId())
                .userId(v.getUser().getId())
                .ownerName(v.getUser().getFullName())
                .make(v.getMake())
                .model(v.getModel())
                .year(v.getYear())
                .registrationNumber(v.getRegistrationNumber())
                .vehicleType(v.getVehicleType())
                .color(v.getColor())
                .fuelType(v.getFuelType())
                .currentMileage(v.getCurrentMileage())
                .active(v.isActive())
                .createdAt(v.getCreatedAt())
                .build();
    }
}