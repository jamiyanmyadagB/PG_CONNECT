package com.pgconnect.api.auth.repository;

import com.pgconnect.api.auth.model.Pg;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface PgRepository extends MongoRepository<Pg, String> {
    Optional<Pg> findByJoinCode(String joinCode);
}
