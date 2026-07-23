package vrms.project.service;



import vrms.project.Dto.*;
import vrms.project.entity.*;

import vrms.project.ApiResponse.*;

import java.util.List;

public interface ServiceTypeService {
    ServiceTypeResponse createService(ServiceTypeRequest request);
    ServiceTypeResponse updateService(Long serviceId, ServiceTypeRequest request);
    ServiceTypeResponse getServiceById(Long serviceId);
    List<ServiceTypeResponse> getAllServices();
    List<ServiceTypeResponse> getServicesForVehicleType(VehicleType vehicleType);
    void toggleServiceActive(Long serviceId, boolean active);
    void deleteService(Long serviceId);
}