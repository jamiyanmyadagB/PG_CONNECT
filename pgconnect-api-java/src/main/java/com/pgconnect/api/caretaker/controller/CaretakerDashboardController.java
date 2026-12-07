package com.pgconnect.api.caretaker.controller;

import com.pgconnect.api.auth.service.JwtService;
import com.pgconnect.api.caretaker.model.CaretakerDashboardMetrics;
import com.pgconnect.api.caretaker.service.CaretakerDashboardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class CaretakerDashboardController {

    private final JwtService jwtService;
    private final CaretakerDashboardService caretakerDashboardService;

    public CaretakerDashboardController(JwtService jwtService, CaretakerDashboardService caretakerDashboardService) {
        this.jwtService = jwtService;
        this.caretakerDashboardService = caretakerDashboardService;
    }

    private String getUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtService.parseAccessToken(token).getSubject();
    }

    @GetMapping("/dashboard/caretaker")
    public ResponseEntity<?> getDashboard(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = getUserId(authHeader);
            CaretakerDashboardMetrics metrics = caretakerDashboardService.getDashboard(userId);
            return ResponseEntity.ok(metrics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage()))
            );
        }
    }

    @GetMapping("/ai/priorities")
    public ResponseEntity<?> getPriorities(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = getUserId(authHeader);
            return ResponseEntity.ok(caretakerDashboardService.getPriorities(userId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage()))
            );
        }
    }
}