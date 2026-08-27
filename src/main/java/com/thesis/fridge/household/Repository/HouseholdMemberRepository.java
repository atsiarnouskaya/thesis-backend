package com.thesis.fridge.household.Repository;

import com.thesis.fridge.household.entities.Household;
import com.thesis.fridge.household.entities.HouseholdMember;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HouseholdMemberRepository extends JpaRepository<HouseholdMember, UUID> {
    boolean existsByHouseholdIdAndUserId(UUID id, UUID userId);

    List<HouseholdMember> findByUserId(UUID userId);

    List<HouseholdMember> findByHouseholdId(UUID householdId);

    HouseholdMember findByHouseholdIdAndUserId(UUID id, UUID userId);
}

