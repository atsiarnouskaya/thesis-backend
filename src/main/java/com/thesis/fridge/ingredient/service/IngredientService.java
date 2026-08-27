package com.thesis.fridge.ingredient.service;

import com.thesis.fridge.core.ApiException;
import com.thesis.fridge.household.service.HouseholdService;
import com.thesis.fridge.ingredient.dto.CreateIngredientRequest;
import com.thesis.fridge.ingredient.dto.IngredientResponse;
import com.thesis.fridge.ingredient.dto.UpdateIngredientRequest;
import com.thesis.fridge.ingredient.entity.Ingredient;
import com.thesis.fridge.ingredient.repository.IngredientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IngredientService {

    private final IngredientRepository ingredientRepository;
    private final HouseholdService householdService;

    public List<IngredientResponse> list(UUID householdId) {
        householdService.assertMembership(householdId);
        return ingredientRepository.findByHouseholdIdOrderByExpiresAtAscNameAsc(householdId).stream()
                .map(this::toResponse)
                .toList();
    }

    public IngredientResponse get(UUID householdId, UUID ingredientId) {
        householdService.assertMembership(householdId);
        return toResponse(findIngredient(householdId, ingredientId));
    }

    @Transactional
    public IngredientResponse create(UUID householdId, CreateIngredientRequest request) {
        householdService.assertMembership(householdId);
        validateDates(request.purchasedAt(), request.expiresAt());

        Ingredient ingredient = Ingredient.builder()
                .householdId(householdId)
                .name(request.name().trim())
                .purchasedAt(request.purchasedAt())
                .expiresAt(request.expiresAt())
                .notes(normalizeNotes(request.notes()))
                .build();

        return toResponse(ingredientRepository.save(ingredient));
    }

    @Transactional
    public IngredientResponse update(UUID householdId, UUID ingredientId, UpdateIngredientRequest request) {
        householdService.assertMembership(householdId);
        validateDates(request.purchasedAt(), request.expiresAt());

        Ingredient ingredient = findIngredient(householdId, ingredientId);
        ingredient.setName(request.name().trim());
        ingredient.setPurchasedAt(request.purchasedAt());
        ingredient.setExpiresAt(request.expiresAt());
        ingredient.setNotes(normalizeNotes(request.notes()));

        return toResponse(ingredientRepository.save(ingredient));
    }

    @Transactional
    public void delete(UUID householdId, UUID ingredientId) {
        householdService.assertMembership(householdId);
        Ingredient ingredient = findIngredient(householdId, ingredientId);
        ingredientRepository.delete(ingredient);
    }

    private Ingredient findIngredient(UUID householdId, UUID ingredientId) {
        return ingredientRepository.findByIdAndHouseholdId(ingredientId, householdId)
                .orElseThrow(() -> new ApiException("Ingredient not found", HttpStatus.NOT_FOUND));
    }

    private void validateDates(java.time.LocalDate purchasedAt, java.time.LocalDate expiresAt) {
        if (expiresAt.isBefore(purchasedAt)) {
            throw new ApiException("Expiration date cannot be before purchase date", HttpStatus.BAD_REQUEST);
        }
    }

    private String normalizeNotes(String notes) {
        if (notes == null) {
            return null;
        }
        String trimmed = notes.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private IngredientResponse toResponse(Ingredient ingredient) {
        return new IngredientResponse(
                ingredient.getId(),
                ingredient.getHouseholdId(),
                ingredient.getName(),
                ingredient.getPurchasedAt(),
                ingredient.getExpiresAt(),
                ingredient.getNotes(),
                ingredient.getCreatedAt(),
                ingredient.getUpdatedAt());
    }
}
