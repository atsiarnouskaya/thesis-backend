package com.thesis.fridge.ingredient.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record IngredientResponse(
        UUID id,
        UUID householdId,
        String name,
        Integer quantity,
        LocalDate purchasedAt,
        LocalDate expiresAt,
        String notes,
        Instant createdAt,
        Instant updatedAt,
        byte[] ingredientPicture
) {
}
