package com.thesis.fridge.shoppingList;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ShoppingListItem {
    private String name;
    private double quantity;
    private boolean checked;
}