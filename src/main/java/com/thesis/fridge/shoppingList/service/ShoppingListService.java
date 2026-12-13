package com.thesis.fridge.shoppingList.service;

import com.thesis.fridge.core.ApiException;
import com.thesis.fridge.core.MinMax;
import com.thesis.fridge.core.SecurityUtils;
import com.thesis.fridge.household.dtos.HouseholdResponse;
import com.thesis.fridge.household.service.HouseholdService;
import com.thesis.fridge.ingredient.entity.Ingredient;
import com.thesis.fridge.ingredient.repository.IngredientRepository;
import com.thesis.fridge.ingredient.service.IngredientService;
import com.thesis.fridge.shoppingList.ShoppingListItem;
import com.thesis.fridge.shoppingList.dto.AcceptGeneratedListRequest;
import com.thesis.fridge.shoppingList.dto.IngredientRowForRegression;
import com.thesis.fridge.shoppingList.dto.ShoppingListRequest;
import com.thesis.fridge.shoppingList.dto.ShoppingListResponse;
import com.thesis.fridge.shoppingList.entity.ShoppingList;
import com.thesis.fridge.shoppingList.entity.ShoppingListDraft;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.BiFunction;

@Service
@RequiredArgsConstructor
public class ShoppingListService {
    private final MongoTemplate mongoTemplate;
    private final HouseholdService householdService;
    private final IngredientRepository ingredientRepository;
    private final SecurityUtils securityUtils;
    private final IngredientService ingredientService;
    private final LogisticRegressionService logisticRegressionService;

    public List<ShoppingListResponse> getAllShoppingLists(UUID householdId, Pageable pageable) {
        householdService.assertMembership(householdId);
        Query query = new Query();
        Criteria criteria = Criteria.where("householdId").is(householdId);
        query.addCriteria(criteria).with(pageable);
        List<ShoppingList> shoppingLists = mongoTemplate.find(query, ShoppingList.class);
        return shoppingLists.stream().map(this::mapToResponse).toList();
    }

    public ShoppingListResponse createShoppingList(UUID householdId, ShoppingListRequest shoppingListRequest) {
        householdService.assertMembership(householdId);

        ShoppingList shoppingList = ShoppingList.builder()
                .householdId(householdId)
                .shoppingListDescription(shoppingListRequest.getShoppingListDescription())
                .shoppingListName(shoppingListRequest.getShoppingListName())
                .products(shoppingListRequest.getItems())
                .build();
        mongoTemplate.save(shoppingList);
        return mapToResponse(shoppingList);
    }

    public @Nullable ShoppingListResponse updateShoppingList(UUID householdId, ShoppingListRequest shoppingListRequest, String shoppingListId) {
        householdService.assertMembership(householdId);
        Query query = new Query(Criteria.where("id").is(shoppingListId));
        Update update = new Update()
                .set("shoppingListDescription", shoppingListRequest.getShoppingListDescription())
                .set("shoppingListName", shoppingListRequest.getShoppingListName())
                .set("products", shoppingListRequest.getItems())
                .set("modifiedAt", LocalDateTime.now())
                .set("householdId", householdId);

        FindAndModifyOptions options = FindAndModifyOptions.options()
                .upsert(true)
                .returnNew(true);

        ShoppingList result = mongoTemplate.findAndModify(query, update, options, ShoppingList.class);
        return mapToResponse(result);
    }

    public void deleteShoppingList(UUID householdId, String shoppingListId) {
        householdService.assertMembership(householdId);
        mongoTemplate.remove(new Query(Criteria.where("id").is(shoppingListId)), ShoppingList.class);
    }


    public ShoppingListResponse getShoppingList(UUID householdId, String shoppingListId) {
        householdService.assertMembership(householdId);
        Query query = new Query(Criteria.where("id").is(shoppingListId));

        ShoppingList shoppingList = mongoTemplate.findOne(query, ShoppingList.class);
        if (shoppingList == null) {
            throw new ApiException("No shopping list found", HttpStatus.NOT_FOUND);
        }
        return mapToResponse(shoppingList);
    }

