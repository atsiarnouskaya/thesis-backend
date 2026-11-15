package com.thesis.fridge.recepies;

import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;
import java.util.UUID;

@Document
@Data
@Builder
public class RecipeDocument {

    @Id
    private String id;

    private String title;
    private String recipeText;
    private UUID householdId;

    private List<RecipeService.AiRecipeIngredientRow> ingredientRowList;
}
