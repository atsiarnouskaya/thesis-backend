package com.thesis.fridge.shoppingList.dto;

import lombok.Data;

import java.util.List;

@Data
public class AcceptGeneratedListRequest {
    private List<IngredientRowForRegression> ingredientRowForRegressionList;
    private String draftId;
    private String shoppingListId;
}
