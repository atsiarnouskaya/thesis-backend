package com.thesis.fridge.ingredient.repository;

import com.thesis.fridge.ingredient.dto.FridgeStatsDto;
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
                  SELECT i.alias as ingredientName,
                         count(i.id) as ingredientCount,
                         CAST(DATE_TRUNC('month', i.purchased_at) AS date) as periodStart
                  FROM ingredients i
                  WHERE (i.purchased_at >= :startDate AND i.purchased_at <= :endDate)
                  AND i.household_id = :householdId
                  AND (:alias IS NULL OR :alias = i.alias)
                  GROUP BY DATE_TRUNC('month', i.purchased_at), i.alias
                  ORDER BY ingredientCount DESC;
                  """)
  List<IngredientStatsDto.IngredientStatsRow> countIngredientsMonthlyByPeriodStartAndPeriodEnd(@Param("startDate") LocalDate startDate,
                                                                            @Param("endDate") LocalDate endDate,
                                                                            @Param("householdId") UUID householdId,
                                                                            @Param("alias") String alias);

  @NativeQuery(
          value =
                  """
                  SELECT i.alias as ingredientName,
                         count(i.id) as ingredientCount,
                         CAST(DATE_TRUNC('year', i.purchased_at) AS date) as periodStart
                  FROM ingredients i
                  WHERE (i.purchased_at <= :startDate AND i.purchased_at >= :endDate)
                  AND i.household_id = :householdId
                  AND (:alias IS NULL OR :alias = i.alias)
                  GROUP BY DATE_TRUNC('year', i.purchased_at), i.alias
                  ORDER BY ingredientCount DESC;
                  """)
  List<IngredientStatsDto.IngredientStatsRow> countIngredientsYearlyByPeriodStartAndPeriodEnd(@Param("startDate") LocalDate startDate,
                                                                           @Param("endDate") LocalDate endDate,
                                                                           @Param("householdId") UUID householdId,
                                                                           @Param("alias") String alias);

  @NativeQuery(
          value =
                  """
                  SELECT i.alias as ingredientName,
                         count(i.id) as ingredientCount,
                         CAST(DATE_TRUNC('week', i.purchased_at) AS date) as periodStart
                  FROM ingredients i
                  WHERE (i.purchased_at >= :startDate AND i.purchased_at <= :endDate)
                  AND i.household_id = :householdId
                  AND (:alias IS NULL OR :alias = i.alias)
                  GROUP BY DATE_TRUNC('week', i.purchased_at), i.alias
                  ORDER BY ingredientCount DESC;
                  """)
  List<IngredientStatsDto.IngredientStatsRow> countIngredientsWeeklyByPeriodStartAndPeriodEnd(@Param("startDate") LocalDate startDate,
                                                                           @Param("endDate") LocalDate endDate,
                                                                           @Param("householdId") UUID householdId,
                                                                           @Param("alias") String alias);

  @NativeQuery(
          value =
                  """
                  SELECT i.alias as ingredientName,
                         count(i.id) as ingredientCount
                  FROM ingredients i
                  WHERE (i.purchased_at <= :startDate AND i.purchased_at >= :endDate)
                  AND i.household_id = :householdId
                  AND i.status = :status
                  GROUP BY i.alias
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
                  AND i.alias = :alias
                  ORDER BY i.purchased_at DESC;
                  """)
  List<LocalDate> getIngredientPurchasedAtList(@Param("startDate") LocalDate startDate,
                                                            @Param("endDate") LocalDate endDate,
                                                            @Param("householdId") UUID householdId,
                                                            @Param("alias") String alias);
  @NativeQuery(
          value =
                  """
                  SELECT count(i.*)
                  FROM ingredients i
                  WHERE (i.purchased_at >= :startDate AND i.purchased_at <= :endDate)
                  AND i.household_id = :householdId
                  AND i.alias = :alias
                  GROUP BY i.alias;
                  """)
  Double countIngredientByAliasAndHousehold(@Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate,
                                           @Param("householdId") UUID householdId,
                                           @Param("alias") String alias);

  @NativeQuery(
          value = """
                  SELECT count(i.*)
                  FROM ingredients i
                  WHERE (i.purchased_at >= :startDate AND i.purchased_at <= :endDate)
                  AND i.household_id = :householdId
                  AND i.alias = :alias
                  AND i.status = :status
                  GROUP BY i.alias;
                  """)
  Double countIngredientByAliasAndHouseholdAndStatus(@Param("startDate") LocalDate startDate,
                                                    @Param("endDate") LocalDate endDate,
                                                    @Param("householdId") UUID householdId,
                                                    @Param("alias") String alias,
                                                    @Param("status") String status);

  @NativeQuery(
          value = """
                  SELECT count(*) FILTER (WHERE i.expires_at > :freshAfter) as fresh,
                         count(*) FILTER (WHERE i.expires_at >= :today AND i.expires_at <= :expiringSoonUntil) as expiringSoon,
                         count(*) FILTER (WHERE i.expires_at < :today) as expired
                  FROM ingredients i
                  WHERE i.household_id = :householdId
                  AND i.status IN ('PURCHASED', 'EXPIRED');
                  """)
  FridgeStatsDto countFridgeStats(@Param("householdId") UUID householdId,
                                  @Param("today") LocalDate today,
                                  @Param("expiringSoonUntil") LocalDate expiringSoonUntil,
                                  @Param("freshAfter") LocalDate freshAfter);

  Ingredient getTopByAliasAndHouseholdIdOrderByPurchasedAtDesc(String alias, UUID householdId);

}
