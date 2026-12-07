package com.pgconnect.api.feedback.controller;

import com.pgconnect.api.auth.model.User;
import com.pgconnect.api.auth.repository.UserRepository;
import com.pgconnect.api.auth.service.JwtService;
import com.pgconnect.api.feedback.model.ResidentFeedback;
import com.pgconnect.api.feedback.repository.ResidentFeedbackRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/feedback")
public class ResidentFeedbackController {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final ResidentFeedbackRepository feedbackRepository;

    public ResidentFeedbackController(JwtService jwtService,
                                      UserRepository userRepository,
                                      ResidentFeedbackRepository feedbackRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.feedbackRepository = feedbackRepository;
    }

    private String getUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtService.parseAccessToken(token).getSubject();
    }

    @PostMapping
    public ResponseEntity<?> submit(@RequestHeader("Authorization") String authHeader,
                                    @RequestParam(defaultValue = "feedback") String kind,
                                    @RequestParam(defaultValue = "0") int rating,
                                    @RequestParam(required = false) String message) {
        try {
            String userId = getUserId(authHeader);
            User user = userRepository.findById(userId).orElseThrow();
            String normalizedKind = "hygiene".equalsIgnoreCase(kind) ? "hygiene" : "feedback";
            int normalizedRating = 0;
            if ("hygiene".equals(normalizedKind)) {
                if (rating < 1 || rating > 5) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                            Map.of("error", Map.of("code", "BAD_REQUEST", "message", "rating must be 1-5"))
                    );
                }
                normalizedRating = rating;
            } else if (message == null || message.isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                        Map.of("error", Map.of("code", "BAD_REQUEST", "message", "message is required"))
                );
            }
            ResidentFeedback saved = feedbackRepository.save(
                    new ResidentFeedback(userId, user.getPgId(), normalizedKind, normalizedRating, message)
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage()))
            );
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> myFeedback(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = getUserId(authHeader);
            List<ResidentFeedback> mine = feedbackRepository.findByUserIdOrderByCreatedAtDesc(userId);
            return ResponseEntity.ok(mine);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage()))
            );
        }
    }
}
