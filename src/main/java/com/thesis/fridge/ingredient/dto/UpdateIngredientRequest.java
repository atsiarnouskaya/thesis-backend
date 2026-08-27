package com.thesis.fridge.ingredient.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

public record UpdateIngredientRequest(
        @NotBlank @Size(max = 255) String name,
        MultipartFile image,
        @NotNull LocalDate purchasedAt,
        @NotNull LocalDate expiresAt,
        @Size(max = 2000) String notes
) {
}
