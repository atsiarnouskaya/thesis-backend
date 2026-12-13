package com.thesis.fridge.ingredient.controller;

import com.thesis.fridge.core.Enums.Granularity;
import com.thesis.fridge.ingredient.IngredientStatus;
import com.thesis.fridge.ingredient.dto.FridgeStatsDto;
import com.thesis.fridge.ingredient.dto.IngredientNameCountDto;
import com.thesis.fridge.ingredient.dto.IngredientStatsDto;
import com.thesis.fridge.ingredient.dto.InterPurchaseIntervalDto;
import com.thesis.fridge.ingredient.service.IngredientsStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/household/{householdId}/statistics")
@RequiredArgsConstructor
public class IngredientStatisticsController {
    private final IngredientsStatisticsService ingredientsStatisticsService;

    @GetMapping
    public ResponseEntity<IngredientStatsDto> getStatistics(@PathVariable UUID householdId,
                                                              @RequestParam Granularity granularity,
                                                              @RequestParam(required = false) LocalDate startTime,
                                                              @RequestParam(required = false) LocalDate endTime,
                                                              @RequestParam(required = false) String ingredientName) {
        return ResponseEntity.ok(ingredientsStatisticsService.getStatistics(householdId, granularity, startTime, endTime, ingredientName));
    }

    @GetMapping("/fridgeStats")
    public ResponseEntity<FridgeStatsDto> getFridgeStats(@PathVariable UUID householdId) {
        return ResponseEntity.ok(ingredientsStatisticsService.getFridgeStats(householdId));
    }

    @GetMapping("/status")
    public ResponseEntity<List<IngredientNameCountDto>> countProductsByStatus(@PathVariable UUID householdId,
                                                                              @RequestParam(required = false) LocalDate startTime,
                                                                              @RequestParam(required = false) LocalDate endTime,
                                                                              @RequestParam IngredientStatus status,
                                                                              @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(ingredientsStatisticsService.statsByProductStatus(startTime, endTime, householdId, status, limit));
    }

    @GetMapping("/inter-purchase")
    public ResponseEntity<List<InterPurchaseIntervalDto>> interPurchaseInterval(@PathVariable UUID householdId,
                                                                               @RequestParam(required = false) LocalDate startTime,
                                                                               @RequestParam(required = false) LocalDate endTime) {

        return ResponseEntity.ok(ingredientsStatisticsService.getInterPurchaseIntervalForIngrInHousehold(startTime, endTime, householdId));
    }
}
