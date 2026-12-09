package com.thesis.fridge.ingredient.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record IngredientBatchCreateRequest(
        @NotEmpty @Valid List<IngredientCreateItemRequest> items
) {
}
