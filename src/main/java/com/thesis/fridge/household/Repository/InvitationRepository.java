package com.thesis.fridge.household.Repository;

import com.thesis.fridge.household.entities.Invitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;


@Repository
public interface InvitationRepository extends JpaRepository<Invitation, UUID> {
    Optional<Invitation> findByInviteCodeAndExpiresAtAfter(String inviteCode, LocalDateTime now);
}
