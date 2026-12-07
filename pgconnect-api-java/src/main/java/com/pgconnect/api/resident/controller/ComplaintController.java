package com.pgconnect.api.resident.controller;

import com.pgconnect.api.ai.AiClient;
import com.pgconnect.api.ai.AiResponse;
import com.pgconnect.api.auth.model.User;
import com.pgconnect.api.auth.repository.UserRepository;
import com.pgconnect.api.auth.service.JwtService;
import com.pgconnect.api.resident.model.Complaint;
import com.pgconnect.api.resident.repository.ComplaintRepository;
import com.pgconnect.api.resident.service.ComplaintService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ComplaintController {

    private final JwtService jwtService;
    private final ComplaintRepository complaintRepository;
    private final ComplaintService complaintService;
    private final UserRepository userRepository;

    public ComplaintController(JwtService jwtService,
                               ComplaintRepository complaintRepository,
                               ComplaintService complaintService,
                               UserRepository userRepository) {
        this.jwtService = jwtService;
        this.complaintRepository = complaintRepository;
        this.complaintService = complaintService;
        this.userRepository = userRepository;
    }

    private String extractUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtService.parseAccessToken(token).getSubject();
    }

    @PostMapping("/complaints")
    public ResponseEntity<?> raiseComplaint(@RequestHeader("Authorization") String authHeader,
                                          @RequestParam String description,
                                          @RequestParam(defaultValue = "medium") String priority,
                                          @RequestParam(required = false) String mediaUrl) {
        try {
            String userId = extractUserId(authHeader);
            Complaint complaint = complaintService.createComplaint(userId, description, priority, mediaUrl);
            return ResponseEntity.status(HttpStatus.CREATED).body(complaint);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("error", Map.of("code", "BAD_REQUEST", "message", e.getMessage()))
            );
        }
    }

    @GetMapping("/complaints")
    public ResponseEntity<?> getComplaints(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = extractUserId(authHeader);
            return ResponseEntity.ok(complaintService.getComplaintsByUser(userId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage()))
            );
        }
    }

    /** Caretaker/owner view: every complaint in the PGs they manage. */
    @GetMapping("/complaints/pg")
    public ResponseEntity<?> getManagedComplaints(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = extractUserId(authHeader);
            User user = userRepository.findById(userId).orElseThrow();
            return ResponseEntity.ok(complaintService.getComplaintsForManagedPgs(user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage()))
            );
        }
    }

    /** Caretaker action: set the assigned priority and/or status of a resident complaint. */
    @PatchMapping("/complaints/{complaintId}/manage")
    public ResponseEntity<?> manageComplaint(@RequestHeader("Authorization") String authHeader,
                                             @PathVariable String complaintId,
                                             @RequestParam(required = false) String priority,
                                             @RequestParam(required = false) String status) {
        try {
            String userId = extractUserId(authHeader);
            User user = userRepository.findById(userId).orElseThrow();
            return ResponseEntity.ok(complaintService.manageComplaint(complaintId, user, priority, status));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("error", Map.of("code", "BAD_REQUEST", "message", e.getMessage()))
            );
        }
    }

    @GetMapping("/complaints/{complaintId}")
    public ResponseEntity<?> getComplaintDetail(@RequestHeader("Authorization") String authHeader,
                                              @PathVariable String complaintId) {
        try {
            String userId = extractUserId(authHeader);
            return ResponseEntity.ok(complaintService.getComplaintById(complaintId, userId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("error", Map.of("code", "NOT_FOUND", "message", e.getMessage()))
            );
        }
    }

    @PostMapping("/complaints/{complaintId}/read")
    public ResponseEntity<?> markComplaintRead(@RequestHeader("Authorization") String authHeader,
                                              @PathVariable String complaintId) {
        try {
            String userId = extractUserId(authHeader);
            complaintService.markAsRead(complaintId, userId);
            return ResponseEntity.ok(Map.of("status", "read"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("error", Map.of("code", "NOT_FOUND", "message", e.getMessage()))
            );
        }
    }

    @PostMapping("/complaints/{complaintId}/comments")
    public ResponseEntity<?> addComment(@RequestHeader("Authorization") String authHeader,
                                      @PathVariable String complaintId,
                                      @RequestParam String comment) {
        try {
            String userId = extractUserId(authHeader);
            complaintService.addComment(complaintId, userId, comment);
            return ResponseEntity.ok(Map.of("status", "comment_added"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("error", Map.of("code", "BAD_REQUEST", "message", e.getMessage()))
            );
        }
    }


    @PostMapping("/media/sign")
    public ResponseEntity<?> getMediaSignUrl(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = extractUserId(authHeader);
            String signUrl = complaintService.getSignUrl(userId);
            return ResponseEntity.ok(Map.of("signUrl", signUrl));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage()))
            );
        }
    }
}