package com.thesis.fridge.shoppingList.dto;

import com.thesis.fridge.shoppingList.ShoppingListItem;
import lombok.Builder;
import lombok.Data;
import org.bson.types.ObjectId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class ShoppingListResponse {
    private UUID householdId;
    private String shoppingListId;
    private String draftId;
    private String shoppingListName;
    private String shoppingListDescription;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
    private List<ShoppingListItem> items;
}
