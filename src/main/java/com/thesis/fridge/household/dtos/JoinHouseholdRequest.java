package com.thesis.fridge.household.dtos;

import jakarta.validation.constraints.NotBlank;

public record JoinHouseholdRequest(
        @NotBlank String inviteCode
) {
}
