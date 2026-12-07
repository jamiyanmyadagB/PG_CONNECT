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
import java.util.List;

@Entity
@Table(name = "rooms")
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String pgId;
    private String roomNumber;
    private String floor;
    private String type; // e.g., "Standard", "Deluxe", "Suite"
    @ElementCollection(fetch = jakarta.persistence.FetchType.EAGER)
    @CollectionTable(name = "room_amenities", joinColumns = @JoinColumn(name = "room_id"))
    @Column(name = "amenity")
    private List<String> amenities;

    @ElementCollection(fetch = jakarta.persistence.FetchType.EAGER)
    @CollectionTable(name = "room_beds", joinColumns = @JoinColumn(name = "room_id"))
    @OrderColumn(name = "bed_order")
    private List<Bed> beds; // embedded: label, status (available/occupied/maintenance), residentId
    private Instant createdAt;
    private Instant updatedAt;

    public Room() {}

    public Room(String pgId, String roomNumber, String floor, String type, List<String> amenities, List<Bed> beds) {
        this.pgId = pgId;
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.type = type;
        this.amenities = amenities;
        this.beds = beds;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPgId() { return pgId; }
    public void setPgId(String pgId) { this.pgId = pgId; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getFloor() { return floor; }
    public void setFloor(String floor) { this.floor = floor; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public List<String> getAmenities() { return amenities; }
    public void setAmenities(List<String> amenities) { this.amenities = amenities; }
    public List<Bed> getBeds() { return beds; }
    public void setBeds(List<Bed> beds) { this.beds = beds; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    @Embeddable
    public static class Bed {
        private String label; // e.g., "Bed A", "Bed B"
        private String status; // available, occupied, maintenance
        private String residentId;

        public Bed() {}

        public Bed(String label, String status, String residentId) {
            this.label = label;
            this.status = status;
            this.residentId = residentId;
        }

        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getResidentId() { return residentId; }
        public void setResidentId(String residentId) { this.residentId = residentId; }
    }
}