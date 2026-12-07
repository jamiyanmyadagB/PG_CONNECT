package com.pgconnect.api.resident.controller;

import com.pgconnect.api.auth.service.JwtService;
import com.pgconnect.api.resident.model.Room;
import com.pgconnect.api.resident.service.RoomService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class RoomController {

    private final JwtService jwtService;
    private final RoomService roomService;

    public RoomController(JwtService jwtService, RoomService roomService) {
        this.jwtService = jwtService;
        this.roomService = roomService;
    }

    private String extractUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtService.parseAccessToken(token).getSubject();
    }

    @GetMapping("/pgs/{pgId}/rooms")
    public ResponseEntity<?> listRooms(@RequestHeader("Authorization") String authHeader,
                                      @PathVariable String pgId) {
        try {
            extractUserId(authHeader);
            return ResponseEntity.ok(roomService.listRooms(pgId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage())));
        }
    }

    @PostMapping("/pgs/{pgId}/rooms")
    public ResponseEntity<?> createRoom(@RequestHeader("Authorization") String authHeader,
                                       @PathVariable String pgId,
                                       @RequestBody CreateRoomRequest req) {
        try {
            extractUserId(authHeader);
            Room room = roomService.createRoom(pgId, req.roomNumber(), req.floor(), req.type(),
                    req.amenities(), req.beds());
            return ResponseEntity.status(HttpStatus.CREATED).body(room);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("error", Map.of("code", "BAD_REQUEST", "message", e.getMessage())));
        }
    }

    @GetMapping("/pgs/{pgId}/rooms/{roomId}")
    public ResponseEntity<?> getRoom(@RequestHeader("Authorization") String authHeader,
                                    @PathVariable String pgId,
                                    @PathVariable String roomId) {
        try {
            extractUserId(authHeader);
            return ResponseEntity.ok(roomService.getRoom(roomId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("error", Map.of("code", "NOT_FOUND", "message", e.getMessage())));
        }
    }

    @PutMapping("/pgs/{pgId}/rooms/{roomId}")
    public ResponseEntity<?> updateRoom(@RequestHeader("Authorization") String authHeader,
                                       @PathVariable String pgId,
                                       @PathVariable String roomId,
                                       @RequestBody UpdateRoomRequest req) {
        try {
            extractUserId(authHeader);
            Room room = roomService.updateRoom(roomId, req.roomNumber(), req.floor(), req.type(),
                    req.amenities(), req.beds());
            return ResponseEntity.ok(room);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("error", Map.of("code", "BAD_REQUEST", "message", e.getMessage())));
        }
    }

    @DeleteMapping("/pgs/{pgId}/rooms/{roomId}")
    public ResponseEntity<?> deleteRoom(@RequestHeader("Authorization") String authHeader,
                                       @PathVariable String pgId,
                                       @PathVariable String roomId) {
        try {
            extractUserId(authHeader);
            roomService.deleteRoom(roomId);
            return ResponseEntity.ok(Map.of("status", "deleted"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("error", Map.of("code", "NOT_FOUND", "message", e.getMessage())));
        }
    }

    @PatchMapping("/pgs/{pgId}/rooms/{roomId}/beds/{bedLabel}")
    public ResponseEntity<?> updateBed(@RequestHeader("Authorization") String authHeader,
                                     @PathVariable String pgId,
                                     @PathVariable String roomId,
                                     @PathVariable String bedLabel,
                                     @RequestBody UpdateBedRequest req) {
        try {
            extractUserId(authHeader);
            Room room = roomService.updateBedStatus(roomId, bedLabel, req.status(), req.residentId());
            return ResponseEntity.ok(room);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("error", Map.of("code", "BAD_REQUEST", "message", e.getMessage())));
        }
    }

    // --- DTOs ---

    public record CreateRoomRequest(String roomNumber, String floor, String type,
                                    List<String> amenities, List<Room.Bed> beds) {}

    public record UpdateRoomRequest(String roomNumber, String floor, String type,
                                    List<String> amenities, List<Room.Bed> beds) {}

    public record UpdateBedRequest(String status, String residentId) {}
}
