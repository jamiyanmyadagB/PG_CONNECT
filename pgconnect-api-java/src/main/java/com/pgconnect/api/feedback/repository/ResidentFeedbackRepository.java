package com.pgconnect.api.feedback.repository;

import com.pgconnect.api.feedback.model.ResidentFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResidentFeedbackRepository extends JpaRepository<ResidentFeedback, String> {
    List<ResidentFeedback> findByUserIdOrderByCreatedAtDesc(String userId);
}
