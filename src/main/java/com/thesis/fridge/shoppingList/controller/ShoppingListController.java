package com.thesis.fridge.shoppingList.controller;

import com.thesis.fridge.recepies.RecipeDocument;
import com.thesis.fridge.shoppingList.dto.AcceptGeneratedListRequest;
import com.thesis.fridge.shoppingList.dto.IngredientRowForRegression;
import com.thesis.fridge.shoppingList.dto.ShoppingListRequest;
import com.thesis.fridge.shoppingList.dto.ShoppingListResponse;
import com.thesis.fridge.shoppingList.service.ShoppingListService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/household/{householdId}/shoppingLists")
@RequiredArgsConstructor
public class ShoppingListController {

    private final ShoppingListService shoppingListService;

    @GetMapping
    public ResponseEntity<List<ShoppingListResponse>> getAllShoppingLists(@PathVariable UUID householdId,
                                                                          Pageable pageable) {
        return ResponseEntity.ok(shoppingListService.getAllShoppingLists(householdId, pageable));
    }

    @GetMapping("/all-shopping-lists")
    ResponseEntity<List<ShoppingListResponse>> getAllUserShoppingLists() {
        return ResponseEntity.ok(shoppingListService.getAllUserRecipes());
    }

    @GetMapping("/{shoppingListId}")
    public ResponseEntity<ShoppingListResponse> getShoppingList(@PathVariable UUID householdId,
                                                                      @PathVariable String shoppingListId) {
        return ResponseEntity.ok(shoppingListService.getShoppingList(householdId, shoppingListId));
    }

    @PostMapping
    public ResponseEntity<ShoppingListResponse> createShoppingList(@PathVariable UUID householdId,
                                                                   @RequestBody ShoppingListRequest shoppingListRequest) {
        return ResponseEntity.ok(shoppingListService.createShoppingList(householdId, shoppingListRequest));
    }

    @PatchMapping("/{shoppingListId}")
    public ResponseEntity<ShoppingListResponse> updateShoppingList(@PathVariable UUID householdId,
                                                                   @RequestBody ShoppingListRequest shoppingListRequest,
                                                                   @PathVariable String shoppingListId) {
        return ResponseEntity.ok(shoppingListService.updateShoppingList(householdId, shoppingListRequest, shoppingListId));
    }

    @DeleteMapping("/{shoppingListId}")
    public ResponseEntity<Void> deleteShoppingList(@PathVariable UUID householdId,
                                                   @PathVariable String shoppingListId) {
        shoppingListService.deleteShoppingList(householdId, shoppingListId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/generateUsingLogisticRegression")
    public ResponseEntity<ShoppingListResponse> generateUsingLogisticRegression(@PathVariable UUID householdId,
                                                                                @RequestBody ShoppingListRequest shoppingListRequest) {
        return ResponseEntity.ok(shoppingListService.createShoppingListDraft(householdId, shoppingListRequest));
    }


    @PostMapping("/acceptGeneratedList")
    public ResponseEntity<ShoppingListResponse> acceptGeneratedList(@PathVariable UUID householdId,
                                                                    @RequestBody AcceptGeneratedListRequest acceptGeneratedListRequest) {
    System.out.println("HERE");
        return ResponseEntity.ok(shoppingListService.acceptGeneratedList(householdId, acceptGeneratedListRequest));
    }


}
