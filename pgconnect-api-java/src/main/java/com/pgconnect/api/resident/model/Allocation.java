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
@Table(name = "allocations")
public class Allocation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String residentId;
    private String pgId;
    private String roomId;
    private String bedLabel;
    private long rentPaise;
    private long depositPaise;
    private Instant startDate;
    private Instant endDate;
    private String status; // active, ended
    private Instant createdAt;
    private Instant updatedAt;

    public Allocation() {}

    public Allocation(String residentId, String pgId, String roomId, String bedLabel,
                     long rentPaise, long depositPaise, Instant startDate) {
        this.residentId = residentId;
        this.pgId = pgId;
        this.roomId = roomId;
        this.bedLabel = bedLabel;
        this.rentPaise = rentPaise;
        this.depositPaise = depositPaise;
        this.startDate = startDate;
        this.status = "active";
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getResidentId() { return residentId; }
    public void setResidentId(String residentId) { this.residentId = residentId; }
    public String getPgId() { return pgId; }
    public void setPgId(String pgId) { this.pgId = pgId; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public String getBedLabel() { return bedLabel; }
    public void setBedLabel(String bedLabel) { this.bedLabel = bedLabel; }
    public long getRentPaise() { return rentPaise; }
    public void setRentPaise(long rentPaise) { this.rentPaise = rentPaise; }
    public long getDepositPaise() { return depositPaise; }
    public void setDepositPaise(long depositPaise) { this.depositPaise = depositPaise; }
    public Instant getStartDate() { return startDate; }
    public void setStartDate(Instant startDate) { this.startDate = startDate; }
    public Instant getEndDate() { return endDate; }
    public void setEndDate(Instant endDate) { this.endDate = endDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}