package com.pgconnect.api.ai;

/** Interface for LLM/AI providers. Implementations are swappable; default is Gemini. */
public interface AiClient {

    /** Categorize a complaint description. Returns a JSON schema-validated result. */
    AiResponse categorize(String description);

    /** Generate daily priorities for a caretaker based on PG data. */
    AiResponse priorities(String pgId, int residentCount, int pendingComplaints, int overduePayments);

    /** Chat with role-scoped data. Returns answer and suggestions. */
    AiResponse chat(String userId, String pgId, String message);

    /** Generate insights for an owner. */
    AiResponse insights(String pgId, long monthlyRevenue, int occupancyPct, int openComplaints);

    /** Generate a notice suggestion based on PG data. */
    AiResponse suggestNotice(String pgId, String type, String context);

    /** Generate a message suggestion based on PG data. */
    AiResponse suggestMessage(String pgId, String type, String context);

    /** Check if this provider is configured (has API key, etc.). */
    boolean isConfigured();

    /** Get the provider name. */
    String getProviderName();
}