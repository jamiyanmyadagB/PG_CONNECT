package com.pgconnect.api.visitor.controller;

import com.pgconnect.api.auth.service.JwtService;
import com.pgconnect.api.visitor.model.Visitor;
import com.pgconnect.api.visitor.repository.VisitorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;

@RestController
@RequestMapping("/api/v1")
public class VisitorController {

    private final JwtService jwtService;
    private final VisitorRepository visitorRepository;

    public VisitorController(JwtService jwtService, VisitorRepository visitorRepository) {
        this.jwtService = jwtService;
        this.visitorRepository = visitorRepository;
    }

    private String extractUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtService.parseAccessToken(token).getSubject();
    }

    @PostMapping("/visitors")
    public ResponseEntity<Visitor> preRegisterVisitor(@RequestHeader("Authorization") String authHeader,
                                             @RequestParam String visitorName,
                                             @RequestParam String purpose,
                                             @RequestParam(required = false) String expectedAt) {
        try {
            String userId = extractUserId(authHeader);
            Visitor visitor = new Visitor(userId, null, visitorName, purpose,
                    expectedAt != null ? Instant.parse(expectedAt) : Instant.now());
            visitorRepository.save(visitor);
            return ResponseEntity.status(HttpStatus.CREATED).body(visitor);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @GetMapping("/visitors")
    public ResponseEntity<java.util.List<Visitor>> getVisitors(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = extractUserId(authHeader);
            return ResponseEntity.ok(visitorRepository.findByResidentId(userId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(java.util.Collections.emptyList());
        }
    }

    @PostMapping("/visitors/{passCode}/checkin")
    public ResponseEntity<Visitor> checkIn(@RequestHeader("Authorization") String authHeader,
                                    @PathVariable String passCode) {
        try {
            String userId = extractUserId(authHeader);
            return visitorRepository.findByPassCode(passCode)
                    .map(visitor -> {
                        visitor.setStatus("checked_in");
                        visitor.setCheckInAt(Instant.now());
                        visitorRepository.save(visitor);
                        return visitor;
                    })
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("/visitors/{passCode}/checkout")
    public ResponseEntity<Visitor> checkOut(@RequestHeader("Authorization") String authHeader,
                                    @PathVariable String passCode) {
        try {
            String userId = extractUserId(authHeader);
            return visitorRepository.findByPassCode(passCode)
                    .map(visitor -> {
                        visitor.setStatus("checked_out");
                        visitor.setCheckOutAt(Instant.now());
                        visitorRepository.save(visitor);
                        return visitor;
                    })
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}