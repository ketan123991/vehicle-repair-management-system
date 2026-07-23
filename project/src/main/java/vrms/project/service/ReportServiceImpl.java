package vrms.project.service;
import vrms.project.ApiResponse.*;
import vrms.project.entity.*;
import vrms.project.respo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vrms.project.Exception.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final MechanicRepository mechanicRepository;
    private final PaymentRepository paymentRepository;
    private final ComplaintRepository complaintRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardStatsResponse getDashboardStats() {
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonthValue();
        int currentYear = today.getYear();

        // Booking counts per status
        long pending = 0, inProgress = 0, completed = 0, cancelled = 0;
        for (Object[] row : bookingRepository.countGroupByStatus()) {
            BookingStatus status = (BookingStatus) row[0];
            long count = (Long) row[1];
            switch (status) {
                case PENDING    -> pending = count;
                case IN_PROGRESS -> inProgress = count;
                case COMPLETED  -> completed = count;
                case CANCELLED  -> cancelled = count;
                default -> {}
            }
        }

        // Top 5 services
        List<DashboardStatsResponse.ServiceUsageResponse> topServices = new ArrayList<>();
        for (Object[] row : bookingRepository.mostUsedServices(PageRequest.of(0, 5))) {
            topServices.add(DashboardStatsResponse.ServiceUsageResponse.builder()
                    .serviceName((String) row[0])
                    .bookingCount((Long) row[1])
                    .build());
        }

        BigDecimal todayRev = bookingRepository.dailyRevenue(today);
        if (todayRev == null) todayRev = BigDecimal.ZERO;

        BigDecimal monthlyRev = bookingRepository.monthlyRevenue(currentMonth, currentYear);
        if (monthlyRev == null) monthlyRev = BigDecimal.ZERO;

        // Total revenue
        BigDecimal totalRevenue = paymentRepository.findAll().stream()
                .filter(p -> p.getStatus().name().equals("PAID"))
                .map(p -> p.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return DashboardStatsResponse.builder()
                .totalCustomers(userRepository.count())
                .activeCustomers(userRepository.findAll().stream().filter(u -> u.isActive()).count())
                .totalBookings(bookingRepository.count())
                .todayBookings(bookingRepository.countTodayBookings(today))
                .pendingBookings(pending)
                .inProgressBookings(inProgress)
                .completedBookings(completed)
                .cancelledBookings(cancelled)
                .todayRevenue(todayRev)
                .monthlyRevenue(monthlyRev)
                .totalRevenue(totalRevenue)
                .totalVehicles(vehicleRepository.count())
                .totalMechanics(mechanicRepository.findByActiveTrue().size())
                .availableMechanics(mechanicRepository.findByActiveTrueAndAvailableTrue().size())
                .topServices(topServices)
                .openComplaints(complaintRepository.countByStatus(ComplaintStatus.OPEN))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public RevenueReportResponse getRevenueReport(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) throw new BadRequestException("'from' date must be before 'to' date");

        List<RevenueReportResponse.DailyRevenue> dailyBreakdown = new ArrayList<>();
        BigDecimal totalRevenue = BigDecimal.ZERO;
        long totalBookings = 0;
        long completedBookings = 0;

        LocalDate cursor = from;
        while (!cursor.isAfter(to)) {
            BigDecimal dayRevenue = bookingRepository.dailyRevenue(cursor);
            if (dayRevenue == null) dayRevenue = BigDecimal.ZERO;

            long dayBookings = bookingRepository.countByDateRange(cursor, cursor);

            dailyBreakdown.add(RevenueReportResponse.DailyRevenue.builder()
                    .date(cursor)
                    .revenue(dayRevenue)
                    .bookingCount(dayBookings)
                    .build());

            totalRevenue = totalRevenue.add(dayRevenue);
            totalBookings += dayBookings;
            cursor = cursor.plusDays(1);
        }

        completedBookings = bookingRepository.findByDateRange(from, to).stream()
                .filter(b -> b.getStatus() == BookingStatus.COMPLETED).count();

        return RevenueReportResponse.builder()
                .from(from)
                .to(to)
                .totalRevenue(totalRevenue)
                .totalBookings(totalBookings)
                .completedBookings(completedBookings)
                .dailyBreakdown(dailyBreakdown)
                .build();
    }
}