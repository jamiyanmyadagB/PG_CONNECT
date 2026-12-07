package com.pgconnect.api.resident.controller;

import com.pgconnect.api.auth.service.JwtService;
import com.pgconnect.api.resident.model.Allocation;
import com.pgconnect.api.resident.service.AllocationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AllocationController {

    private final JwtService jwtService;
    private final AllocationService allocationService;

    public AllocationController(JwtService jwtService, AllocationService allocationService) {
        this.jwtService = jwtService;
        this.allocationService = allocationService;
    }

    private String extractUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtService.parseAccessToken(token).getSubject();
    }

    @GetMapping("/pgs/{pgId}/allocations")
    public ResponseEntity<?> listAllocations(@RequestHeader("Authorization") String authHeader,
                                            @PathVariable String pgId) {
        try {
            extractUserId(authHeader);
            return ResponseEntity.ok(allocationService.listAllocations(pgId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage())));
        }
    }

    @PostMapping("/pgs/{pgId}/allocations")
    public ResponseEntity<?> checkIn(@RequestHeader("Authorization") String authHeader,
                                    @PathVariable String pgId,
                                    @RequestBody CheckInRequest req) {
        try {
            extractUserId(authHeader);
            Allocation alloc = allocationService.checkIn(req.residentId(), pgId, req.roomId(),
                    req.bedLabel(), req.rentPaise(), req.depositPaise());
            return ResponseEntity.status(HttpStatus.CREATED).body(alloc);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("error", Map.of("code", "BAD_REQUEST", "message", e.getMessage())));
        }
    }

    @PostMapping("/pgs/{pgId}/allocations/{allocationId}/checkout")
    public ResponseEntity<?> checkOut(@RequestHeader("Authorization") String authHeader,
                                     @PathVariable String pgId,
                                     @PathVariable String allocationId) {
        try {
            extractUserId(authHeader);
            Allocation alloc = allocationService.checkOut(allocationId);
            return ResponseEntity.ok(alloc);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("error", Map.of("code", "BAD_REQUEST", "message", e.getMessage())));
        }
    }

    @GetMapping("/allocations/me")
    public ResponseEntity<?> myAllocation(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = extractUserId(authHeader);
            Allocation alloc = allocationService.getActiveAllocation(userId);
            if (alloc == null) {
                return ResponseEntity.ok(Map.of("hasAllocation", false));
            }
            return ResponseEntity.ok(alloc);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage())));
        }
    }

    public record CheckInRequest(String residentId, String roomId, String bedLabel,
                                 long rentPaise, long depositPaise) {}
}
