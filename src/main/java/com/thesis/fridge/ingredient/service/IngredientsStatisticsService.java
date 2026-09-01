package com.thesis.fridge.ingredient.service;

import com.thesis.fridge.core.Enums.Granularity;
import com.thesis.fridge.household.service.HouseholdService;
import com.thesis.fridge.ingredient.IngredientStatus;
import com.thesis.fridge.ingredient.dto.IngredientNameCountDto;
import com.thesis.fridge.ingredient.dto.IngredientStatsDto;
import com.thesis.fridge.ingredient.entity.Ingredient;
import com.thesis.fridge.ingredient.repository.IngredientRepository;
import com.thesis.fridge.ingredient.repository.IngredientStatisticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IngredientsStatisticsService {
    private final IngredientStatisticsRepository ingredientStatisticsRepository;
    private final HouseholdService householdService;
    private final IngredientRepository ingredientRepository;

    public IngredientStatsDto getStatistics(UUID householdId, Granularity granularity, LocalDate startDate, LocalDate endDate, String ingredientName) {
        householdService.assertMembership(householdId);
        Ingredient theOldestIngredient = ingredientRepository.findTop1ByHouseholdIdOrderByPurchasedAtAsc(householdId);
        if (startDate == null) startDate = LocalDate.now();
        if (endDate == null) endDate = theOldestIngredient.getPurchasedAt();
        List<IngredientStatsDto.IngredientStatsRow> result = countIngredientsByGranularityBetweenDates(granularity, startDate, endDate, householdId, ingredientName);

        return IngredientStatsDto.builder().data(result).firstProductDate(endDate).build();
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

    //najczesciej spozywane produkty
    //najczesciej wyrzucane produkty
    //Odstępy między zakupami (inter-purchase interval)
}
