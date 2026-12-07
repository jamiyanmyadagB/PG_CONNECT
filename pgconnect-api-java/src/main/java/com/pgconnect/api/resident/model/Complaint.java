package com.pgconnect.api.resident.model;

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
@Table(name = "complaints")
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String residentId;

    private String pgId; // PG association for tenancy scoping

    private String description;

    private String status; // open, in_progress, resolved, closed

    private String priority; // low, medium, high

    private String category; // auto-assigned from AI categorization

    private String cloudinaryImageUrl;

    private Instant createdAt;

    private Instant updatedAt;

    // Set when the complaint first moves to resolved/closed. Null while it is still active.
    private Instant resolvedAt;

    // Human-readable complaint ID like CM-104
    private String complaintId;

    public Complaint() {
    }

    public Complaint(String residentId, String pgId, String description, String priority) {
        this.residentId = residentId;
        this.pgId = pgId;
        this.description = description;
        this.priority = priority;
        this.status = "open";
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        this.complaintId = "CM-" + System.currentTimeMillis();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getResidentId() {
        return residentId;
    }

    public void setResidentId(String residentId) {
        this.residentId = residentId;
    }

    public String getPgId() {
        return pgId;
    }

    public void setPgId(String pgId) {
        this.pgId = pgId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = Instant.now();
        if (isResolvedStatus(status) && this.resolvedAt == null) {
            this.resolvedAt = Instant.now();
        }
    }

    private static boolean isResolvedStatus(String status) {
        return status != null
                && ("resolved".equalsIgnoreCase(status) || "closed".equalsIgnoreCase(status));
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getCloudinaryImageUrl() {
        return cloudinaryImageUrl;
    }

    public void setCloudinaryImageUrl(String cloudinaryImageUrl) {
        this.cloudinaryImageUrl = cloudinaryImageUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public String getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(String complaintId) {
        this.complaintId = complaintId;
    }
}