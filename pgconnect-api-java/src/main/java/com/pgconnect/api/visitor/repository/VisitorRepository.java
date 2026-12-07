package com.pgconnect.api.visitor.repository;

import com.pgconnect.api.visitor.model.Visitor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VisitorRepository extends JpaRepository<Visitor, String> {
    List<Visitor> findByResidentId(String residentId);
    List<Visitor> findByPgId(String pgId);
    Optional<Visitor> findByPassCode(String passCode);
}