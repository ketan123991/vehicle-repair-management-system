package vrms.project.respo;


import vrms.project.entity.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // ── Customer queries ──────────────────────────────────────────────────────

    Page<Booking> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<Booking> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, BookingStatus status);

    Optional<Booking> findByIdAndUserId(Long id, Long userId);

    Optional<Booking> findByBookingNumber(String bookingNumber);

    Page<Booking> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, BookingStatus status, Pageable pageable);

    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId AND b.status IN :statuses ORDER BY b.createdAt DESC")
    List<Booking> findByUserIdAndStatusIn(@Param("userId") Long userId,
                                          @Param("statuses") List<BookingStatus> statuses);

    boolean existsByIdAndUserId(Long id, Long userId);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.user.id = :userId AND b.status = :status")
    long countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") BookingStatus status);

    // ── Admin queries ─────────────────────────────────────────────────────────

    Page<Booking> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<Booking> findByStatus(BookingStatus status, Pageable pageable);

    List<Booking> findByMechanicIdOrderByBookingDateAsc(Long mechanicId);

    Page<Booking> findByMechanicIdOrderByCreatedAtDesc(Long mechanicId, Pageable pageable);

    // Revenue analytics
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.status = 'PAID' AND CAST(p.paidAt AS date) = :date")
    BigDecimal dailyRevenue(@Param("date") LocalDate date);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.status = 'PAID' " +
           "AND MONTH(p.paidAt) = :month AND YEAR(p.paidAt) = :year")
    BigDecimal monthlyRevenue(@Param("month") int month, @Param("year") int year);

    // Bookings by date range
    @Query("SELECT b FROM Booking b WHERE b.bookingDate BETWEEN :from AND :to ORDER BY b.bookingDate DESC")
    List<Booking> findByDateRange(@Param("from") LocalDate from, @Param("to") LocalDate to);

    // Count per status
    @Query("SELECT b.status, COUNT(b) FROM Booking b GROUP BY b.status")
    List<Object[]> countGroupByStatus();

    // Most used services
    @Query("SELECT b.serviceType.name, COUNT(b) as cnt FROM Booking b " +
           "GROUP BY b.serviceType.name ORDER BY cnt DESC")
    List<Object[]> mostUsedServices(Pageable pageable);

    // Today's booking count
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.bookingDate = :today")
    long countTodayBookings(@Param("today") LocalDate today);

    // Total booking count by date range
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.bookingDate BETWEEN :from AND :to")
    long countByDateRange(@Param("from") LocalDate from, @Param("to") LocalDate to);
}