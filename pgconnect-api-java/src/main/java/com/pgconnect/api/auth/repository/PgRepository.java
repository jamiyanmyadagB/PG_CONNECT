package com.pgconnect.api.auth.repository;

import com.pgconnect.api.auth.model.Pg;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PgRepository extends JpaRepository<Pg, String> {
    Optional<Pg> findByJoinCode(String joinCode);
}
