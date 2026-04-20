package com.cognizant.report.service;

import com.cognizant.report.client.*;
import com.cognizant.report.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserClient userClient;
    private final SiteClient siteClient;
    private final EventClient eventClient;
    private final ProgramClient programClient;
    private final ComplianceClient complianceClient;
    private final BookingClient bookingClient;
    private final NotificationClient notificationClient;

    @Override
    public DashboardDTO getDashboardMetrics(String role, Long userId) {
        UserDTO user = userClient.getUserById(userId);
        if (user == null) {
            throw new RuntimeException("User not found with ID: " + userId);
        }

        // SECURITY: Verify Role
        String dbRole = user.getRole().name().toUpperCase(); 
        if (!dbRole.equals(role.toUpperCase())) {
            throw new IllegalArgumentException("Access Denied: Role mismatch");
        }

        Map<String, Object> metrics = new LinkedHashMap<>();

        // 1. Fetch data for calculations
        List<SiteDTO> allSites = siteClient.getAllSites();
        List<EventDTO> allEvents = eventClient.getAllEvents();
        List<NotificationDTO> unreadNotifications = notificationClient.getUnreadNotifications(userId);
        List<BookingDTO> allBookings = bookingClient.getAllBookings();

        // 2. COMMON DATA
        long totalS = allSites.size();
        long activeS = allSites.stream().filter(s -> "ACTIVE".equalsIgnoreCase(s.getStatus())).count();
        long unreadCount = unreadNotifications.size();

        metrics.put("totalHeritageSites", totalS);
        metrics.put("siteActivityPct", calculatePercentage(activeS, totalS) + "%");
        metrics.put("activeEvents", allEvents.stream().filter(e -> "ACTIVE".equalsIgnoreCase(e.getStatus())).count());

        // 3. ROLE-SPECIFIC DATA
        switch (dbRole) {
            case "TOURIST":
                List<BookingDTO> myBookings = allBookings.stream()
                        .filter(b -> b.getTouristId() != null && b.getTouristId().equals(userId))
                        .toList();
                long totalB = myBookings.size();
                long doneB = myBookings.stream().filter(b -> "COMPLETED".equalsIgnoreCase(b.getStatus())).count();
              
                metrics.put("tripCompletionRate", calculatePercentage(doneB, totalB) + "%");
                metrics.put("upcomingEvents", myBookings.stream().filter(b -> "CONFIRMED".equalsIgnoreCase(b.getStatus())).count());
                break;

            default:
                // INTERNAL ROLES
                metrics.put("totalUsers", userClient.getAllUsers().size());
                metrics.put("totalEvents", totalS);
                metrics.put("totalBookings", allBookings.size());

                if ("OFFICER".equals(dbRole)) {
                    metrics.put("pendingApprovals", allBookings.stream().filter(b -> "PENDING".equalsIgnoreCase(b.getStatus())).count());
                    // Note: Document verification count would need a DocumentClient. 
                    // For now, setting to 0 or omitting if no client available.
                    metrics.put("docsToVerify", 0); 
                } 
                else if ("MANAGER".equals(dbRole) || "ADMIN".equals(dbRole)) {
                    List<ProgramDTO> allPrograms = programClient.getAllPrograms();
                    double totalBudget = allPrograms.stream().mapToDouble(p -> p.getBudget() != null ? p.getBudget() : 0.0).sum();
                    metrics.put("totalBudget", "₹" + totalBudget);
                    metrics.put("activePrograms", allPrograms.stream().filter(p -> "ACTIVE".equalsIgnoreCase(p.getStatus())).count());
                } 
                else if ("COMPLIANCE".equals(dbRole) || "AUDITOR".equals(dbRole)) {
                    List<ComplianceDTO> allCompliance = complianceClient.getAllComplianceRecords();
                    metrics.put("policyViolations", allCompliance.stream().filter(c -> "FAIL".equalsIgnoreCase(c.getResult())).count());
                    metrics.put("pendingAudits", allCompliance.stream().filter(c -> "PENDING".equalsIgnoreCase(c.getResult())).count());
                }
                break;
        }

        return DashboardDTO.builder()
                .role(dbRole)
                .userId(userId)
                .userName(user.getName())
                .metrics(metrics)
                .unreadNotifications(unreadCount)
                .build();
    }

    private double calculatePercentage(long part, long total) {
        if (total <= 0) return 0.0;
        return Math.round((double) part / total * 100.0 * 10.0) / 10.0;
    }
}
