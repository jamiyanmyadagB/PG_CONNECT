package com.pgconnect.api.ai;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Embeddable;
import jakarta.persistence.OrderColumn;


import java.time.Instant;

@Entity
@Table(name = "ai_feedback")
public class AiFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public String id;
    public String userId;
    public String pgId;
    public String feature; // f1_duplicate, f2_urgency, f4_nl_search, f6_matching
    public String entityType;
    public String entityId;
    public String action; // accept, reject, override
    public String originalValue;
    public String overriddenValue;
    public String reason;
    public String model;
    public String promptVersion;
    public Instant createdAt;

    public AiFeedback() {
        this.createdAt = Instant.now();
    }
}