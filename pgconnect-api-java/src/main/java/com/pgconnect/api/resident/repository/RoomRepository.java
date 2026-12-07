package com.pgconnect.api.resident.repository;

import com.pgconnect.api.resident.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, String> {
    List<Room> findByPgId(String pgId);
}