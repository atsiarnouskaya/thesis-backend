package com.thesis.fridge.household.dtos;

import com.thesis.fridge.household.MemberRole;

import java.time.Instant;
import java.util.UUID;

public record HouseholdResponse(
        UUID id,
        String name,
        InvitationResponse invitationWithQr,
        MemberRole myRole,
        Instant createdAt
) {
}