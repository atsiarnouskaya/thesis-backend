package com.thesis.fridge.household.Repository;

import com.thesis.fridge.household.JoinRequestStatus;
import com.thesis.fridge.household.entities.HouseholdJoinRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HouseholdJoinRequestRepository extends JpaRepository<HouseholdJoinRequest, UUID> {

    List<HouseholdJoinRequest> findByHouseholdIdAndStatus(UUID householdId, JoinRequestStatus status);

    List<HouseholdJoinRequest> findByUserIdAndStatus(UUID userId, JoinRequestStatus status);

    Optional<HouseholdJoinRequest> findByHouseholdIdAndUserId(UUID householdId, UUID userId);

    Optional<HouseholdJoinRequest> findByHouseholdIdAndUserIdAndStatus(
            UUID householdId,
            UUID userId,
            JoinRequestStatus status);
}
