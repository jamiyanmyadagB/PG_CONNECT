package com.pgconnect.api.resident.repository;

import com.pgconnect.api.resident.model.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ComplaintRepository extends JpaRepository<Complaint, String> {

    List<Complaint> findByResidentId(String residentId);

    List<Complaint> findByStatus(String status);

    List<Complaint> findByPriority(String priority);

    Optional<Complaint> findByComplaintId(String complaintId);

    List<Complaint> findByResidentIdAndStatus(String residentId, String status);
    long countByPgIdAndStatus(String pgId, String status);
    long countByPgId(String pgId);
    List<Complaint> findByPgId(String pgId);
    List<Complaint> findByPgIdAndStatus(String pgId, String status);
}