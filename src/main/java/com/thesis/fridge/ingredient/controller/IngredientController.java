package com.thesis.fridge.ingredient.controller;

import com.thesis.fridge.ingredient.IngredientStatus;
import com.thesis.fridge.ingredient.dto.BarcodeProductResponse;
import com.thesis.fridge.ingredient.dto.IngredientBatchCreateRequest;
import com.thesis.fridge.ingredient.dto.IngredientResponse;
import com.thesis.fridge.ingredient.dto.IngredientActionRequest;
import com.thesis.fridge.ingredient.service.IngredientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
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

    @GetMapping("/barcode/{barcode}")
    public ResponseEntity<BarcodeProductResponse> lookupByBarcode(
            @PathVariable UUID householdId,
            @PathVariable String barcode) {
        return ResponseEntity.ok(ingredientService.lookupByBarcode(householdId, barcode));
    }

    @PostMapping(value = "/barcode/scan", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BarcodeProductResponse> scanBarcodeFromImage(
            @PathVariable UUID householdId,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(ingredientService.scanBarcodeFromImage(householdId, file));
    }

    @GetMapping("/{ingredientId}")
    public ResponseEntity<IngredientResponse> get(
            @PathVariable UUID householdId,
            @PathVariable UUID ingredientId) {
        return ResponseEntity.ok(ingredientService.get(householdId, ingredientId));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<IngredientResponse> create(
            @PathVariable UUID householdId,
            @Valid @ModelAttribute IngredientActionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ingredientService.create(householdId, request));
    }

    @PostMapping(value = "/batch", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<IngredientResponse>> createBatch(
            @PathVariable UUID householdId,
            @Valid @RequestBody IngredientBatchCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ingredientService.createBatch(householdId, request));
    }

    @PutMapping(value = "/{ingredientId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<IngredientResponse> update(
            @PathVariable UUID householdId,
            @PathVariable UUID ingredientId,
            @Valid @ModelAttribute IngredientActionRequest request) {
        return ResponseEntity.ok(ingredientService.update(householdId, ingredientId, request));
    }

    @DeleteMapping("/{ingredientId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID householdId,
            @PathVariable UUID ingredientId) {
        ingredientService.delete(householdId, ingredientId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/consume/{ingredientId}")
    public ResponseEntity<IngredientResponse> userConsumedIngredient(@RequestParam LocalDate consumeDate,
                                                                     @PathVariable UUID householdId,
                                                                     @PathVariable UUID ingredientId) {
        return ResponseEntity.ok(ingredientService.consumeIngredient(consumeDate, householdId, ingredientId));
    }

    @PatchMapping("/discard/{ingredientId}")
    public ResponseEntity<IngredientResponse> userDiscardIngredient(@RequestParam LocalDate discardDate,
                                                                     @PathVariable UUID householdId,
                                                                     @PathVariable UUID ingredientId) {
        return ResponseEntity.ok(ingredientService.discardIngredient(discardDate, householdId, ingredientId));
    }

    @GetMapping("/filtered")
    public ResponseEntity<Page<IngredientResponse>> getIngredientsFiltered(@PathVariable UUID householdId,
                                                                           @RequestParam IngredientStatus status,
                                                                           Pageable pageable) {
        return ResponseEntity.ok(ingredientService.getIngredientsFiltered(householdId, status, pageable));
    }
}
