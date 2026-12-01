package com.pgconnect.api.auth.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Document(collection = "caretaker_invites")
public class CaretakerInvite {
    @Id
    private String id;
    private String pgId;
    private String ownerUserId;
    private String inviteCodeHash;
    private Instant expiresAt;
    private boolean used;
    private Instant createdAt;

    public CaretakerInvite() {}

    public CaretakerInvite(String pgId, String ownerUserId, String inviteCodeHash, Instant expiresAt) {
        this.pgId = pgId;
        this.ownerUserId = ownerUserId;
        this.inviteCodeHash = inviteCodeHash;
        this.expiresAt = expiresAt;
        this.used = false;
        this.createdAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPgId() { return pgId; }
    public void setPgId(String pgId) { this.pgId = pgId; }
    public String getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(String ownerUserId) { this.ownerUserId = ownerUserId; }
    public String getInviteCodeHash() { return inviteCodeHash; }
    public void setInviteCodeHash(String inviteCodeHash) { this.inviteCodeHash = inviteCodeHash; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public boolean isUsed() { return used; }
    public void setUsed(boolean used) { this.used = used; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
