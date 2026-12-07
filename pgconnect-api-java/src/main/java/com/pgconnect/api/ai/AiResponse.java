package com.pgconnect.api.ai;

import java.util.List;

/** Response schema for all AI endpoints. */
public class AiResponse {

    public String kind; // "categorized" | "priority" | "chat" | "insight" | "notice" | "message"
    public String category; // rent_due | room_issue | noise_complaint | general | etc.
    public String priority; // low | medium | high
    public String answer; // natural language answer for chat/insights
    public String suggestion; // suggestion text for notice/message
    public List<String> evidence; // supporting data references
    public long generatedAt; // epoch ms
    public boolean fallback; // true if rule-based, false if LLM
    public String error; // error message if any
    public String reason; // AI reasoning for the output
    public double confidence; // confidence score 0.0-1.0
    public String model; // model name used
    public String promptVersion; // prompt version used

    public AiResponse() {}

    public AiResponse(String kind, String category, String priority, String answer,
                      String suggestion, List<String> evidence, long generatedAt, boolean fallback) {
        this.kind = kind;
        this.category = category;
        this.priority = priority;
        this.answer = answer;
        this.suggestion = suggestion;
        this.evidence = evidence;
        this.generatedAt = generatedAt;
        this.fallback = fallback;
        this.reason = "";
        this.confidence = 0.0;
        this.model = "rule-based";
        this.promptVersion = "v1";
    }

    public AiResponse(String kind, String category, String priority, String answer,
                      String suggestion, List<String> evidence, long generatedAt, boolean fallback,
                      String reason, double confidence, String model, String promptVersion) {
        this.kind = kind;
        this.category = category;
        this.priority = priority;
        this.answer = answer;
        this.suggestion = suggestion;
        this.evidence = evidence;
        this.generatedAt = generatedAt;
        this.fallback = fallback;
        this.reason = reason;
        this.confidence = confidence;
        this.model = model;
        this.promptVersion = promptVersion;
    }
}