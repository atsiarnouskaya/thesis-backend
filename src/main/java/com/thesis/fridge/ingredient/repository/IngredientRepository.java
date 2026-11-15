package com.thesis.fridge.ingredient.repository;

import com.thesis.fridge.ingredient.IngredientStatus;
import com.thesis.fridge.ingredient.entity.Ingredient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IngredientRepository extends JpaRepository<Ingredient, UUID> {

    List<Ingredient> findByHouseholdIdOrderByExpiresAtAscNameAsc(UUID householdId);

    Optional<Ingredient> findByIdAndHouseholdId(UUID id, UUID householdId);

    Page<Ingredient> findAllByStatusAndHouseholdIdOrderByExpiresAtAsc(IngredientStatus status, UUID householdId, Pageable pageable);

    Ingredient findTop1ByHouseholdIdOrderByPurchasedAtAsc(UUID householdId);

    @NativeQuery(
            value =
                    """
                    SELECT i.*
                    FROM ingredients i
                    WHERE (i.purchased_at >= :startDate AND i.purchased_at <= :endDate)
                    AND i.household_id = :householdId
                    AND (:ingredientName IS NULL OR :ingredientName = i.name);
                    """)
    List<Ingredient> getByHouseholdIdOptionalIngredientNameBetweenDates(@Param("startDate") LocalDate startDate,
                                                                        @Param("endDate") LocalDate endDate,
                                                                        @Param("householdId") UUID householdId,
                                                                        @Param("ingredientName") String ingredientName);

    List<Ingredient> findAllByHouseholdIdAndExpiresAtBeforeAndStatus(UUID houseHoldId, LocalDate expDate, IngredientStatus ingredientStatus);
}
