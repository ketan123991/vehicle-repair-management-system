package vrms.project.service;

import vrms.project.Dto.*;
import vrms.project.ApiResponse.*;
import java.util.List;

import org.springframework.data.domain.Page;


public interface VehicleService1 {
    // Customer
    VehicleResponse addVehicle(Long userId, VehicleRequest request);
    VehicleResponse updateVehicle(Long userId, Long vehicleId, VehicleRequest request);
    VehicleResponse getVehicleById(Long userId, Long vehicleId);
    List<VehicleResponse> getMyVehicles(Long userId);
    void deleteVehicle(Long userId, Long vehicleId);

    // Admin
    Page<VehicleResponse> getAllVehicles(int page, int size);
    VehicleResponse getVehicleByIdAdmin(Long vehicleId);
}