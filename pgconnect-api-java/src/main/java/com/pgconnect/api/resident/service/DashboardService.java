package com.pgconnect.api.resident.service;

import com.pgconnect.api.auth.model.User;
import com.pgconnect.api.auth.repository.UserRepository;
import com.pgconnect.api.auth.repository.PgRepository;
import com.pgconnect.api.resident.model.Allocation;
import com.pgconnect.api.resident.model.Payment;
import com.pgconnect.api.resident.model.Room;
import com.pgconnect.api.resident.repository.AllocationRepository;
import com.pgconnect.api.resident.repository.PaymentRepository;
import com.pgconnect.api.resident.repository.RoomRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final PgRepository pgRepository;
    private final AllocationRepository allocationRepository;
    private final PaymentRepository paymentRepository;
    private final RoomRepository roomRepository;

    public DashboardService(UserRepository userRepository,
                            PgRepository pgRepository,
                            AllocationRepository allocationRepository,
                            PaymentRepository paymentRepository,
                            RoomRepository roomRepository) {
        this.userRepository = userRepository;
        this.pgRepository = pgRepository;
        this.allocationRepository = allocationRepository;
        this.paymentRepository = paymentRepository;
        this.roomRepository = roomRepository;
    }

    public Map<String, Object> getResidentDashboard(String userId) {
        User user = userRepository.findById(userId).orElseThrow();
        String pgId = user.getPgId();

        // Allocation info (look up by resident even when pgId is unset, so seeded data shows)
        Allocation allocation = allocationRepository.findFirstByResidentIdAndStatusOrderByStartDateDesc(userId, "active").orElse(null);
        if (pgId == null && allocation != null) {
            pgId = allocation.getPgId();
        }

        // PG info
        String pgName = "";
        if (pgId != null) {
            var pg = pgRepository.findById(pgId);
            pgName = pg.map(p -> p.getName()).orElse("");
        }

        // Room info
        String roomNumber = "";
        String bedLabel = "";
        if (allocation != null) {
            var room = roomRepository.findById(allocation.getRoomId());
            if (room.isPresent()) {
                roomNumber = room.get().getRoomNumber();
            }
            bedLabel = allocation.getBedLabel();
        }

        // Payment info (rent due)
        Payment payment = null;
        if (pgId != null) {
            payment = paymentRepository.findByResidentIdAndPgId(userId, pgId).orElse(null);
        }

        long rentDuePaise = 0;
        String paymentStatus = "none";
        String period = "";
        if (payment != null) {
            rentDuePaise = payment.getTotalPaise();
            paymentStatus = payment.getStatus();
            period = payment.getPeriod();
        }

        return Map.of(
            "greeting", "Hello, " + (user.getEmail().split("@")[0]),
            "pgName", pgName,
            "roomNumber", roomNumber,
            "bedLabel", bedLabel,
            "rentDuePaise", rentDuePaise,
            "paymentStatus", paymentStatus,
            "paymentPeriod", period,
            "allocationStatus", user.getStatus()
        );
    }

    public Map<String, Object> getMyRoom(String userId) {
        User user = userRepository.findById(userId).orElseThrow();

        Allocation allocation = allocationRepository.findFirstByResidentIdAndStatusOrderByStartDateDesc(userId, "active").orElse(null);

        if (allocation == null) {
            return Map.of("hasAllocation", false);
        }

        // Room info
        Room room = roomRepository.findById(allocation.getRoomId()).orElse(null);
        String roomNumber = room != null ? room.getRoomNumber() : "";
        String floor = room != null ? room.getFloor() : "";
        String type = room != null ? room.getType() : "";
        List<String> amenities = room != null ? room.getAmenities() : List.of();

        // Roommates (first names only)
        String allocBedLabel = allocation.getBedLabel();
        List<String> roommateNames = List.of();
        if (room != null) {
            roommateNames = room.getBeds().stream()
                .filter(b -> "occupied".equals(b.getStatus()) && !allocBedLabel.equals(b.getLabel()))
                .map(b -> {
                    if (b.getResidentId() != null) {
                        User roommate = userRepository.findById(b.getResidentId()).orElse(null);
                        if (roommate != null) {
                            String email = roommate.getEmail();
                            String name = email.split("@")[0];
                            return name.substring(0, 1).toUpperCase() + name.substring(1);
                        }
                    }
                    return "Resident";
                })
                .toList();
        }

        return Map.of(
            "hasAllocation", true,
            "roomNumber", roomNumber,
            "floor", floor,
            "type", type,
            "bedLabel", allocation.getBedLabel(),
            "amenities", amenities,
            "roommates", roommateNames,
            "rentPaise", allocation.getRentPaise(),
            "depositPaise", allocation.getDepositPaise(),
            "startDate", allocation.getStartDate().toString()
        );
    }
}