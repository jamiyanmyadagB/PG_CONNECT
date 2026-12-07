package com.pgconnect.api.ai.controller;

import com.pgconnect.api.ai.AiClient;
import com.pgconnect.api.ai.AiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai")
public class AiController {

    private final AiClient aiClient;

    public AiController(AiClient aiClient) {
        this.aiClient = aiClient;
    }

    private AiResponse fallback(String kind, Exception e) {
        AiResponse r = new AiResponse(kind, "general", "medium", null, null,
                java.util.List.of("fallback: " + (e == null ? "no result" : e.getMessage())),
                System.currentTimeMillis(), true);
        if (e != null) r.error = e.getMessage();
        r.reason = "rule-based fallback";
        r.confidence = 0.5;
        r.model = "rule-based";
        r.promptVersion = "v1";
        return r;
    }

    @PostMapping("/categorize")
    public ResponseEntity<AiResponse> categorize(@RequestParam(required = false) String description) {
        try {
            if (description == null || description.isBlank()) {
                return ResponseEntity.ok(fallback("categorized", new IllegalArgumentException("empty description")));
            }
            AiResponse res = aiClient.categorize(description);
            if (res == null) res = fallback("categorized", null);
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            return ResponseEntity.ok(fallback("categorized", e));
        }
    }

    @PostMapping("/priorities")
    public ResponseEntity<AiResponse> priorities(@RequestParam(defaultValue = "") String pgId,
                                                 @RequestParam(defaultValue = "0") int residentCount,
                                                 @RequestParam(defaultValue = "0") int pendingComplaints,
                                                 @RequestParam(defaultValue = "0") int overduePayments) {
        try {
            AiResponse res = aiClient.priorities(pgId, residentCount, pendingComplaints, overduePayments);
            if (res == null) res = fallback("priority", null);
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            return ResponseEntity.ok(fallback("priority", e));
        }
    }

    @PostMapping("/chat")
    public ResponseEntity<AiResponse> chat(@RequestParam String userId,
                                           @RequestParam String pgId,
                                           @RequestParam String message) {
        try {
            if (userId == null || pgId == null || message == null || message.isBlank()) {
                return ResponseEntity.badRequest().body(fallback("chat", new IllegalArgumentException("missing fields")));
            }
            AiResponse res = aiClient.chat(userId, pgId, message);
            if (res == null) res = fallback("chat", null);
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            return ResponseEntity.ok(fallback("chat", e));
        }
    }

    @PostMapping("/insights")
    public ResponseEntity<AiResponse> insights(@RequestParam(defaultValue = "") String pgId,
                                             @RequestParam(defaultValue = "0") long monthlyRevenue,
                                             @RequestParam(defaultValue = "0") int occupancyPct,
                                             @RequestParam(defaultValue = "0") int openComplaints) {
        try {
            AiResponse res = aiClient.insights(pgId, monthlyRevenue, occupancyPct, openComplaints);
            if (res == null) res = fallback("insight", null);
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            return ResponseEntity.ok(fallback("insight", e));
        }
    }

    @PostMapping("/suggest-notice")
    public ResponseEntity<AiResponse> suggestNotice(@RequestParam(defaultValue = "") String pgId,
                                                   @RequestParam(defaultValue = "") String type,
                                                   @RequestParam(defaultValue = "") String context) {
        try {
            AiResponse res = aiClient.suggestNotice(pgId, type, context);
            if (res == null) res = fallback("notice", null);
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            return ResponseEntity.ok(fallback("notice", e));
        }
    }

    @PostMapping("/suggest-message")
    public ResponseEntity<AiResponse> suggestMessage(@RequestParam(defaultValue = "") String pgId,
                                                    @RequestParam(defaultValue = "") String type,
                                                    @RequestParam(defaultValue = "") String context) {
        try {
            AiResponse res = aiClient.suggestMessage(pgId, type, context);
            if (res == null) res = fallback("message", null);
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            return ResponseEntity.ok(fallback("message", e));
        }
    }
}