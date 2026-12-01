package com.pgconnect.api.auth.repository;

import com.pgconnect.api.auth.model.CaretakerInvite;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface CaretakerInviteRepository extends MongoRepository<CaretakerInvite, String> {
    Optional<CaretakerInvite> findByInviteCodeHash(String inviteCodeHash);
}
