package com.pgconnect.api.resident.repository;

import com.pgconnect.api.resident.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, String> {
    Optional<Payment> findByResidentIdAndPgId(String residentId, String pgId);
    List<Payment> findByPgId(String pgId);
    List<Payment> findByResidentId(String residentId);
}