    public ShoppingListResponse createShoppingListDraft(UUID householdId, ShoppingListRequest shoppingListRequest) {
        householdService.assertMembership(householdId);
        ShoppingList list = new ShoppingList();
        ShoppingListDraft draft = new ShoppingListDraft();


        List<Ingredient> ingredients = ingredientService.getIngredientListForRegression(householdId);
        //przygotowanie danych do regresji
        Set<IngredientRowForRegression> ingredientRowForRegressionList = prepareDataForRegression(householdId, ingredients);

        draft.setProducts(ingredientRowForRegressionList);
        draft = mongoTemplate.save(draft);

        List<ShoppingListItem> res = logisticRegressionService.fit(ingredientRowForRegressionList, securityUtils.getCurrentUserId());

        list.setShoppingListName(shoppingListRequest.getShoppingListName());
        list.setShoppingListDescription(shoppingListRequest.getShoppingListDescription());
        list.setHouseholdId(householdId);
        list.setCreatedAt(LocalDateTime.now());
        list.setModifiedAt(LocalDateTime.now());
        list.setDraftId(draft.getId());
        list.setProducts(res);

        mongoTemplate.save(list);

        return ShoppingListResponse.builder()
                .createdAt(list.getCreatedAt())
                .modifiedAt(list.getModifiedAt())
                .shoppingListDescription(list.getShoppingListDescription())
                .shoppingListName(list.getShoppingListName())
                .shoppingListId(list.getId())
                .items(list.getProducts())
                .draftId(list.getDraftId())
                .build();
    }

    private Set<IngredientRowForRegression> prepareDataForRegression(UUID householdId, List<Ingredient> ingredients) {
        List<IngredientRowForRegression> ingredientRowForRegressionList = new ArrayList<>();

        MinMax routineFeatureMinMax = new MinMax(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY);
        MinMax expDateFeatureMinMax = new MinMax(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY);
        MinMax urgencyFeatureMinMax = new MinMax(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY);
        MinMax efficiencyFeatureMinMax = new MinMax(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY);

        // one row per product alias, not per purchased item
        Map<String, List<Ingredient>> ingredientsByAlias = new LinkedHashMap<>();
        for (Ingredient ingredient : ingredients) {
            ingredientsByAlias.computeIfAbsent(ingredient.getAlias(), alias -> new ArrayList<>()).add(ingredient);
        }

        for (List<Ingredient> sameAliasIngredients : ingredientsByAlias.values()) {
            // the other features depend only on the product alias, so any item of the group will do
            Ingredient ingredient = sameAliasIngredients.getFirst();
            double[] features = new double[4];
            features[0] = getFeatureAndUpdateMinMaxValues(ingredient, householdId, routineFeatureMinMax, logisticRegressionService::getRoutineFeature);
            features[1] = getFeatureAndUpdateMinMaxValues(ingredient, householdId, expDateFeatureMinMax, (i, id) -> getMaxExpDateFeature(sameAliasIngredients, id));
            features[2] = getFeatureAndUpdateMinMaxValues(ingredient, householdId, urgencyFeatureMinMax, logisticRegressionService::getUrgencyFeature);
            features[3] = getFeatureAndUpdateMinMaxValues(ingredient, householdId, efficiencyFeatureMinMax, logisticRegressionService::getEfficiencyFeature);

            IngredientRowForRegression ingredientRow = new IngredientRowForRegression(ingredient.getName(), 0, 0, features);
            ingredientRowForRegressionList.add(ingredientRow);
        }

        Set<IngredientRowForRegression> ingredientRowForRegressionSet = new HashSet<>();

        for (IngredientRowForRegression ingredientRowForRegression : ingredientRowForRegressionList) {
            ingredientRowForRegression.setFeatures(normalizeFeatures(ingredientRowForRegression.getFeatures(), routineFeatureMinMax, expDateFeatureMinMax, urgencyFeatureMinMax, efficiencyFeatureMinMax));
            ingredientRowForRegressionSet.add(ingredientRowForRegression);
        }
        return ingredientRowForRegressionSet;
    }


    // 1 if at least one item of the product is about to expire
    private double getMaxExpDateFeature(List<Ingredient> sameAliasIngredients, UUID householdId) {
        return sameAliasIngredients.stream()
                .mapToDouble(ingredient -> logisticRegressionService.getExpDateFeature(ingredient, householdId))
                .max()
                .orElse(0.0);
    }

