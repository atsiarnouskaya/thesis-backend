package com.thesis.fridge.household.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateHouseholdRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 2000) String description
) {
}
