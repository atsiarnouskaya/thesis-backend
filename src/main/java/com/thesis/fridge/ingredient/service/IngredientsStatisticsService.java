package com.thesis.fridge.ingredient.service;

import com.thesis.fridge.core.Enums.Granularity;
import com.thesis.fridge.household.service.HouseholdService;
import com.thesis.fridge.ingredient.IngredientStatus;
import com.thesis.fridge.ingredient.ProductAliasNormalizer;
import com.thesis.fridge.ingredient.dto.FridgeStatsDto;
import com.thesis.fridge.ingredient.dto.IngredientNameCountDto;
import com.thesis.fridge.ingredient.dto.IngredientStatsDto;
import com.thesis.fridge.ingredient.dto.InterPurchaseIntervalDto;
import com.thesis.fridge.ingredient.entity.Ingredient;
import com.thesis.fridge.ingredient.repository.IngredientRepository;
import com.thesis.fridge.ingredient.repository.IngredientStatisticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;


@Service
@RequiredArgsConstructor
public class IngredientsStatisticsService {
    private static final int FRESH_AFTER_DAYS = 7;
    private static final int EXPIRING_SOON_DAYS = 3;

    private final IngredientStatisticsRepository ingredientStatisticsRepository;
    private final HouseholdService householdService;
    private final IngredientRepository ingredientRepository;

    public FridgeStatsDto getFridgeStats(UUID householdId) {
        householdService.assertMembership(householdId);
        LocalDate today = LocalDate.now();

        return ingredientStatisticsRepository.countFridgeStats(
                householdId, today, today.plusDays(EXPIRING_SOON_DAYS), today.plusDays(FRESH_AFTER_DAYS));
    }

    public IngredientStatsDto getStatistics(UUID householdId, Granularity granularity, LocalDate startDate, LocalDate endDate, String ingredientName) {
        householdService.assertMembership(householdId);
        Ingredient theOldestIngredient = ingredientRepository.findTop1ByHouseholdIdOrderByPurchasedAtAsc(householdId);
        if (startDate == null) startDate = theOldestIngredient.getPurchasedAt();
        if (endDate == null) endDate = LocalDate.now();
        List<IngredientStatsDto.IngredientStatsRow> result = countIngredientsByGranularityBetweenDates(granularity, startDate, endDate, householdId, ProductAliasNormalizer.normalize(ingredientName));

        return IngredientStatsDto.builder().data(result).firstProductDate(startDate).build();
    }

    private List<IngredientStatsDto.IngredientStatsRow> countIngredientsByGranularityBetweenDates(Granularity granularity, LocalDate startDate, LocalDate endDate, UUID householdId, String ingredientName) {
        switch (granularity){
            case MONTH -> {
                List<IngredientStatsDto.IngredientStatsRow> resultList = ingredientStatisticsRepository.countIngredientsWeeklyByPeriodStartAndPeriodEnd(startDate, endDate, householdId, ingredientName);
                return resolvePeriodBoundsForMonthGranularity(resultList);
            }
            case YEAR -> {
                List<IngredientStatsDto.IngredientStatsRow> resultList = ingredientStatisticsRepository.countIngredientsMonthlyByPeriodStartAndPeriodEnd(startDate, endDate, householdId, ingredientName);
                return resolvePeriodBoundsForYearGranularity(resultList);}
            default -> throw new IllegalArgumentException("Invalid Granularity");
        }
    }

    private List<IngredientStatsDto.IngredientStatsRow> resolvePeriodBoundsForYearGranularity(List<IngredientStatsDto.IngredientStatsRow> resultList) {
        return resultList
                .stream()
                .map(ingredientStatsDto -> {
                    ingredientStatsDto.setPeriodEnd(ingredientStatsDto.getPeriodStart().plusMonths(1));
                    return ingredientStatsDto;
                }).toList();
    }

    private List<IngredientStatsDto.IngredientStatsRow> resolvePeriodBoundsForMonthGranularity(List<IngredientStatsDto.IngredientStatsRow> resultList) {
        return resultList
                .stream()
                .map(ingredientStatsDto -> {
                    ingredientStatsDto.setPeriodEnd(ingredientStatsDto.getPeriodStart().plusWeeks(1));
                    return ingredientStatsDto;
                }).toList();
    }

