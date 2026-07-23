package vrms.project.ApiResponse;



import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {

    // Users
    private long totalCustomers;
    private long activeCustomers;

    // Bookings
    private long totalBookings;
    private long todayBookings;
    private long pendingBookings;
    private long inProgressBookings;
    private long completedBookings;
    private long cancelledBookings;

    // Revenue
    private BigDecimal todayRevenue;
    private BigDecimal monthlyRevenue;
    private BigDecimal totalRevenue;

    // Vehicles
    private long totalVehicles;

    // Mechanics
    private long totalMechanics;
    private long availableMechanics;

    // Top services
    private List<ServiceUsageResponse> topServices;

    // Complaints
    private long openComplaints;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServiceUsageResponse {
        private String serviceName;
        private long bookingCount;
    }
}