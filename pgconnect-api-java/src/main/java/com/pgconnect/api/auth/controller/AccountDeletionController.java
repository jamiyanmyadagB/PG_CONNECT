package com.pgconnect.api.auth.controller;

import com.pgconnect.api.auth.repository.UserRepository;
import com.pgconnect.api.auth.service.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AccountDeletionController {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public AccountDeletionController(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    private String extractUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtService.parseAccessToken(token).getSubject();
    }

    @DeleteMapping("/me")
    public ResponseEntity<?> deleteAccount(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = extractUserId(authHeader);
            userRepository.deleteById(userId);
            return ResponseEntity.ok(Map.of("status", "deleted", "message", "Account deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                Map.of("error", Map.of("code", "DELETE_FAILED", "message", e.getMessage()))
            );
        }
    }
}