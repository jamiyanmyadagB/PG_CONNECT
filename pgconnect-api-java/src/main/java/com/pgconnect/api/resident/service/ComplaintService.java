package com.pgconnect.api.resident.service;

import com.pgconnect.api.ai.AiClient;
import com.pgconnect.api.ai.AiResponse;
import com.pgconnect.api.audit.model.AuditLog;
import com.pgconnect.api.audit.repository.AuditLogRepository;
import com.pgconnect.api.auth.model.User;
import com.pgconnect.api.resident.model.Allocation;
import com.pgconnect.api.resident.model.Complaint;
import com.pgconnect.api.resident.repository.AllocationRepository;
import com.pgconnect.api.resident.repository.ComplaintRepository;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final AllocationRepository allocationRepository;
    private final AiClient aiClient;
    private final AuditLogRepository auditLogRepository;

    public ComplaintService(ComplaintRepository complaintRepository,
                            AllocationRepository allocationRepository,
                            AiClient aiClient,
                            AuditLogRepository auditLogRepository) {
        this.complaintRepository = complaintRepository;
        this.allocationRepository = allocationRepository;
        this.aiClient = aiClient;
        this.auditLogRepository = auditLogRepository;
    }

    public Complaint createComplaint(String residentId, String description, String priority, String mediaUrl) {
        // Scope the complaint to the resident's active PG so owner/caretaker views can aggregate it.
        String pgId = allocationRepository
                .findFirstByResidentIdAndStatusOrderByStartDateDesc(residentId, "active")
                .map(Allocation::getPgId)
                .orElse(null);
        Complaint complaint = new Complaint(residentId, pgId, description, priority);
        if (mediaUrl != null && !mediaUrl.isEmpty()) {
            complaint.setCloudinaryImageUrl(mediaUrl);
        }
        // Generate human-readable complaint ID
        String complaintId = "CM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        complaint.setComplaintId(complaintId);
        Complaint saved = complaintRepository.save(complaint);
        // Audit log
        AuditLog log = new AuditLog(null, residentId, "created", "complaint", complaintId, null, complaintId);
        auditLogRepository.save(log);
        return saved;
    }

    public java.util.List<Complaint> getComplaintsByUser(String userId) {
        return complaintRepository.findByResidentId(userId);
    }

    /** Every complaint that belongs to a PG the signed-in user manages (caretaker and owner). */
    public List<Complaint> getComplaintsForManagedPgs(User user) {
        List<String> pgIds = user.getPgIds() != null && !user.getPgIds().isEmpty()
                ? user.getPgIds()
                : (user.getPgId() != null ? List.of(user.getPgId()) : List.of());
        List<Complaint> all = new ArrayList<>();
        for (String pgId : pgIds) {
            all.addAll(complaintRepository.findByPgId(pgId));
        }
        all.sort((a, b) -> {
            if (a.getCreatedAt() == null) return 1;
            if (b.getCreatedAt() == null) return -1;
            return b.getCreatedAt().compareTo(a.getCreatedAt());
        });
        return all;
    }

    /** Caretaker action: assign priority (AI-assisted in the app) and move the status along. */
    public Complaint manageComplaint(String complaintId, User user, String priority, String status) {
        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
        List<String> pgIds = user.getPgIds() != null && !user.getPgIds().isEmpty()
                ? user.getPgIds()
                : (user.getPgId() != null ? List.of(user.getPgId()) : List.of());
        if (complaint.getPgId() != null && !pgIds.contains(complaint.getPgId())) {
            throw new RuntimeException("Complaint is outside your PG");
        }
        if (priority != null && !priority.isBlank()) {
            String normalized = priority.toLowerCase();
            if (!List.of("low", "medium", "high").contains(normalized)) {
                throw new RuntimeException("Invalid priority");
            }
            complaint.setPriority(normalized);
        }
        if (status != null && !status.isBlank()) {
            String normalized = status.toLowerCase();
            if (!List.of("open", "in_progress", "resolved", "closed").contains(normalized)) {
                throw new RuntimeException("Invalid status");
            }
            complaint.setStatus(normalized);
        }
        complaint.setUpdatedAt(java.time.Instant.now());
        Complaint saved = complaintRepository.save(complaint);
        AuditLog log = new AuditLog(null, user.getId(), "managed", "complaint", complaintId, null,
                "priority=" + saved.getPriority() + ",status=" + saved.getStatus());
        auditLogRepository.save(log);
        return saved;
    }

    public Complaint getComplaintById(String complaintId, String userId) {
        Optional<Complaint> complaint = complaintRepository.findByComplaintId(complaintId);
        if (complaint.isPresent()) {
            return complaint.get();
        }
        throw new RuntimeException("Complaint not found");
    }

    public void markAsRead(String complaintId, String userId) {
        Optional<Complaint> optional = complaintRepository.findByComplaintId(complaintId);
        if (optional.isPresent()) {
            Complaint complaint = optional.get();
            complaint.setStatus("read");
            complaintRepository.save(complaint);
        }
    }

    public void addComment(String complaintId, String userId, String comment) {
        // TODO: Implement comment storage
        // For now, just validate the complaint exists
        Optional<Complaint> optional = complaintRepository.findByComplaintId(complaintId);
        if (optional.isPresent()) {
            // Comment added - could store in separate collection
        }
    }

    public AiResponse categorize(String description) {
        // Try LLM first, fall back to rule-based
        if (aiClient != null && aiClient.isConfigured()) {
            return aiClient.categorize(description);
        }
        // Rule-based fallback
        return categorizeRules(description);
    }

    private AiResponse categorizeRules(String description) {
        String lowerDesc = description.toLowerCase();
        String category = "general";
        String priority = "medium";
        
        if (lowerDesc.contains("rent") || lowerDesc.contains("payment") || lowerDesc.contains("bill")) {
            category = "rent_due";
        } else if (lowerDesc.contains("room") || lowerDesc.contains("allocation") || lowerDesc.contains("maintenance")) {
            category = "room_issue";
        } else if (lowerDesc.contains("noise") || lowerDesc.contains("disturbance") || lowerDesc.contains("neighbor")) {
            category = "noise_complaint";
        } else if (lowerDesc.contains("clean") || lowerDesc.contains("hygiene")) {
            category = "cleanliness";
        }
        
        // Priority detection
        if (lowerDesc.contains("urgent") || lowerDesc.contains("emergency") || lowerDesc.contains("leak") || lowerDesc.contains("fire")) {
            priority = "high";
        } else if (lowerDesc.contains("low") || lowerDesc.contains("minor")) {
            priority = "low";
        }
        
        List<String> evidence = new ArrayList<>();
        evidence.add("description matched keywords: " + category);
        
        return new AiResponse("categorized", category, priority, null, null, evidence, System.currentTimeMillis(), true);
    }

    public String getSignUrl(String userId) {
        // TODO: Implement Cloudinary signed URL generation
        // For now, return a placeholder
        return "https://res.cloudinary.com/demo/image/upload/sign/" + userId;
    }
}