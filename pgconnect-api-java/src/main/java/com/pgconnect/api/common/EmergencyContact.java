package com.pgconnect.api.common;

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
@Table(name = "emergency_contacts")
public class EmergencyContact {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public String id;
    public String pgId;
    public String name;
    public String phone;
    public String role; // owner, caretaker, ambulance, police, fire
    public boolean isPrimary;
    public Instant createdAt;
    public Instant updatedAt;

    public EmergencyContact() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }
}