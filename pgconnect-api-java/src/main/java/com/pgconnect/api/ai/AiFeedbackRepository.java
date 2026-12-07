package com.pgconnect.api.ai;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AiFeedbackRepository extends JpaRepository<AiFeedback, String> {
    List<AiFeedback> findByUserIdAndPgIdAndFeature(String userId, String pgId, String feature);
    List<AiFeedback> findByPgIdAndFeature(String pgId, String feature);
    List<AiFeedback> findByCreatedAtAfter(Instant instant);
}