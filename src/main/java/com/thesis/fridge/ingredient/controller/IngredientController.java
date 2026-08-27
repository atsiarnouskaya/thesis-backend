package com.thesis.fridge.ingredient.controller;

import com.thesis.fridge.ingredient.dto.CreateIngredientRequest;
import com.thesis.fridge.ingredient.dto.IngredientResponse;
import com.thesis.fridge.ingredient.dto.UpdateIngredientRequest;
import com.thesis.fridge.ingredient.service.IngredientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/household/{householdId}/ingredients")
public class IngredientController {

    private final IngredientService ingredientService;

    @GetMapping
    public ResponseEntity<List<IngredientResponse>> list(@PathVariable UUID householdId) {
        return ResponseEntity.ok(ingredientService.list(householdId));
    }

    @GetMapping("/{ingredientId}")
    public ResponseEntity<IngredientResponse> get(
            @PathVariable UUID householdId,
            @PathVariable UUID ingredientId) {
        return ResponseEntity.ok(ingredientService.get(householdId, ingredientId));
    }

    @PostMapping
    public ResponseEntity<IngredientResponse> create(
            @PathVariable UUID householdId,
            @Valid @RequestBody CreateIngredientRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ingredientService.create(householdId, request));
    }

    @PutMapping("/{ingredientId}")
    public ResponseEntity<IngredientResponse> update(
            @PathVariable UUID householdId,
            @PathVariable UUID ingredientId,
            @Valid @RequestBody UpdateIngredientRequest request) {
        return ResponseEntity.ok(ingredientService.update(householdId, ingredientId, request));
    }

    @DeleteMapping("/{ingredientId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID householdId,
            @PathVariable UUID ingredientId) {
        ingredientService.delete(householdId, ingredientId);
        return ResponseEntity.noContent().build();
    }
}
