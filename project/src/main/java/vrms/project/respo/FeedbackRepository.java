package vrms.project.respo;



import vrms.project.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback1, Long> {
    Optional<Feedback1> findByBookingId(Long bookingId);
    Optional<Feedback1> findByBookingIdAndUserId(Long bookingId, Long userId);
    boolean existsByBookingId(Long bookingId);
    Page<Feedback1> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    @Query("SELECT AVG(f.rating) FROM Feedback1 f WHERE f.visible = true")
    Double findAverageRating();

    @Query("SELECT AVG(f.rating) FROM Feedback1 f WHERE f.booking.serviceType.id = :serviceTypeId AND f.visible = true")
    Double findAverageRatingByServiceType(@Param("serviceTypeId") Long serviceTypeId);
}
