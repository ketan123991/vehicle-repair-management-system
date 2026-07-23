package vrms.project.service;

import vrms.project.Dto.*;
import vrms.project.entity.*;
import vrms.project.ApiResponse.*;
import vrms.project.respo.*;
import vrms.project.Exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceTypeServiceImpl implements ServiceTypeService {

    private final ServiceTypeRepository serviceTypeRepository;
    private final FeedbackRepository feedbackRepository;

    @Override
    @Transactional
    public ServiceTypeResponse createService(ServiceTypeRequest request) {
        ServiceType serviceType = ServiceType.builder()
                .name(request.getName())
                .description(request.getDescription())
                .estimatedCost(request.getEstimatedCost())
                .estimatedDurationMinutes(request.getEstimatedDurationMinutes())
                .applicableVehicleType(request.getApplicableVehicleType())
                .active(true)
                .build();
        return toResponse(serviceTypeRepository.save(serviceType));
    }

    @Override
    @Transactional
    public ServiceTypeResponse updateService(Long serviceId, ServiceTypeRequest request) {
        ServiceType serviceType = findService(serviceId);
        serviceType.setName(request.getName());
        serviceType.setDescription(request.getDescription());
        serviceType.setEstimatedCost(request.getEstimatedCost());
        serviceType.setEstimatedDurationMinutes(request.getEstimatedDurationMinutes());
        serviceType.setApplicableVehicleType(request.getApplicableVehicleType());
        return toResponse(serviceTypeRepository.save(serviceType));
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceTypeResponse getServiceById(Long serviceId) {
        return toResponse(findService(serviceId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceTypeResponse> getAllServices() {
        return serviceTypeRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceTypeResponse> getServicesForVehicleType(VehicleType vehicleType) {
        return serviceTypeRepository.findActiveByVehicleType(vehicleType)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public void toggleServiceActive(Long serviceId, boolean active) {
        ServiceType serviceType = findService(serviceId);
        serviceType.setActive(active);
        serviceTypeRepository.save(serviceType);
    }

    @Override
    @Transactional
    public void deleteService(Long serviceId) {
        ServiceType serviceType = findService(serviceId);
        serviceTypeRepository.delete(serviceType);
    }

    private ServiceType findService(Long id) {
        return serviceTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service type not found: " + id));
    }

    private ServiceTypeResponse toResponse(ServiceType s) {
        Double avgRating = feedbackRepository.findAverageRatingByServiceType(s.getId());
        return ServiceTypeResponse.builder()
                .id(s.getId())
                .name(s.getName())
                .description(s.getDescription())
                .estimatedCost(s.getEstimatedCost())
                .estimatedDurationMinutes(s.getEstimatedDurationMinutes())
                .applicableVehicleType(s.getApplicableVehicleType())
                .active(s.isActive())
                .averageRating(avgRating)
                .createdAt(s.getCreatedAt())
                .build();
    }
}