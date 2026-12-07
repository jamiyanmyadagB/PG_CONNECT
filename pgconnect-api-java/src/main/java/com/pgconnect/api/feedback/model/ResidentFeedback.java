package com.pgconnect.api.feedback.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * A resident's PG feedback or hygiene satisfaction rating. Kept intentionally small: one row per
 * submission so the resident can see their own history and the owner can review later.
 */
@Entity
@Table(name = "resident_feedback")
public class ResidentFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String userId;
    private String pgId;
    private String kind; // feedback | hygiene
    private int rating;  // 1..5 for hygiene, 0 for free-text feedback
    private String message;
    private Instant createdAt;

    public ResidentFeedback() {
    }

    public ResidentFeedback(String userId, String pgId, String kind, int rating, String message) {
        this.userId = userId;
        this.pgId = pgId;
        this.kind = kind;
        this.rating = rating;
        this.message = message;
        this.createdAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getPgId() { return pgId; }
    public void setPgId(String pgId) { this.pgId = pgId; }
    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
