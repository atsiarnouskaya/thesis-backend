package com.thesis.fridge.shoppingList.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class ShoppingListResponse {
    private UUID shoppingListId;
    private String shoppingListName;
}
