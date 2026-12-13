package com.thesis.fridge.shoppingList.service;

import com.thesis.fridge.algorithms.LogisticRegression.LogisticRegressionModel;
import com.thesis.fridge.auth.entities.User;
import com.thesis.fridge.auth.repository.UserInfoRepository;
import com.thesis.fridge.core.MinMax;
import com.thesis.fridge.ingredient.IngredientStatus;
import com.thesis.fridge.ingredient.entity.Ingredient;
import com.thesis.fridge.ingredient.repository.IngredientStatisticsRepository;
import com.thesis.fridge.ingredient.service.IngredientsStatisticsService;
import com.thesis.fridge.shoppingList.ShoppingListItem;
import com.thesis.fridge.shoppingList.dto.IngredientRowForRegression;
import com.thesis.fridge.shoppingList.entity.LogisticRegressionWeights;
import com.thesis.fridge.shoppingList.repository.LogisticRegressionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class LogisticRegressionService {
    private final LogisticRegressionRepository logisticRegressionRepository;
    private final IngredientStatisticsRepository ingredientStatisticsRepository;
    private final IngredientsStatisticsService ingredientsStatisticsService;
    private final UserInfoRepository userInfoRepository;

    public LogisticRegressionWeights getUserLogisticRegressionModel(UUID userId) {
        User user = userInfoRepository.findById(userId).get();
        Optional<LogisticRegressionWeights> weights = logisticRegressionRepository.findByUser_Id(userId);
        if (weights.isPresent()) {
            return weights.get();
        } else {
            LogisticRegressionWeights logisticRegressionWeights = new LogisticRegressionWeights();
            logisticRegressionWeights.setUser(user);
            logisticRegressionWeights.setDefaultWeights();
            logisticRegressionRepository.save(logisticRegressionWeights);
            return logisticRegressionWeights;
        }
    }

    public List<ShoppingListItem> fit(Set<IngredientRowForRegression> data, UUID userId) {
        LogisticRegressionWeights userWeights = getUserLogisticRegressionModel(userId);
        LogisticRegressionModel model = new LogisticRegressionModel(0.001,
                new double[] {userWeights.getWeightRoutine(), userWeights.getWeightExpDate(), userWeights.getWeightUrgency(), userWeights.getWeightEfficiency()},
                userWeights.getBias());


        Set<ShoppingListItem> result = new HashSet<>();
        for (IngredientRowForRegression ingredientRow : data) {
            double probability = model.predictOne(ingredientRow.getFeatures());
            result.add(new ShoppingListItem(ingredientRow.getName(), 0, false, probability));
        }
        double probabilityMean = result
                .stream()
                .reduce(
                        Double.parseDouble("0.0"),
                        (partialProbability,r) -> (partialProbability + r.getProbability()),
                        Double::sum)
                / result.size();
        // tolerance: with equal probabilities the mean may be minimally higher due to rounding
        double threshold = probabilityMean - 1e-9;
        return result.stream().filter(r -> r.getProbability() >= threshold).toList();
    }

    @Async
    @Transactional
    public void updateWeights(UUID userId, List<IngredientRowForRegression> data ) {
        LogisticRegressionWeights userWeights = getUserLogisticRegressionModel(userId);
        LogisticRegressionModel model = new LogisticRegressionModel(0.001,
                new double[] {userWeights.getWeightRoutine(), userWeights.getWeightExpDate(), userWeights.getWeightUrgency(), userWeights.getWeightEfficiency()},
                userWeights.getBias());

        model.updateWeights(data.stream().toList());

        double[] updatedWeights = model.getWeights();
        userWeights.setWeightRoutine(updatedWeights[0]);
        userWeights.setWeightExpDate(updatedWeights[1]);
        userWeights.setWeightUrgency(updatedWeights[2]);
        userWeights.setWeightEfficiency(updatedWeights[3]);
        userWeights.setBias(model.getBias());
        logisticRegressionRepository.save(userWeights);
    }

    public double normalizeFeature(double feature, MinMax featureMinMax) {
        double range = featureMinMax.getMax() - featureMinMax.getMin();
        if (range == 0) {
            return 0.0;
        }
        return (feature - featureMinMax.getMin()) / range;
    }

    public double getRoutineFeature(Ingredient ingredient, UUID householdId) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(6);
        return ingredientStatisticsRepository.countIngredientByAliasAndHousehold(startDate, endDate, householdId, ingredient.getAlias());
    }

    public double getExpDateFeature(Ingredient ingredient, UUID householdId) {
        if (ingredient.getStatus().equals(IngredientStatus.PURCHASED)) {
            if (ChronoUnit.DAYS.between(LocalDate.now(), ingredient.getExpiresAt()) <= 2) {
                return 1;
            } else {
                return 0;
            }
        }
        return 0;
    }

    public double getUrgencyFeature(Ingredient ingredient, UUID householdId) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(6);
        double normalInterval = ingredientsStatisticsService.getInterPurchaseIntervalForIngredient(startDate, endDate, ingredient, householdId);
        double dateFromLastPurchase = ingredientsStatisticsService.daysFromLastPurchase(ingredient);
        double delay = dateFromLastPurchase - normalInterval;
        return normalInterval == 0.0 ? 0.0 : delay / normalInterval;
    }

    public double getEfficiencyFeature(Ingredient ingredient, UUID householdId) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(6);
        Double consumed = ingredientStatisticsRepository.countIngredientByAliasAndHouseholdAndStatus(startDate, endDate, householdId, ingredient.getAlias(), IngredientStatus.CONSUMED.name());
        Double discarded = ingredientStatisticsRepository.countIngredientByAliasAndHouseholdAndStatus(startDate, endDate, householdId, ingredient.getAlias(), IngredientStatus.DISCARD.name());

        consumed = consumed == null ? 0 : consumed;
        discarded  = discarded == null ? 0 : discarded;
        return (consumed + 1) / (consumed + discarded + 2);
    }
}
