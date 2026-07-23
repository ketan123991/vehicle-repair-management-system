package vrms.project.respo;


import vrms.project.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    Page<Complaint> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<Complaint> findByStatus(ComplaintStatus status, Pageable pageable);

    List<Complaint> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Complaint> findByIdAndUserId(Long id, Long userId);

    long countByStatus(ComplaintStatus status);
}
