package com.thesis.fridge.recepies;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/household/{householdId}")
public class RecipeController {

    private final RecipeService recipeService;

    @GetMapping("/generate-recipes")
    ResponseEntity<List<RecipeService.AiRecipeResponse>> generateRecipes(@PathVariable UUID householdId) throws JsonProcessingException {
        return ResponseEntity.ok(recipeService.generateRecipe(householdId));
    }

    @PostMapping("/recipe")
    ResponseEntity<Void> saveRecipes(@PathVariable UUID householdId, @RequestBody List<RecipeService.AiRecipeResponse>  aiRecipeResponses) {
        recipeService.saveRecipes(aiRecipeResponses, householdId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/recipes")
    ResponseEntity<Page<RecipeDocument>> getRecipes(@PathVariable UUID householdId, Pageable pageable) {
        return ResponseEntity.ok(recipeService.getByHousehold(householdId, pageable));
    }

    @GetMapping("/all-recipes")
    ResponseEntity<Page<RecipeDocument>> getAllUserRecipes(Pageable pageable) {
        return ResponseEntity.ok(recipeService.getAllUserRecipes(pageable));
    }

    @GetMapping("/recipe/{recipeId}")
    ResponseEntity<RecipeDocument> getRecipe(@PathVariable String recipeId) {
        return ResponseEntity.ok(recipeService.getByID(recipeId));
    }
}
