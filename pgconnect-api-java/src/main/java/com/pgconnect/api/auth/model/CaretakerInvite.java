package com.pgconnect.api.auth.model;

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
@Table(name = "caretaker_invites")
public class CaretakerInvite {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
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
