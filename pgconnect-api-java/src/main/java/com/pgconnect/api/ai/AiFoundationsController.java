package com.pgconnect.api.ai;

import com.pgconnect.api.common.Scrubber;
import com.pgconnect.api.common.Scrubber.ScrubResult;
import com.pgconnect.api.common.SlaConfig;
import com.pgconnect.api.common.EmergencyContact;
import com.pgconnect.api.ai.AiFeedback;
import com.pgconnect.api.ai.AiFeedbackRepository;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/ai")
public class AiFoundationsController {

    private final AiClient aiClient;
    private final AiFeedbackRepository aiFeedbackRepository;

    public AiFoundationsController(AiClient aiClient, AiFeedbackRepository aiFeedbackRepository) {
        this.aiClient = aiClient;
        this.aiFeedbackRepository = aiFeedbackRepository;
    }

    // ------------------------------------------------------------
    // S1: Scrubber
    // ------------------------------------------------------------

    @PostMapping("/scrubber")
    public ResponseEntity<Scrubber.ScrubResult> scrub(@RequestBody ScrubRequest request) {
        ScrubResult result = Scrubber.scrub(request.text);
        return ResponseEntity.ok(result);
    }

    // ------------------------------------------------------------
    // S1: SLA config
    // ------------------------------------------------------------

    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getSlaConfig(HttpServletRequest request) {
        // TODO: derive PG from token
        Map<String, Object> config = new HashMap<>();
        config.put("defaultSlaHours", Map.of(
                "critical", 1,
                "high", 4,
                "medium", 24,
                "low", 72
        ));
        config.put("warningPercent", 75);
        config.put("active", true);
        return ResponseEntity.ok(config);
    }

    @PostMapping("/config")
    public ResponseEntity<SlaConfig> updateSlaConfig(@RequestBody SlaConfig config) {
        // TODO: validate owner, persist
        return ResponseEntity.ok(config);
    }

    // ------------------------------------------------------------
    // S1: Emergency contacts
    // ------------------------------------------------------------

    @GetMapping("/emergency-contacts")
    public ResponseEntity<List<EmergencyContact>> getEmergencyContacts(HttpServletRequest request) {
        // TODO: derive PG from token
        return ResponseEntity.ok(new ArrayList<>());
    }

    @PostMapping("/emergency-contacts")
    public ResponseEntity<EmergencyContact> addEmergencyContact(
            @RequestBody EmergencyContact contact, HttpServletRequest request) {
        // TODO: validate owner, persist
        return ResponseEntity.ok(contact);
    }

    // ------------------------------------------------------------
    // S1: Duplicate complaint detection
    // ------------------------------------------------------------

    @GetMapping("/duplicate/similar")
    public ResponseEntity<List<Map<String, Object>>> getSimilarComplaints(
            @RequestParam String pgId) {
        // TODO: derive PG from token, query Mongo
        return ResponseEntity.ok(new ArrayList<>());
    }

    // ------------------------------------------------------------
    // S1: Urgency detection
    // ------------------------------------------------------------

    @PostMapping("/urgency/detect")
    public ResponseEntity<Map<String, Object>> detectUrgency(@RequestBody UrgencyRequest request) {
        String text = (request == null || request.text == null) ? "" : request.text;
        String lowerDesc = text.toLowerCase();

        // Deterministic safety keyword floor
        List<String> safetyKeywords = Arrays.asList(
                "fire", "sparking", "shock", "gas smell", "flooding", "no water",
                "locked in", "medical", "theft", "heart attack", "bleeding"
        );

        int ruleFloor = 0;
        for (String kw : safetyKeywords) {
            if (lowerDesc.contains(kw)) {
                ruleFloor = 3; // floor at medium
                break;
            }
        }

        // LLM classification (or rule-based fallback)
        String urgency = "low";
        String category = "general";
        String reason = "";
        double confidence = 1.0;

        // Check if any safety keyword triggers a higher floor
        if (ruleFloor >= 3) {
            urgency = "medium";
            category = "safety";
            reason = "Safety keyword floor triggered: " + ruleFloor;
            confidence = 0.95;
        } else {
            // Try LLM-based classification
            try {
                AiResponse llmResponse = aiClient.categorize(text);
                urgency = "low"; // LLM may set this
                category = llmResponse.category;
                reason = llmResponse.reason;
                confidence = 0.7; // LLM response doesn't include confidence
            } catch (Exception e) {
                // Fallback to rule-based
                urgency = "low";
                category = "general";
                reason = "Rule-based fallback (LLM unavailable)";
                confidence = 0.7;
            }
        }

        // Raise by duplicate count and time open (stub)
        int duplicateCount = 0; // TODO: query from DB

        // Final = max(rule floor, LLM) — check highest level first so critical is reachable
        int finalUrgencyOrdinal = Math.max(ruleFloor, 1); // ordinal: low=0, medium=1, high=2, critical=3
        if (finalUrgencyOrdinal >= 3) {
            urgency = "critical";
        } else if (finalUrgencyOrdinal >= 2) {
            urgency = "high";
        } else if (finalUrgencyOrdinal >= 1) {
            urgency = "medium";
        } else {
            urgency = "low";
        }

        Map<String, Object> result = new HashMap<>();
        result.put("urgency", urgency);
        result.put("safetyCritical", ruleFloor >= 3);
        result.put("category", category);
        result.put("reason", reason);
        result.put("confidence", confidence);

        return ResponseEntity.ok(result);
    }

    // ------------------------------------------------------------
    // S1: AI feedback submission
    // ------------------------------------------------------------

    @PostMapping("/feedback")
    public ResponseEntity<AiFeedback> submitFeedback(@RequestBody AiFeedbackRequest request) {
        AiFeedback feedback = new AiFeedback();
        feedback.userId = request.userId;
        feedback.pgId = request.pgId;
        feedback.feature = request.feature;
        feedback.entityType = request.entityType;
        feedback.entityId = request.entityId;
        feedback.action = request.action;
        feedback.originalValue = request.originalValue;
        feedback.reason = request.reason;
        feedback.model = request.model;
        feedback.promptVersion = request.promptVersion;
        feedback.createdAt = Instant.now();

        AiFeedback saved = aiFeedbackRepository.save(feedback);
        return ResponseEntity.ok(saved);
    }

    // ------------------------------------------------------------
    // DTOs
    // ------------------------------------------------------------

    static class ScrubRequest {
        public String text;
    }

    static class UrgencyRequest {
        public String text;
    }

    static class AiFeedbackRequest {
        public String userId;
        public String pgId;
        public String feature;
        public String entityType;
        public String entityId;
        public String action;
        public String originalValue;
        public String overriddenValue;
        public String reason;
        public String model;
        public String promptVersion;
    }
}