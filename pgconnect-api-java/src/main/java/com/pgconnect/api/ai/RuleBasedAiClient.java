package com.pgconnect.api.ai;

import java.util.ArrayList;
import java.util.List;

/** Default rule-based AI client. Used when no LLM key is configured. */
public class RuleBasedAiClient implements AiClient {

    @Override
    public AiResponse categorize(String description) {
        String lowerDesc = description.toLowerCase();
        String category = "general";
        String priority = "medium";

        if (lowerDesc.contains("rent") || lowerDesc.contains("payment") || lowerDesc.contains("bill")) {
            category = "rent_due";
        } else if (lowerDesc.contains("room") || lowerDesc.contains("allocation") || lowerDesc.contains("maintenance")) {
            category = "room_issue";
        } else if (lowerDesc.contains("noise") || lowerDesc.contains("disturbance") || lowerDesc.contains("neighbor")) {
            category = "noise_complaint";
        } else if (lowerDesc.contains("clean") || lowerDesc.contains("hygiene")) {
            category = "cleanliness";
        }

        // Priority detection
        if (lowerDesc.contains("urgent") || lowerDesc.contains("emergency") || lowerDesc.contains("leak") || lowerDesc.contains("fire")) {
            priority = "high";
        } else if (lowerDesc.contains("low") || lowerDesc.contains("minor")) {
            priority = "low";
        }

        List<String> evidence = new ArrayList<>();
        evidence.add("description matched keywords: " + category);

        return new AiResponse("categorized", category, priority, null, null, evidence, System.currentTimeMillis(), true);
    }

    @Override
    public AiResponse priorities(String pgId, int residentCount, int pendingComplaints, int overduePayments) {
        List<String> evidence = new ArrayList<>();
        evidence.add("residents=" + residentCount + ", pendingComplaints=" + pendingComplaints + ", overduePayments=" + overduePayments);

        String answer = String.format("Priority: %d pending complaints, %d overdue payments, %d residents assigned.",
                pendingComplaints, overduePayments, residentCount);

        return new AiResponse("priority", null, null, answer, null, evidence, System.currentTimeMillis(), true);
    }

    @Override
    public AiResponse chat(String userId, String pgId, String message) {
        String answer = "I can help you with rent payments, complaints, and room information. What would you like to know?";
        List<String> evidence = new ArrayList<>();
        evidence.add("role-scoped to pgId=" + pgId);

        return new AiResponse("chat", null, null, answer, null, evidence, System.currentTimeMillis(), true);
    }

    @Override
    public AiResponse insights(String pgId, long monthlyRevenue, int occupancyPct, int openComplaints) {
        List<String> evidence = new ArrayList<>();
        evidence.add("pgId=" + pgId + ", revenue=" + monthlyRevenue + ", occupancy=" + occupancyPct + "%, openComplaints=" + openComplaints);

        String answer = String.format("Revenue: ₹%d, Occupancy: %d%%, Open Complaints: %d", monthlyRevenue / 100, occupancyPct, openComplaints);

        return new AiResponse("insight", null, null, answer, null, evidence, System.currentTimeMillis(), true);
    }

    @Override
    public AiResponse suggestNotice(String pgId, String type, String context) {
        String suggestion = "Notice: " + type + " - " + context;
        List<String> evidence = new ArrayList<>();
        evidence.add("pgId=" + pgId + ", type=" + type);

        return new AiResponse("notice", null, null, null, suggestion, evidence, System.currentTimeMillis(), true);
    }

    @Override
    public AiResponse suggestMessage(String pgId, String type, String context) {
        String suggestion = "Message: " + type + " - " + context;
        List<String> evidence = new ArrayList<>();
        evidence.add("pgId=" + pgId + ", type=" + type);

        return new AiResponse("message", null, null, null, suggestion, evidence, System.currentTimeMillis(), true);
    }

    @Override
    public boolean isConfigured() {
        return true; // Rule-based is always available
    }

    @Override
    public String getProviderName() {
        return "rule-based";
    }
}