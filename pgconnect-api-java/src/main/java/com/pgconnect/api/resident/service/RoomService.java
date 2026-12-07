package com.pgconnect.api.resident.service;

import com.pgconnect.api.resident.model.Room;
import com.pgconnect.api.resident.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public List<Room> listRooms(String pgId) {
        return roomRepository.findByPgId(pgId);
    }

    public Room getRoom(String roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));
    }

    public Room createRoom(String pgId, String roomNumber, String floor, String type,
                           List<String> amenities, List<Room.Bed> beds) {
        Room room = new Room(pgId, roomNumber, floor, type, amenities, beds);
        return roomRepository.save(room);
    }

    public Room updateRoom(String roomId, String roomNumber, String floor, String type,
                           List<String> amenities, List<Room.Bed> beds) {
        Room room = getRoom(roomId);
        if (roomNumber != null) room.setRoomNumber(roomNumber);
        if (floor != null) room.setFloor(floor);
        if (type != null) room.setType(type);
        if (amenities != null) room.setAmenities(amenities);
        if (beds != null) room.setBeds(beds);
        room.setUpdatedAt(java.time.Instant.now());
        return roomRepository.save(room);
    }

    public void deleteRoom(String roomId) {
        if (!roomRepository.existsById(roomId)) {
            throw new RuntimeException("Room not found");
        }
        roomRepository.deleteById(roomId);
    }

    public Room updateBedStatus(String roomId, String bedLabel, String status, String residentId) {
        Room room = getRoom(roomId);
        List<Room.Bed> beds = room.getBeds();
        if (beds == null) {
            throw new RuntimeException("No beds in room");
        }
        Optional<Room.Bed> bedOpt = beds.stream()
                .filter(b -> bedLabel.equals(b.getLabel())).findFirst();
        if (bedOpt.isEmpty()) {
            throw new RuntimeException("Bed not found: " + bedLabel);
        }
        Room.Bed bed = bedOpt.get();
        bed.setStatus(status);
        bed.setResidentId(residentId);
        room.setUpdatedAt(java.time.Instant.now());
        return roomRepository.save(room);
    }
}
