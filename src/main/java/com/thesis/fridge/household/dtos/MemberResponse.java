package com.thesis.fridge.household.dtos;

import com.thesis.fridge.household.MemberRole;

import java.time.Instant;
import java.util.UUID;

public record MemberResponse(
        UUID id,
        UUID userId,
        String displayName,
        String email,
        MemberRole role,
        Instant joinedAt
) {
}