    private double getFeatureAndUpdateMinMaxValues(Ingredient ingredient, UUID householdId, MinMax minMaxValues, BiFunction<Ingredient, UUID, Double> getFeatureFunc) {
        double feature = getFeatureFunc.apply(ingredient, householdId);
        minMaxValues.update(feature);
        return feature;
    }

    private double[] normalizeFeatures (double[] features, MinMax routineFeatureMinMax, MinMax expDateFeatureMinMax, MinMax urgencyFeatureMinMax, MinMax efficiencyFeatureMinMax) {
        double[] featureNormalized = new double[features.length];
        featureNormalized[0] = logisticRegressionService.normalizeFeature(features[0], routineFeatureMinMax);
        featureNormalized[1] = logisticRegressionService.normalizeFeature(features[1], expDateFeatureMinMax);
        featureNormalized[2] = logisticRegressionService.normalizeFeature(features[2], urgencyFeatureMinMax);
        featureNormalized[3] = logisticRegressionService.normalizeFeature(features[3], efficiencyFeatureMinMax);
        return featureNormalized;
    }

    private ShoppingListResponse mapToResponse(ShoppingList shoppingList) {
        return ShoppingListResponse.builder()
                .householdId(shoppingList.getHouseholdId())
                .shoppingListId(shoppingList.getId())
                .shoppingListName(shoppingList.getShoppingListName())
                .shoppingListDescription(shoppingList.getShoppingListDescription())
                .createdAt(shoppingList.getCreatedAt())
                .modifiedAt(shoppingList.getModifiedAt())
                .items(shoppingList.getProducts())
                .build();
    }

    public ShoppingListResponse acceptGeneratedList(UUID householdId, AcceptGeneratedListRequest acceptGeneratedListRequest) {
        householdService.assertMembership(householdId);

        UUID userId = securityUtils.getCurrentUserId();
        Query query = new Query(Criteria.where("id").is(acceptGeneratedListRequest.getDraftId()));
        ShoppingListDraft draft = mongoTemplate.findOne(query, ShoppingListDraft.class);
        if (draft == null) {
            throw new ApiException("Draft is null", HttpStatus.NOT_FOUND);
        }

        List<IngredientRowForRegression> ingredientRowForRegressionList = draft.getProducts().stream().toList();
        ingredientRowForRegressionList.forEach(ingredientRow -> {
            if (acceptGeneratedListRequest.getIngredientRowForRegressionList().stream().anyMatch(userChose -> userChose.getName().equals(ingredientRow.getName()))) {
                ingredientRow.setLabel(1.0);
            } else {
                ingredientRow.setLabel(0.0);
            }
        });
        logisticRegressionService.updateWeights(userId, ingredientRowForRegressionList);
        List<ShoppingListItem> items = new ArrayList<>();

        acceptGeneratedListRequest.getIngredientRowForRegressionList().forEach(ingredientRow -> {
            ShoppingListItem item = new ShoppingListItem(ingredientRow.getName(), ingredientRow.getQuantity(), false, 0.0);
            items.add(item);
        });

        query = new Query(Criteria.where("id").is(acceptGeneratedListRequest.getShoppingListId()));
        Update update = new Update()
                .set("products", items)
                .set("modifiedAt", LocalDateTime.now());

        FindAndModifyOptions options = FindAndModifyOptions.options()
                .upsert(true)
                .returnNew(true);

        ShoppingList result = mongoTemplate.findAndModify(query, update, options, ShoppingList.class);
        if (result == null) {
            throw new ApiException("Shopping list is null", HttpStatus.NOT_FOUND);
        }

        mongoTemplate.remove(draft);

        return mapToResponse(result);
    }

    public List<ShoppingListResponse> getAllUserRecipes() {
        List<HouseholdResponse> userHouseholds = householdService.getMyHouseholds();
        Query query = new Query();
        Criteria criteria = Criteria.where("householdId").in(userHouseholds.stream().map(HouseholdResponse::id).toList());
        query.addCriteria(criteria);
        List<ShoppingList> shoppingLists = mongoTemplate.find(query, ShoppingList.class);
        return shoppingLists.stream().map(this::mapToResponse).toList();
    }
}


