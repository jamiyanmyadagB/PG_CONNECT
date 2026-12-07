package com.pgconnect.api.caretaker.service;

import com.pgconnect.api.auth.model.User;
import com.pgconnect.api.auth.repository.UserRepository;
import com.pgconnect.api.caretaker.model.CaretakerDashboardMetrics;
import com.pgconnect.api.caretaker.model.PriorityItem;
import com.pgconnect.api.resident.model.Allocation;
import com.pgconnect.api.resident.model.Complaint;
import com.pgconnect.api.resident.model.Room;
import com.pgconnect.api.resident.repository.AllocationRepository;
import com.pgconnect.api.resident.repository.ComplaintRepository;
import com.pgconnect.api.resident.repository.RoomRepository;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class CaretakerDashboardService {

    private final UserRepository userRepository;
    private final AllocationRepository allocationRepository;
    private final ComplaintRepository complaintRepository;
    private final RoomRepository roomRepository;

    public CaretakerDashboardService(UserRepository userRepository,
                                    AllocationRepository allocationRepository,
                                    ComplaintRepository complaintRepository,
                                    RoomRepository roomRepository) {
        this.userRepository = userRepository;
        this.allocationRepository = allocationRepository;
        this.complaintRepository = complaintRepository;
        this.roomRepository = roomRepository;
    }

    public CaretakerDashboardMetrics getDashboard(String userId) {
        User user = userRepository.findById(userId).orElseThrow();
        List<String> pgIds = user.getPgIds();

        CaretakerDashboardMetrics metrics = new CaretakerDashboardMetrics();

        // Residents count: active allocations for caretaker's PGs
        int residentsCount = 0;
        for (String pgId : pgIds) {
            residentsCount += (int) allocationRepository.countByPgIdAndStatus(pgId, "active");
        }
        metrics.residentsCount = residentsCount;

        // Pending complaints (open + in progress; canonical statuses are open/in_progress/resolved/closed)
        int pendingComplaints = 0;
        for (String pgId : pgIds) {
            pendingComplaints += complaintRepository.countByPgIdAndStatus(pgId, "open");
            pendingComplaints += complaintRepository.countByPgIdAndStatus(pgId, "in_progress");
        }
        metrics.pendingComplaints = pendingComplaints;

        // Overdue payments (placeholder - needs payment repo)
        metrics.overduePayments = 0;

        // Cleaning tasks (placeholder - needs task repo)
        metrics.cleaningTasks = 0;

        // Occupied rooms & vacant beds, derived from the room/bed inventory
        int occupiedRooms = 0;
        int vacantBeds = 0;
        for (String pgId : pgIds) {
            List<Room> rooms = roomRepository.findByPgId(pgId);
            for (Room room : rooms) {
                if (room.getBeds() == null) continue;
                boolean roomOccupied = false;
                for (Room.Bed bed : room.getBeds()) {
                    if ("occupied".equals(bed.getStatus())) roomOccupied = true;
                    if ("available".equals(bed.getStatus())) vacantBeds++;
                }
                if (roomOccupied) occupiedRooms++;
            }
        }
        metrics.occupiedRooms = occupiedRooms;
        metrics.vacantBeds = vacantBeds;

        // Today's priority
        metrics.todayPriority = getPriorities(userId);

        return metrics;
    }

    public List<PriorityItem> getPriorities(String userId) {
        User user = userRepository.findById(userId).orElseThrow();
        List<String> pgIds = user.getPgIds();

        List<PriorityItem> items = new ArrayList<>();

        // Get pending complaints as priority items
        for (String pgId : pgIds) {
            List<Complaint> complaints = complaintRepository.findByPgIdAndStatus(pgId, "open");
            for (Complaint c : complaints) {
                PriorityItem item = new PriorityItem();
                item.id = c.getComplaintId();
                item.type = "complaint";
                item.title = c.getDescription();
                item.urgency = c.getPriority();
                item.reason = String.format("Complaint #%s pending", c.getComplaintId());
                item.createdAt = c.getCreatedAt() != null ? c.getCreatedAt().toString() : "";
                items.add(item);
            }
        }

        return items;
    }
}