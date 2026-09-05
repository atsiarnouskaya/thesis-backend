package com.thesis.fridge.shoppingList.controller;

import com.thesis.fridge.shoppingList.dto.ShoppingListResponse;
import com.thesis.fridge.shoppingList.service.ShoppingListService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/householdId/{householdId}/shoppingLists")
@RequiredArgsConstructor
public class ShoppingListController {

    private final ShoppingListService shoppingListService;

    @GetMapping()
    public ResponseEntity<List<ShoppingListResponse>> getAllShoppingLists(@PathVariable UUID householdId,
                                                                          Pageable pageable) {
        return ResponseEntity.ok(shoppingListService.getAllShoppingLists(householdId, pageable));
    }
}
