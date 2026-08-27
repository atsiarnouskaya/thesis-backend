package com.thesis.fridge.household.dtos;

import com.thesis.fridge.household.JoinRequestStatus;

import java.time.Instant;
import java.util.UUID;

public record JoinRequestResponse(
        UUID id,
        UUID householdId,
        String householdName,
        UUID userId,
        String displayName,
        String email,
        JoinRequestStatus status,
        Instant requestedAt
) {
}
