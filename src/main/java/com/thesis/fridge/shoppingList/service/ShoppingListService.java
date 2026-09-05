package com.thesis.fridge.shoppingList.service;

import com.thesis.fridge.shoppingList.dto.ShoppingListResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShoppingListService {
    private final MongoTemplate mongoTemplate;

    public List<ShoppingListResponse> getAllShoppingLists(UUID householdId, Pageable pageable) {
        return List.of();
    }
}


