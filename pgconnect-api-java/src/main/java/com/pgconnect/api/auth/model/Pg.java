package com.pgconnect.api.auth.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Document(collection = "pgs")
public class Pg {
    @Id
    private String id;
    private String name;
    private String ownerUserId;
    @Indexed
    private String joinCode;
    private Instant joinCodeExpiresAt;
    private Instant createdAt;
    private Instant updatedAt;

    public Pg() {}

    public Pg(String name, String ownerUserId, String joinCode) {
        this.name = name;
        this.ownerUserId = ownerUserId;
        this.joinCode = joinCode;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(String ownerUserId) { this.ownerUserId = ownerUserId; }
    public String getJoinCode() { return joinCode; }
    public void setJoinCode(String joinCode) { this.joinCode = joinCode; }
    public Instant getJoinCodeExpiresAt() { return joinCodeExpiresAt; }
    public void setJoinCodeExpiresAt(Instant joinCodeExpiresAt) { this.joinCodeExpiresAt = joinCodeExpiresAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
