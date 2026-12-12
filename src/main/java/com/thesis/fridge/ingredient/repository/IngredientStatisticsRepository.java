package com.thesis.fridge.ingredient.repository;

import com.thesis.fridge.ingredient.dto.IngredientNameCountDto;
import com.thesis.fridge.ingredient.dto.IngredientStatsDto;
import com.thesis.fridge.ingredient.entity.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
public interface IngredientStatisticsRepository extends JpaRepository<Ingredient, UUID> {

  @NativeQuery(
          value =
                  """
                  SELECT i.name as ingredientName,
                         count(i.id) as ingredientCount,
                         CAST(DATE_TRUNC('month', i.purchased_at) AS date) as periodStart
                  FROM ingredients i
                  WHERE (i.purchased_at >= :startDate AND i.purchased_at <= :endDate)
                  AND i.household_id = :householdId
                  AND (:ingredientName IS NULL OR :ingredientName = i.name)
                  GROUP BY DATE_TRUNC('month', i.purchased_at), ingredientName
                  ORDER BY ingredientCount DESC;
                  """)
  List<IngredientStatsDto.IngredientStatsRow> countIngredientsMonthlyByPeriodStartAndPeriodEnd(@Param("startDate") LocalDate startDate,
                                                                            @Param("endDate") LocalDate endDate,
                                                                            @Param("householdId") UUID householdId,
                                                                            @Param("ingredientName") String ingredientName);

  @NativeQuery(
          value =
                  """
                  SELECT i.name as ingredientName,
                         count(i.id) as ingredientCount,
                         CAST(DATE_TRUNC('year', i.purchased_at) AS date) as periodStart
                  FROM ingredients i
                  WHERE (i.purchased_at <= :startDate AND i.purchased_at >= :endDate)
                  AND i.household_id = :householdId
                  AND (:ingredientName IS NULL OR :ingredientName = i.name)
                  GROUP BY DATE_TRUNC('year', i.purchased_at), ingredientName
                  ORDER BY ingredientCount DESC;
                  """)
  List<IngredientStatsDto.IngredientStatsRow> countIngredientsYearlyByPeriodStartAndPeriodEnd(@Param("startDate") LocalDate startDate,
                                                                           @Param("endDate") LocalDate endDate,
                                                                           @Param("householdId") UUID householdId,
                                                                           @Param("ingredientName") String ingredientName);

  @NativeQuery(
          value =
                  """
                  SELECT i.name as ingredientName,
                         count(i.id) as ingredientCount,
                         CAST(DATE_TRUNC('week', i.purchased_at) AS date) as periodStart
                  FROM ingredients i
                  WHERE (i.purchased_at >= :startDate AND i.purchased_at <= :endDate)
                  AND i.household_id = :householdId
                  AND (:ingredientName IS NULL OR :ingredientName = i.name)
                  GROUP BY DATE_TRUNC('week', i.purchased_at), ingredientName
                  ORDER BY ingredientCount DESC;
                  """)
  List<IngredientStatsDto.IngredientStatsRow> countIngredientsWeeklyByPeriodStartAndPeriodEnd(@Param("startDate") LocalDate startDate,
                                                                           @Param("endDate") LocalDate endDate,
                                                                           @Param("householdId") UUID householdId,
                                                                           @Param("ingredientName") String ingredientName);

  @NativeQuery(
          value =
                  """
                  SELECT i.name as ingredientName,
                         count(i.id) as ingredientCount
                  FROM ingredients i
                  WHERE (i.purchased_at <= :startDate AND i.purchased_at >= :endDate)
                  AND i.household_id = :householdId
                  AND i.status = :status
                  GROUP BY ingredientName
                  ORDER BY ingredientCount DESC
                  LIMIT :limit;
                  """)
  List<IngredientNameCountDto> countIngredientsByStatusAndByPeriodStartAndPeriodEnd(@Param("startDate") LocalDate startDate,
                                                                                    @Param("endDate") LocalDate endDate,
                                                                                    @Param("householdId") UUID householdId,
                                                                                    @Param("status") String status,
                                                                                    @Param("limit") Integer limit);

  @NativeQuery(
          value =
                  """
                  SELECT DISTINCT i.purchased_at
                  FROM ingredients i
                  WHERE (i.purchased_at >= :startDate AND i.purchased_at <= :endDate)
                  AND i.household_id = :householdId
                  AND i.name = :ingredientName
                  ORDER BY i.purchased_at DESC;
                  """)
  List<LocalDate> getIngredientPurchasedAtList(@Param("startDate") LocalDate startDate,
                                                            @Param("endDate") LocalDate endDate,
                                                            @Param("householdId") UUID householdId,
                                                            @Param("ingredientName") String ingredientName);
  @NativeQuery(
          value =
                  """
                  SELECT count(i.*)
                  FROM ingredients i
                  WHERE (i.purchased_at >= :startDate AND i.purchased_at <= :endDate)
                  AND i.household_id = :householdId
                  AND i.name = :ingredientName
                  GROUP BY i.name;
                  """)
  Double countIngredientByNameAndHousehold(@Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate,
                                           @Param("householdId") UUID householdId,
                                           @Param("ingredientName") String ingredientName);

  @NativeQuery(
          value = """
                  SELECT count(i.*)
                  FROM ingredients i
                  WHERE (i.purchased_at >= :startDate AND i.purchased_at <= :endDate)
                  AND i.household_id = :householdId
                  AND i.name = :ingredientName
                  AND i.status = :status
                  GROUP BY i.name;
                  """)
  Double countIngredientByNameAndHouseholdAndStatus(@Param("startDate") LocalDate startDate,
                                                    @Param("endDate") LocalDate endDate,
                                                    @Param("householdId") UUID householdId,
                                                    @Param("ingredientName") String ingredientName,
                                                    @Param("status") String status);

  Ingredient getTopByNameAndHouseholdIdOrderByPurchasedAtDesc(String name, UUID householdId);

}
