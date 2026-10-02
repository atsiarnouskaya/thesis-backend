package com.thesis.fridge.shoppingList.dto;

import com.thesis.fridge.shoppingList.ShoppingListItem;
import lombok.Data;

import java.util.List;


@Data
public class ShoppingListRequest {
    private String shoppingListName;
    private String shoppingListDescription;
    private List<ShoppingListItem> items;
}
