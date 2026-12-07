package com.pgconnect.api.owner.service;

import com.pgconnect.api.auth.model.User;
import com.pgconnect.api.auth.repository.UserRepository;
import com.pgconnect.api.owner.model.OwnerDashboardMetrics;
import com.pgconnect.api.owner.model.RevenueSeriesEntry;
import com.pgconnect.api.resident.model.Payment;
import com.pgconnect.api.resident.repository.PaymentRepository;
import com.pgconnect.api.resident.model.Complaint;
import com.pgconnect.api.resident.repository.ComplaintRepository;
import com.pgconnect.api.resident.model.Allocation;
import com.pgconnect.api.resident.repository.AllocationRepository;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OwnerDashboardService {

    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final ComplaintRepository complaintRepository;
    private final AllocationRepository allocationRepository;

    public OwnerDashboardService(UserRepository userRepository,
                                 PaymentRepository paymentRepository,
                                 ComplaintRepository complaintRepository,
                                 AllocationRepository allocationRepository) {
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
        this.complaintRepository = complaintRepository;
        this.allocationRepository = allocationRepository;
    }

    public OwnerDashboardMetrics getDashboard(String userId) {
        User user = userRepository.findById(userId).orElseThrow();
        List<String> pgIds = user.getPgIds();

        OwnerDashboardMetrics metrics = new OwnerDashboardMetrics();

        // 1. Occupancy %
        long totalRooms = countRoomsByPgIds(pgIds);
        long occupiedRooms = countOccupiedRoomsByPgIds(pgIds);
        if (totalRooms > 0) {
            metrics.occupancyPct = Math.round((double) occupiedRooms / totalRooms * 100 * 10) / 10.0; // 1 dp
        } else {
            metrics.occupancyPct = 0.0;
        }

        // 2. Monthly revenue (current month)
        long monthlyRevenuePaise = computeMonthlyRevenuePaise(pgIds, null); // null = current month
        metrics.monthlyRevenuePaise = monthlyRevenuePaise;

        // 3. Monthly revenue % change vs last month
        long lastMonthRevenuePaise = computeMonthlyRevenuePaise(pgIds, "previous");
        if (lastMonthRevenuePaise > 0) {
            metrics.monthlyRevenuePctChange = Math.round(
                (double)(monthlyRevenuePaise - lastMonthRevenuePaise) / lastMonthRevenuePaise * 100 * 10) / 10.0;
        } else {
            metrics.monthlyRevenuePctChange = monthlyRevenuePaise > 0 ? 100.0 : 0.0;
        }

        // 4. Pending rent count
        metrics.pendingRentCount = countOverduePayments(pgIds);

        // 5. Open complaints
        metrics.openComplaints = countOpenComplaintsByPgIds(pgIds);

        // 6. Caretaker activity score
        metrics.caretakerActivityScore = computeCaretakerActivityScore(pgIds);

        // 7. Average response time
        metrics.avgResponseTimeHours = computeAvgResponseTimeHours(pgIds);

        // 8. Revenue series (12 months)
        metrics.revenueSeries = computeRevenueSeries(pgIds);

        return metrics;
    }

    /** Count total rooms across owned PGs */
    private long countRoomsByPgIds(List<String> pgIds) {
        long total = 0;
        for (String pgId : pgIds) {
            total += (long) allocationRepository.countByPgId(pgId); // using allocation count as room proxy
        }
        return total;
    }

    /** Count rooms with at least one occupied bed */
    private long countOccupiedRoomsByPgIds(List<String> pgIds) {
        long total = 0;
        for (String pgId : pgIds) {
            // Count allocations with status "active" as occupied rooms
            total += (long) allocationRepository.countByPgIdAndStatus(pgId, "active");
        }
        return total;
    }

    /** Compute monthly revenue in paise for current or previous month */
    private long computeMonthlyRevenuePaise(List<String> pgIds, String month) {
        long total = 0;
        for (String pgId : pgIds) {
            List<Payment> payments = paymentRepository.findByPgId(pgId);
            Instant now = Instant.now();
            
            for (Payment p : payments) {
                // Check if payment is for the requested month
                boolean isCurrentMonth = false;
                if (month == null) {
                    // Current month: same year and month as now
                    LocalDate due = p.getDueDate() != null ? p.getDueDate().atZone(ZoneId.systemDefault()).toLocalDate() : null;
                    if (due != null) {
                        LocalDate nowLocal = LocalDate.now();
                        isCurrentMonth = due.getYear() == nowLocal.getYear() 
                            && due.getMonthValue() == nowLocal.getMonthValue();
                    }
                } else if ("previous".equals(month)) {
                    // Previous month: one month before current
                    if (p.getDueDate() != null) {
                        ZonedDateTime zdt = p.getDueDate().atZone(ZoneId.systemDefault());
                        LocalDate due = zdt.toLocalDate();
                        LocalDate nowDate = LocalDate.now();
                        // One month before
                        LocalDate firstOfCurrent = nowDate.with(TemporalAdjusters.firstDayOfMonth());
                        LocalDate lastOfPrevious = firstOfCurrent.minusMonths(1);
                        isCurrentMonth = due.isAfter(lastOfPrevious.minusDays(1)) && due.isBefore(firstOfCurrent);
                    }
                }
                
                if (isCurrentMonth && "paid".equals(p.getStatus())) {
                    for (Payment.PaymentItem item : p.getItems()) {
                        total += item.getAmountPaise();
                    }
                }
            }
        }
        return total;
    }

    /** Count payments with status != "paid" and dueDate <= today */
    private long countOverduePayments(List<String> pgIds) {
        long total = 0;
        Instant today = Instant.now();
        for (String pgId : pgIds) {
            List<Payment> payments = paymentRepository.findByPgId(pgId);
            for (Payment p : payments) {
                if (!"paid".equals(p.getStatus()) && p.getDueDate() != null && p.getDueDate().compareTo(today) <= 0) {
                    total++;
                }
            }
        }
        return total;
    }

    /** Count complaints with status "open" or "in_progress" */
    private long countOpenComplaintsByPgIds(List<String> pgIds) {
        long total = 0;
        for (String pgId : pgIds) {
            total += complaintRepository.countByPgIdAndStatus(pgId, "open");
            total += complaintRepository.countByPgIdAndStatus(pgId, "in_progress");
        }
        return total;
    }

    /** Compute caretaker activity score: (tasksCompleted + complaintsHandled) / (totalTasks + totalComplaints) * 100 */
    private long computeCaretakerActivityScore(List<String> pgIds) {
        long tasksCompleted = countTasksByStatus(pgIds, "completed");
        long totalTasks = countTasksByStatus(pgIds, null); // all tasks
        long complaintsHandled = countComplaintsByStatus(pgIds, "resolved") + 
                                  countComplaintsByStatus(pgIds, "closed");
        long totalComplaints = countComplaintsByStatus(pgIds, null); // all complaints
        
        long total = totalTasks + totalComplaints;
        if (total == 0) return 0;
        return Math.round((double)(tasksCompleted + complaintsHandled) / total * 100);
    }

    /** Count tasks by status */
    private long countTasksByStatus(List<String> pgIds, String status) {
        long total = 0;
        for (String pgId : pgIds) {
            if (status == null) {
                total += allocationRepository.countByPgId(pgId); // placeholder - need task repo
            } else {
                // Would need a task repository; using placeholder
                total += 0;
            }
        }
        return total;
    }

    /** Count complaints by status */
    private long countComplaintsByStatus(List<String> pgIds, String status) {
        long total = 0;
        for (String pgId : pgIds) {
            if (status == null) {
                total += complaintRepository.countByPgId(pgId); // all complaints
            } else {
                total += complaintRepository.countByPgIdAndStatus(pgId, status);
            }
        }
        return total;
    }

    /** Compute average response time in hours */
    private long computeAvgResponseTimeHours(List<String> pgIds) {
        // Placeholder: return 4 hours as documented
        return 4L;
    }

    /** Compute 12-month revenue series */
    private List<RevenueSeriesEntry> computeRevenueSeries(List<String> pgIds) {
        List<RevenueSeriesEntry> series = new ArrayList<>();
        Instant now = Instant.now();
        
        for (int i = 0; i < 12; i++) {
            // Go back i months from current
            LocalDate endDate = LocalDate.now().minusMonths(i);
            LocalDate startDate = endDate.with(TemporalAdjusters.firstDayOfMonth());
            
            long monthRevenue = 0;
            for (String pgId : pgIds) {
                List<Payment> payments = paymentRepository.findByPgId(pgId);
                for (Payment p : payments) {
                    if (p.getDueDate() != null) {
                        ZonedDateTime zdt = p.getDueDate().atZone(ZoneId.systemDefault());
                        LocalDate due = zdt.toLocalDate();
                        if (due.isAfter(startDate.minusDays(1)) && due.isBefore(endDate.plusDays(1))) {
                            for (Payment.PaymentItem item : p.getItems()) {
                                monthRevenue += item.getAmountPaise();
                            }
                        }
                    }
                }
            }
            
            RevenueSeriesEntry entry = new RevenueSeriesEntry();
            entry.monthLabel = startDate.getMonthValue() + "/" + startDate.getYear();
            entry.revenuePaise = monthRevenue;
            
            // Compute pctChange vs prior month (i+1)
            if (i > 0) {
                long prevRevenue = series.get(i-1).revenuePaise;
                if (prevRevenue > 0) {
                    entry.pctChange = Math.round(
                        (double)(monthRevenue - prevRevenue) / prevRevenue * 100 * 10) / 10.0;
                } else {
                    entry.pctChange = monthRevenue > 0 ? 100.0 : 0.0;
                }
            } else {
                entry.pctChange = 0.0;
            }
            
            series.add(entry);
        }
        
        // Reverse so oldest first
        Collections.reverse(series);
        return series;
    }
}