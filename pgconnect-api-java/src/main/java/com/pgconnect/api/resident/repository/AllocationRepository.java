package com.pgconnect.api.resident.repository;

import com.pgconnect.api.resident.model.Allocation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AllocationRepository extends JpaRepository<Allocation, String> {
    Optional<Allocation> findFirstByResidentIdAndStatusOrderByStartDateDesc(String residentId, String status);
    List<Allocation> findByPgId(String pgId);
    long countByPgIdAndStatus(String pgId, String status);
    long countByPgId(String pgId);
}