package com.thesis.fridge.ingredient.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record IngredientCreateItemRequest(
        @NotBlank @Size(max = 255) String name,
        Integer quantity,
        @NotNull LocalDate purchasedAt,
        LocalDate expiresAt,
        @Size(max = 2000) String notes
) {
}
