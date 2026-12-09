package com.thesis.fridge.recepies;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.types.GenerateContentConfig;
import com.thesis.fridge.AI.AIClient;
import com.thesis.fridge.household.dtos.HouseholdResponse;
import com.thesis.fridge.household.service.HouseholdService;
import com.thesis.fridge.ingredient.IngredientStatus;
import com.thesis.fridge.ingredient.dto.IngredientResponse;
import com.thesis.fridge.ingredient.service.IngredientService;
import com.thesis.fridge.userProfile.UserProfileService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecipeService {
    private final AIClient aiClient;
    private final IngredientService ingredientService;
    private final UserProfileService userService;
    private final RecipeRepository repository;
    private final HouseholdService householdService;



    public record AiRecipeRequest(String ingredientName, int amount, LocalDate expiresAt){};
    public record AiRecipeResponse(String recipeName, String recipeText, List<AiRecipeIngredientRow> ingredientRows){};
    public record AiRecipeIngredientRow(String ingredientName, int amount, boolean isPurchased){};

    public List<AiRecipeResponse> generateRecipe(UUID houseHoldId) throws JsonProcessingException {
        Page<IngredientResponse> ingredients = ingredientService.getIngredientsFiltered(houseHoldId, IngredientStatus.PURCHASED, Pageable.unpaged());
        List<AiRecipeRequest> aiRecipeRequests = ingredients.stream().map(i -> new AiRecipeRequest(i.name(), i.quantity() != null ? i.quantity() : 1, i.expiresAt())).toList();

        Map<String, Object> schema = Map.of(
                "type", "ARRAY",
                "items", Map.of(
                        "type", "OBJECT",
                        "properties", Map.of(
                                "recipeName", Map.of("type", "STRING"),
                                "recipeText", Map.of("type", "STRING"),
                                "ingredientRows", Map.of(
                                        "type", "ARRAY",
                                        "items", Map.of(
                                                "type", "OBJECT",
                                                "properties", Map.of(
                                                        "ingredientName", Map.of("type", "STRING"),
                                                        "amount", Map.of("type", "INTEGER"),
                                                        "isPurchased", Map.of("type", "BOOLEAN")
                                                ),
                                                "required", List.of(
                                                        "ingredientName", "amount", "isPurchased"
                                                )
                                        )
                                )
                        ),
                        "required", List.of(
                                "recipeName", "recipeText", "ingredientRows"
                        )
                )
        );

        GenerateContentConfig config = GenerateContentConfig.builder()
                .responseMimeType("application/json")
                .responseJsonSchema(schema)
                .build();
        String userLanguage = userService.getCurrentUserLanguage().name();
        String response = aiClient.sendRequest("""
                    Wygeneruj 3 przepisy na podstawie listy produktów. jako pole isPurchased ustaw true, gdy produkt jest w lodowce i false w p.p.
                    Uwzględnij terminy ważności, najpierw wykorzystaj te produkty, których termin ważności wkrótce się kończy.
                    Przepisy mogą zawierać produkty poza tej listy.""" + aiRecipeRequests + """
                    Odpowiedź wygeneruj w języku""" + userLanguage, config);
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(response, new TypeReference<List<AiRecipeResponse>>() {});
    }

    public Page<RecipeDocument> getByHousehold(UUID householdId, Pageable pageable) {
        return repository.findAllByHouseholdId(householdId, pageable);
    }

    public RecipeDocument getByID(String recipeId){
        return repository.findById(recipeId).orElse(null);
    }

    public void saveRecipes(List<AiRecipeResponse> aiRecipeResponses, UUID householdId) {
        List<RecipeDocument> documents = new ArrayList<>();

        aiRecipeResponses.forEach(r -> {
            RecipeDocument rd = RecipeDocument.builder()
                    .title(r.recipeName)
                    .recipeText(r.recipeText)
                    .householdId(householdId)
                    .ingredientRowList(r.ingredientRows).build();
            documents.add(rd);
        });
        repository.saveAll(documents);
    }

    public @Nullable Page<RecipeDocument> getAllUserRecipes(Pageable pageable) {
        List<HouseholdResponse> userHouseholds = householdService.getMyHouseholds();
        return repository.findByHouseholdIdIn(userHouseholds.stream().map(HouseholdResponse::id).toList(), pageable);
    }
}
