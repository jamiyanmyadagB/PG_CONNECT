package com.pgconnect.api.resident.service;

import com.pgconnect.api.auth.model.User;
import com.pgconnect.api.auth.repository.UserRepository;
import com.pgconnect.api.resident.model.Allocation;
import com.pgconnect.api.resident.model.Room;
import com.pgconnect.api.resident.repository.AllocationRepository;
import com.pgconnect.api.resident.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class AllocationService {

    private final AllocationRepository allocationRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public AllocationService(AllocationRepository allocationRepository,
                             RoomRepository roomRepository,
                             UserRepository userRepository) {
        this.allocationRepository = allocationRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
    }

    public List<Allocation> listAllocations(String pgId) {
        return allocationRepository.findByPgId(pgId);
    }

    public Allocation getActiveAllocation(String residentId) {
        return allocationRepository.findFirstByResidentIdAndStatusOrderByStartDateDesc(residentId, "active").orElse(null);
    }

    public Allocation checkIn(String residentId, String pgId, String roomId, String bedLabel,
                              long rentPaise, long depositPaise) {
        // Atomic bed claim: bed must be available
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));
        List<Room.Bed> beds = room.getBeds();
        if (beds == null) throw new RuntimeException("No beds in room");
        Room.Bed bed = beds.stream().filter(b -> bedLabel.equals(b.getLabel())).findFirst()
                .orElseThrow(() -> new RuntimeException("Bed not found: " + bedLabel));
        if (!"available".equals(bed.getStatus())) {
            throw new RuntimeException("Bed not available");
        }
        // Mark bed occupied
        bed.setStatus("occupied");
        bed.setResidentId(residentId);
        room.setUpdatedAt(Instant.now());
        roomRepository.save(room);

        Allocation allocation = new Allocation(residentId, pgId, roomId, bedLabel, rentPaise, depositPaise, Instant.now());
        Allocation saved = allocationRepository.save(allocation);

        // Activate the resident so their dashboard (and login routing) leaves PENDING_ALLOCATION.
        userRepository.findById(residentId).ifPresent(user -> {
            user.setStatus("ACTIVE");
            user.setPgId(pgId);
            if (!user.getPgIds().contains(pgId)) user.getPgIds().add(pgId);
            userRepository.save(user);
        });

        return saved;
    }

    public Allocation checkOut(String allocationId) {
        Allocation allocation = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new RuntimeException("Allocation not found"));
        if (!"active".equals(allocation.getStatus())) {
            throw new RuntimeException("Allocation not active");
        }
        allocation.setStatus("ended");
        allocation.setEndDate(Instant.now());
        allocation.setUpdatedAt(Instant.now());

        // Free the bed
        roomRepository.findById(allocation.getRoomId()).ifPresent(room -> {
            List<Room.Bed> beds = room.getBeds();
            if (beds != null) {
                beds.stream().filter(b -> allocation.getBedLabel().equals(b.getLabel()))
                        .forEach(b -> { b.setStatus("available"); b.setResidentId(null); });
                room.setUpdatedAt(Instant.now());
                roomRepository.save(room);
            }
        });

        return allocationRepository.save(allocation);
    }
}
