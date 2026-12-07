package com.pgconnect.api.owner.controller;

import com.pgconnect.api.auth.service.JwtService;
import com.pgconnect.api.owner.model.OwnerDashboardMetrics;
import com.pgconnect.api.owner.service.OwnerDashboardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class OwnerDashboardController {

    private final JwtService jwtService;
    private final OwnerDashboardService ownerDashboardService;

    public OwnerDashboardController(JwtService jwtService, OwnerDashboardService ownerDashboardService) {
        this.jwtService = jwtService;
        this.ownerDashboardService = ownerDashboardService;
    }

    private String getUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtService.parseAccessToken(token).getSubject();
    }

    @GetMapping("/dashboard/owner")
    public ResponseEntity<?> getDashboard(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = getUserId(authHeader);
            OwnerDashboardMetrics metrics = ownerDashboardService.getDashboard(userId);
            return ResponseEntity.ok(metrics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage()))
            );
        }
    }
}