package vrms.project.service;



import vrms.project.ApiResponse.*;

import vrms.project.Dto.*;
import org.springframework.data.domain.Page;

import java.util.List;

public interface MechanicService {
    MechanicResponse addMechanic(MechanicRequest request);
    MechanicResponse updateMechanic(Long mechanicId, MechanicRequest request);
    MechanicResponse getMechanicById(Long mechanicId);
    Page<MechanicResponse> getAllMechanics(int page, int size);
    List<MechanicResponse> getAvailableMechanics();
    void removeMechanic(Long mechanicId);
    void toggleAvailability(Long mechanicId, boolean available);
}