package com.pgconnect.api.notification.controller;

import com.pgconnect.api.auth.service.JwtService;
import com.pgconnect.api.notification.model.Notification;
import com.pgconnect.api.notification.repository.NotificationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final JwtService jwtService;
    private final NotificationRepository notificationRepository;

    public NotificationController(JwtService jwtService, NotificationRepository notificationRepository) {
        this.jwtService = jwtService;
        this.notificationRepository = notificationRepository;
    }

    private String getUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtService.parseAccessToken(token).getSubject();
    }

    @GetMapping
    public ResponseEntity<?> getNotifications(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = getUserId(authHeader);
            List<Notification> notifications = notificationRepository.findByUserId(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage()))
            );
        }
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<?> markRead(@RequestHeader("Authorization") String authHeader,
                                    @PathVariable String id) {
        try {
            String userId = getUserId(authHeader);
            var notif = notificationRepository.findById(id).orElse(null);
            if (notif == null || !notif.getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("error", Map.of("code", "NOT_FOUND", "message", "Notification not found"))
                );
            }
            notif.setRead(true);
            notif.setReadAt(java.time.Instant.now());
            notificationRepository.save(notif);
            return ResponseEntity.ok(Map.of("message", "Marked as read"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage()))
            );
        }
    }

    @PostMapping("/read-all")
    public ResponseEntity<?> markAllRead(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = getUserId(authHeader);
            List<Notification> unread = notificationRepository.findByUserIdAndRead(userId, false);
            for (var n : unread) {
                n.setRead(true);
                n.setReadAt(java.time.Instant.now());
                notificationRepository.save(n);
            }
            return ResponseEntity.ok(Map.of("marked", unread.size()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage()))
            );
        }
    }
}