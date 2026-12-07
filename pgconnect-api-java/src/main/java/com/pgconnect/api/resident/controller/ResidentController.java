package com.pgconnect.api.resident.controller;

import com.pgconnect.api.auth.service.JwtService;
import com.pgconnect.api.resident.service.DashboardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ResidentController {

    private final JwtService jwtService;
    private final DashboardService dashboardService;

    public ResidentController(JwtService jwtService, DashboardService dashboardService) {
        this.jwtService = jwtService;
        this.dashboardService = dashboardService;
    }

    private String getUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtService.parseAccessToken(token).getSubject();
    }

    @GetMapping("/dashboard/resident")
    public ResponseEntity<?> getDashboard(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = getUserId(authHeader);
            return ResponseEntity.ok(dashboardService.getResidentDashboard(userId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage()))
            );
        }
    }

    @GetMapping("/me/room")
    public ResponseEntity<?> getMyRoom(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = getUserId(authHeader);
            return ResponseEntity.ok(dashboardService.getMyRoom(userId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage()))
            );
        }
    }
}