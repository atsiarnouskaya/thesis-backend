package com.thesis.fridge.household.Repository;

import com.thesis.fridge.household.entities.Household;
import com.thesis.fridge.household.entities.Invitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface HouseholdRepository extends JpaRepository<Household, UUID> {
    Optional<Household> findByInvitation(Invitation invitation);
}
