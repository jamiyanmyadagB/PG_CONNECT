package com.pgconnect.api.auth.repository;

import com.pgconnect.api.auth.model.CaretakerInvite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CaretakerInviteRepository extends JpaRepository<CaretakerInvite, String> {
    Optional<CaretakerInvite> findByInviteCodeHash(String inviteCodeHash);
}
