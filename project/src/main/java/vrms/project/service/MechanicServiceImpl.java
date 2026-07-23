package vrms.project.service;



import vrms.project.Dto.*;
import vrms.project.entity.*;
import vrms.project.respo.*;    
import vrms.project.Exception.*;    

import vrms.project.ApiResponse.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MechanicServiceImpl implements MechanicService {

    private final MechanicRepository mechanicRepository;
     

    @Override
    @Transactional
    public MechanicResponse addMechanic(MechanicRequest request) {
        if (mechanicRepository.existsByEmail(request.getEmail()))
            throw new BadRequestException("Email already in use: " + request.getEmail());
        if (mechanicRepository.existsByPhone(request.getPhone()))
            throw new BadRequestException("Phone already in use: " + request.getPhone());

    
        Mechanic mechanic = Mechanic.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .specialization(request.getSpecialization())
                .experienceYears(request.getExperienceYears())
                .address(request.getAddress())
                .available(true)
                .active(true)
                .build();

        return toResponse(mechanicRepository.save(mechanic));
    }

    @Override
    @Transactional
    public MechanicResponse updateMechanic(Long mechanicId, MechanicRequest request) {
        Mechanic mechanic = findMechanic(mechanicId);

        if (mechanicRepository.existsByEmailAndIdNot(request.getEmail(), mechanicId))
            throw new BadRequestException("Email already in use");

        if (mechanicRepository.existsByPhoneAndIdNot(request.getPhone(), mechanicId))
            throw new BadRequestException("Phone already in use");

        mechanic.setFullName(request.getFullName());
        mechanic.setEmail(request.getEmail());
        mechanic.setPhone(request.getPhone());
        mechanic.setSpecialization(request.getSpecialization());
        mechanic.setExperienceYears(request.getExperienceYears());
        mechanic.setAddress(request.getAddress());

        return toResponse(mechanicRepository.save(mechanic));
    }

    @Override
    @Transactional(readOnly = true)
    public MechanicResponse getMechanicById(Long mechanicId) {
        return toResponse(findMechanic(mechanicId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MechanicResponse> getAllMechanics(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return mechanicRepository.findByActiveTrue(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MechanicResponse> getAvailableMechanics() {
        return mechanicRepository.findByActiveTrueAndAvailableTrue()
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public void removeMechanic(Long mechanicId) {
        Mechanic mechanic = findMechanic(mechanicId);
        mechanic.setActive(false);
        mechanicRepository.save(mechanic);
    }

    @Override
    @Transactional
    public void toggleAvailability(Long mechanicId, boolean available) {
        Mechanic mechanic = findMechanic(mechanicId);
        mechanic.setAvailable(available);
        mechanicRepository.save(mechanic);
    }

    private Mechanic findMechanic(Long id) {
        return mechanicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found: " + id));
    }

    private MechanicResponse toResponse(Mechanic m) {
        return MechanicResponse.builder()
                .id(m.getId())
                .fullName(m.getFullName())
                .email(m.getEmail())
                .phone(m.getPhone())
                .specialization(m.getSpecialization())
                .experienceYears(m.getExperienceYears())
                .address(m.getAddress())
                .available(m.isAvailable())
                .active(m.isActive())
                .totalAssignedJobs(m.getAssignedBookings().size())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
