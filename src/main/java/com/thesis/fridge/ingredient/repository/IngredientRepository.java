package com.thesis.fridge.ingredient.repository;

import com.thesis.fridge.ingredient.IngredientStatus;
import com.thesis.fridge.ingredient.entity.Ingredient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IngredientRepository extends JpaRepository<Ingredient, UUID> {

    List<Ingredient> findByHouseholdIdOrderByExpiresAtAscNameAsc(UUID householdId);

    Optional<Ingredient> findByIdAndHouseholdId(UUID id, UUID householdId);

    Page<Ingredient> findAllByStatusAndHouseholdIdOrderByExpiresAtAsc(IngredientStatus status, UUID householdId, Pageable pageable);

    Ingredient findTop1ByHouseholdIdOrderByPurchasedAtAsc(UUID householdId);
}
