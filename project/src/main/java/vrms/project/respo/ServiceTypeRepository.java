package vrms.project.respo;

import vrms.project.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceTypeRepository extends JpaRepository<ServiceType, Long> {
    List<ServiceType> findByActiveTrue();

    @Query("SELECT s FROM ServiceType s WHERE s.active = true AND " +
           "(s.applicableVehicleType IS NULL OR s.applicableVehicleType = :vehicleType)")
    List<ServiceType> findActiveByVehicleType(@Param("vehicleType") VehicleType vehicleType);
}
