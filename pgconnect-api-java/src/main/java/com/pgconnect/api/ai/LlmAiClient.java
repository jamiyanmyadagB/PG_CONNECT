package com.pgconnect.api.ai;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * AI client that calls a real free-tier LLM (Gemini Developer API or OpenRouter)
 * over {@link java.net.http.HttpClient}, with strict JSON parsing and automatic
 * fallback to {@link RuleBasedAiClient} on missing key / timeout / HTTP error /
 * malformed model output. Never throws to callers.
 */
public class LlmAiClient implements AiClient {

    private static final Logger log = LoggerFactory.getLogger(LlmAiClient.class);

    private static final Set<String> VALID_CATEGORIES =
            Set.of("rent_due", "room_issue", "noise_complaint", "cleanliness", "general");
    private static final Set<String> VALID_PRIORITIES = Set.of("low", "medium", "high");

    private final String geminiKey;
    private final String openrouterKey;
    private final String providerPref;
    private final String modelOverride;
    private final int connectTimeoutSeconds;
    private final int readTimeoutSeconds;
    private final RuleBasedAiClient fallback;
    private final HttpClient httpClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public LlmAiClient(String geminiKey, String openrouterKey, String providerPref, String modelOverride,
                       int connectTimeoutSeconds, int readTimeoutSeconds, RuleBasedAiClient fallback) {
        this.geminiKey = geminiKey == null ? "" : geminiKey.trim();
        this.openrouterKey = openrouterKey == null ? "" : openrouterKey.trim();
        this.providerPref = providerPref == null ? "auto" : providerPref.trim().toLowerCase();
        this.modelOverride = modelOverride == null ? "" : modelOverride.trim();
        this.connectTimeoutSeconds = connectTimeoutSeconds > 0 ? connectTimeoutSeconds : 5;
        this.readTimeoutSeconds = readTimeoutSeconds > 0 ? readTimeoutSeconds : 8;
        this.fallback = fallback == null ? new RuleBasedAiClient() : fallback;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(this.connectTimeoutSeconds))
                .build();
    }

    @Override
    public boolean isConfigured() {
        return !geminiKey.isEmpty() || !openrouterKey.isEmpty();
    }

    @Override
    public String getProviderName() {
        String p = resolveProvider();
        if (p == null) return "rule-based";
        return p;
    }

    private String resolveProvider() {
        if ("gemini".equals(providerPref) && !geminiKey.isEmpty()) return "gemini";
        if ("openrouter".equals(providerPref) && !openrouterKey.isEmpty()) return "openrouter";
        if (!geminiKey.isEmpty()) return "gemini";
        if (!openrouterKey.isEmpty()) return "openrouter";
        return null;
    }

    private String modelName() {
        String p = resolveProvider();
        if (p == null) return "rule-based";
        if (!modelOverride.isEmpty()) return modelOverride;
        if ("gemini".equals(p)) return "gemini-3.5-flash-lite";
        return "meta-llama/llama-3.2-3b-instruct:free";
    }

    private String geminiModel() {
        if (!modelOverride.isEmpty() && "gemini".equals(resolveProvider())) return modelOverride;
        return "gemini-3.5-flash-lite";
    }

    private String openrouterModel() {
        if (!modelOverride.isEmpty() && "openrouter".equals(resolveProvider())) return modelOverride;
        return "meta-llama/llama-3.2-3b-instruct:free";
    }

    private String callLlm(String prompt) {
        String provider = resolveProvider();
        if (provider == null) return null;
        try {
            String text = "gemini".equals(provider) ? callGemini(prompt) : callOpenRouter(prompt);
            if (text == null || text.isBlank()) {
                log.warn("LLM ({}) returned empty text; falling back", provider);
                return null;
            }
            return text;
        } catch (Exception e) {
            log.warn("LLM call failed ({}): {}", provider, e.getMessage());
            return null;
        }
    }

    private String callGemini(String prompt) throws IOException, InterruptedException {
        String model = geminiModel();
        String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model
                + ":generateContent?key=" + URLEncoder.encode(geminiKey, StandardCharsets.UTF_8);
        String body = "{\"contents\":[{\"parts\":[{\"text\":" + jsonString(prompt) + "}]}],"
                + "\"generationConfig\":{\"temperature\":0.2,\"responseMimeType\":\"application/json\"}}";
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(readTimeoutSeconds))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) {
            log.warn("Gemini HTTP {} : {}", resp.statusCode(), truncate(resp.body()));
            return null;
        }
        JsonNode root = mapper.readTree(resp.body());
        JsonNode text = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
        if (text.isMissingNode() || text.isNull()) return null;
        return text.asText();
    }

    private String callOpenRouter(String prompt) throws IOException, InterruptedException {
        String model = openrouterModel();
        String body = "{\"model\":" + jsonString(model)
                + ",\"messages\":[{\"role\":\"user\",\"content\":" + jsonString(prompt) + "}]"
                + ",\"response_format\":{\"type\":\"json_object\"}}";
        HttpRequest req = HttpRequest.newBuilder(URI.create("https://openrouter.ai/api/v1/chat/completions"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + openrouterKey)
                .timeout(Duration.ofSeconds(readTimeoutSeconds))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) {
            log.warn("OpenRouter HTTP {} : {}", resp.statusCode(), truncate(resp.body()));
            return null;
        }
        JsonNode root = mapper.readTree(resp.body());
        JsonNode content = root.path("choices").path(0).path("message").path("content");
        if (content.isMissingNode() || content.isNull()) return null;
        return content.asText();
    }

    private String jsonString(String s) throws IOException {
        return mapper.writeValueAsString(s == null ? "" : s);
    }

    private String extractJson(String text) {
        if (text == null) return null;
        String t = text.trim();
        int first = t.indexOf('{');
        int last = t.lastIndexOf('}');
        if (first >= 0 && last > first) return t.substring(first, last + 1);
        return t;
    }

    private List<String> readStringList(JsonNode n, String field) {
        List<String> out = new ArrayList<>();
        JsonNode arr = n.path(field);
        if (arr.isArray()) {
            for (JsonNode e : arr) out.add(e.asText());
        } else if (arr.isTextual()) {
            out.add(arr.asText());
        }
        if (out.isEmpty()) out.add("llm: " + getProviderName());
        return out;
    }

    private static String truncate(String s) {
        if (s == null) return "";
        return s.length() > 300 ? s.substring(0, 300) + "…" : s;
    }

    // ---------------- Prompts ----------------

    private String buildCategorizePrompt(String description) {
        return "You are a PG (paying guest) accommodation complaint triage assistant.\n"
                + "Classify the complaint. Return ONLY a JSON object with keys:\n"
                + "category (one of: rent_due, room_issue, noise_complaint, cleanliness, general),\n"
                + "priority (one of: low, medium, high),\n"
                + "confidence (number 0.0-1.0),\n"
                + "reason (short string explaining the choice).\n"
                + "Complaint description: " + (description == null ? "" : description);
    }

    private String buildPrioritiesPrompt(String pgId, int residentCount, int pendingComplaints, int overduePayments) {
        return "You are a caretaker operations assistant for a PG.\n"
                + "Generate daily priorities. Return ONLY a JSON object with keys:\n"
                + "answer (short natural-language summary),\n"
                + "evidence (array of short supporting strings),\n"
                + "reason (short string),\n"
                + "confidence (number 0.0-1.0).\n"
                + "Data: pgId=" + pgId + ", residents=" + residentCount
                + ", pendingComplaints=" + pendingComplaints + ", overduePayments=" + overduePayments;
    }

    private String buildChatPrompt(String userId, String pgId, String message) {
        return "You are PGConnect, a helpful assistant for PG residents/caretakers/owners.\n"
                + "Answer the user's question about rent, complaints, rooms, notices.\n"
                + "Return ONLY a JSON object with keys:\n"
                + "answer (natural-language answer),\n"
                + "suggestions (array of short follow-up suggestions or empty array),\n"
                + "reason (short string),\n"
                + "confidence (number 0.0-1.0).\n"
                + "userId=" + userId + ", pgId=" + pgId + "\n"
                + "Message: " + (message == null ? "" : message);
    }

    private String buildInsightsPrompt(String pgId, long monthlyRevenue, int occupancyPct, int openComplaints) {
        return "You are a PG business analyst.\n"
                + "Generate management insights for the owner. Return ONLY a JSON object with keys:\n"
                + "answer (natural-language insight summary),\n"
                + "evidence (array of short supporting strings),\n"
                + "reason (short string),\n"
                + "confidence (number 0.0-1.0).\n"
                + "Data: pgId=" + pgId + ", monthlyRevenuePaise=" + monthlyRevenue
                + ", occupancyPct=" + occupancyPct + ", openComplaints=" + openComplaints;
    }

    private String buildNoticePrompt(String pgId, String type, String context) {
        return "You are a PG notice writer.\n"
                + "Draft a short notice. Return ONLY a JSON object with keys:\n"
                + "suggestion (the notice text),\n"
                + "evidence (array of short strings),\n"
                + "reason (short string),\n"
                + "confidence (number 0.0-1.0).\n"
                + "pgId=" + pgId + ", type=" + type + ", context=" + (context == null ? "" : context);
    }

    private String buildMessagePrompt(String pgId, String type, String context) {
        return "You are a PG messaging assistant.\n"
                + "Draft a short message. Return ONLY a JSON object with keys:\n"
                + "suggestion (the message text),\n"
                + "evidence (array of short strings),\n"
                + "reason (short string),\n"
                + "confidence (number 0.0-1.0).\n"
                + "pgId=" + pgId + ", type=" + type + ", context=" + (context == null ? "" : context);
    }

    // ---------------- AiClient methods ----------------

    @Override
    public AiResponse categorize(String description) {
        String text = callLlm(buildCategorizePrompt(description));
        if (text != null) {
            try {
                JsonNode n = mapper.readTree(extractJson(text));
                String category = n.path("category").asText("general");
                String priority = n.path("priority").asText("medium");
                if (!VALID_CATEGORIES.contains(category)) category = "general";
                if (!VALID_PRIORITIES.contains(priority)) priority = "medium";
                double confidence = n.path("confidence").asDouble(0.7);
                String reason = n.path("reason").asText("");
                List<String> evidence = readStringList(n, "evidence");
                if (evidence.size() == 1 && evidence.get(0).startsWith("llm:")) {
                    evidence = List.of("llm: " + getProviderName());
                }
                log.info("AI categorize via live LLM ({})", getProviderName());
                return new AiResponse("categorized", category, priority, null, null, evidence,
                        System.currentTimeMillis(), false, reason, confidence, modelName(), "v1");
            } catch (Exception e) {
                log.warn("LLM categorize parse failed, falling back to rule-based: {}", e.getMessage());
            }
        }
        AiResponse r = fallback.categorize(description);
        log.info("AI categorize via rule-based fallback");
        return r;
    }

    @Override
    public AiResponse priorities(String pgId, int residentCount, int pendingComplaints, int overduePayments) {
        String text = callLlm(buildPrioritiesPrompt(pgId, residentCount, pendingComplaints, overduePayments));
        if (text != null) {
            try {
                JsonNode n = mapper.readTree(extractJson(text));
                String answer = n.path("answer").asText("");
                if (answer.isBlank()) {
                    answer = String.format("Priority: %d pending complaints, %d overdue payments, %d residents.",
                            pendingComplaints, overduePayments, residentCount);
                }
                List<String> evidence = readStringList(n, "evidence");
                String reason = n.path("reason").asText("");
                double confidence = n.path("confidence").asDouble(0.7);
                log.info("AI priorities via live LLM ({})", getProviderName());
                return new AiResponse("priority", null, null, answer, null, evidence,
                        System.currentTimeMillis(), false, reason, confidence, modelName(), "v1");
            } catch (Exception e) {
                log.warn("LLM priorities parse failed, falling back to rule-based: {}", e.getMessage());
            }
        }
        AiResponse r = fallback.priorities(pgId, residentCount, pendingComplaints, overduePayments);
        log.info("AI priorities via rule-based fallback");
        return r;
    }

    @Override
    public AiResponse chat(String userId, String pgId, String message) {
        String text = callLlm(buildChatPrompt(userId, pgId, message));
        if (text != null) {
            try {
                JsonNode n = mapper.readTree(extractJson(text));
                String answer = n.path("answer").asText("");
                if (answer.isBlank()) answer = "I can help you with rent payments, complaints, and room information.";
                List<String> suggestions = readStringList(n, "suggestions");
                String suggestion = suggestions.isEmpty() ? null : String.join("\n", suggestions);
                List<String> evidence = List.of("llm: " + getProviderName());
                String reason = n.path("reason").asText("");
                double confidence = n.path("confidence").asDouble(0.7);
                log.info("AI chat via live LLM ({})", getProviderName());
                return new AiResponse("chat", null, null, answer, suggestion, evidence,
                        System.currentTimeMillis(), false, reason, confidence, modelName(), "v1");
            } catch (Exception e) {
                log.warn("LLM chat parse failed, falling back to rule-based: {}", e.getMessage());
            }
        }
        AiResponse r = fallback.chat(userId, pgId, message);
        log.info("AI chat via rule-based fallback");
        return r;
    }

    @Override
    public AiResponse insights(String pgId, long monthlyRevenue, int occupancyPct, int openComplaints) {
        String text = callLlm(buildInsightsPrompt(pgId, monthlyRevenue, occupancyPct, openComplaints));
        if (text != null) {
            try {
                JsonNode n = mapper.readTree(extractJson(text));
                String answer = n.path("answer").asText("");
                if (answer.isBlank()) {
                    answer = String.format("Revenue: %d, Occupancy: %d%%, Open Complaints: %d",
                            monthlyRevenue / 100, occupancyPct, openComplaints);
                }
                List<String> evidence = readStringList(n, "evidence");
                String reason = n.path("reason").asText("");
                double confidence = n.path("confidence").asDouble(0.7);
                log.info("AI insights via live LLM ({})", getProviderName());
                return new AiResponse("insight", null, null, answer, null, evidence,
                        System.currentTimeMillis(), false, reason, confidence, modelName(), "v1");
            } catch (Exception e) {
                log.warn("LLM insights parse failed, falling back to rule-based: {}", e.getMessage());
            }
        }
        AiResponse r = fallback.insights(pgId, monthlyRevenue, occupancyPct, openComplaints);
        log.info("AI insights via rule-based fallback");
        return r;
    }

    @Override
    public AiResponse suggestNotice(String pgId, String type, String context) {
        String text = callLlm(buildNoticePrompt(pgId, type, context));
        if (text != null) {
            try {
                JsonNode n = mapper.readTree(extractJson(text));
                String suggestion = n.path("suggestion").asText("");
                if (suggestion.isBlank()) suggestion = "Notice: " + type + " - " + context;
                List<String> evidence = readStringList(n, "evidence");
                String reason = n.path("reason").asText("");
                double confidence = n.path("confidence").asDouble(0.7);
                log.info("AI suggestNotice via live LLM ({})", getProviderName());
                return new AiResponse("notice", null, null, null, suggestion, evidence,
                        System.currentTimeMillis(), false, reason, confidence, modelName(), "v1");
            } catch (Exception e) {
                log.warn("LLM suggestNotice parse failed, falling back to rule-based: {}", e.getMessage());
            }
        }
        AiResponse r = fallback.suggestNotice(pgId, type, context);
        log.info("AI suggestNotice via rule-based fallback");
        return r;
    }

    @Override
    public AiResponse suggestMessage(String pgId, String type, String context) {
        String text = callLlm(buildMessagePrompt(pgId, type, context));
        if (text != null) {
            try {
                JsonNode n = mapper.readTree(extractJson(text));
                String suggestion = n.path("suggestion").asText("");
                if (suggestion.isBlank()) suggestion = "Message: " + type + " - " + context;
                List<String> evidence = readStringList(n, "evidence");
                String reason = n.path("reason").asText("");
                double confidence = n.path("confidence").asDouble(0.7);
                log.info("AI suggestMessage via live LLM ({})", getProviderName());
                return new AiResponse("message", null, null, null, suggestion, evidence,
                        System.currentTimeMillis(), false, reason, confidence, modelName(), "v1");
            } catch (Exception e) {
                log.warn("LLM suggestMessage parse failed, falling back to rule-based: {}", e.getMessage());
            }
        }
        AiResponse r = fallback.suggestMessage(pgId, type, context);
        log.info("AI suggestMessage via rule-based fallback");
        return r;
    }
}