    public List<IngredientNameCountDto> statsByProductStatus(LocalDate startDate, LocalDate endDate, UUID householdId, IngredientStatus status, Integer limit) {
        householdService.assertMembership(householdId);
        Ingredient theOldestIngredient = ingredientRepository.findTop1ByHouseholdIdOrderByPurchasedAtAsc(householdId);

        if (limit == null) limit = 10;
        if (startDate == null) startDate = LocalDate.now();
        if (endDate == null) endDate = theOldestIngredient.getPurchasedAt();

        return ingredientStatisticsRepository
                .countIngredientsByStatusAndByPeriodStartAndPeriodEnd(startDate, endDate, householdId, status.name(), limit);

    }

    public List<InterPurchaseIntervalDto> getInterPurchaseIntervalForIngrInHousehold(LocalDate startDate, LocalDate endDate, UUID householdId) {
        householdService.assertMembership(householdId);
        Ingredient theOldestIngredient = ingredientRepository.findTop1ByHouseholdIdOrderByPurchasedAtAsc(householdId);

        if (startDate == null) startDate = theOldestIngredient.getPurchasedAt();
        if (endDate == null) endDate = LocalDate.now();

        List<Ingredient> ingredients = ingredientRepository.getByHouseholdIdOptionalIngredientNameBetweenDates(startDate, endDate, householdId, null);
        Set<InterPurchaseIntervalDto> result = new HashSet<>();
        LocalDate finalStartDate = startDate;
        LocalDate finalEndDate = endDate;
    ingredients.forEach(
        i -> {
          result.add(countInterPurchaseInterval(finalStartDate, finalEndDate, i));
        });

        return result.stream().filter(Objects::nonNull).sorted(Comparator.comparing(InterPurchaseIntervalDto::getInterval)).toList();
    }

    public double getInterPurchaseIntervalForIngredient(LocalDate startDate, LocalDate endDate, Ingredient ingredient, UUID householdId) {
        InterPurchaseIntervalDto interPurchaseIntervalDto = countInterPurchaseInterval(startDate, endDate, ingredient);
        if (interPurchaseIntervalDto == null) return 0.0;
        return interPurchaseIntervalDto.getInterval();
    }

    public double daysFromLastPurchase(Ingredient ingredient) {
        Ingredient ingredientFromDB = ingredientStatisticsRepository.getTopByAliasAndHouseholdIdOrderByPurchasedAtDesc(ingredient.getAlias(), ingredient.getHouseholdId());

        return ChronoUnit.DAYS.between(ingredientFromDB.getPurchasedAt(), LocalDate.now());
    }

    private InterPurchaseIntervalDto countInterPurchaseInterval(LocalDate startDate, LocalDate endDate, Ingredient ingredient) {
        List<LocalDate> ingredientPurchasedAtList = ingredientStatisticsRepository
                .getIngredientPurchasedAtList(startDate, endDate, ingredient.getHouseholdId(), ingredient.getAlias());

        if (ingredientPurchasedAtList.size() == 1) {
            return null;
        }

        List<Long> diff = new ArrayList<>();

        for (int i = 1; i < ingredientPurchasedAtList.size(); i++) {
            long daysBetween = ChronoUnit.DAYS.between(ingredientPurchasedAtList.get(i), ingredientPurchasedAtList.get(i - 1));

            diff.add(daysBetween);
        }

        List<Long> diffSorted = diff.stream().sorted(Long::compare).toList();
        long median;
        int halfElements = diffSorted.size() / 2;
        if (diffSorted.size() % 2 == 0) {
            median = (diffSorted.get(halfElements - 1) + diffSorted.get(halfElements)) / 2;
        } else {
            median = diffSorted.get(halfElements);
        }

        return InterPurchaseIntervalDto.builder()
                .ingredientName(ingredient.getAlias())
                .interval(median)
                .firstPurchaseDate(ingredientPurchasedAtList.getLast())
                .lastPurchaseDate(ingredientPurchasedAtList.getFirst())
                .build();
    }
}
