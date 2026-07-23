package vrms.project.respo;



import vrms.project.entity.Mechanic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface MechanicRepository extends JpaRepository<Mechanic, Long> {

    List<Mechanic> findByActiveTrue();

   

    List<Mechanic> findByActiveTrueAndAvailableTrue();

    Page<Mechanic> findByActiveTrue(Pageable pageable);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    @Query("SELECT m FROM Mechanic m WHERE m.active = true AND m.available = true " +
           "AND m.specialization LIKE %:specialization%")
    List<Mechanic> findAvailableBySpecialization(String specialization);

    @Query("SELECT m, COUNT(b) as jobCount FROM Mechanic m LEFT JOIN m.assignedBookings b " +
           "WHERE m.active = true GROUP BY m ORDER BY jobCount DESC")
    List<Object[]> findMechanicsWithJobCount();
}