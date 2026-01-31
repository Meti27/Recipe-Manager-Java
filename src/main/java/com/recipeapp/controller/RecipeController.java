package com.recipeapp.controller;

import com.recipeapp.model.Difficulty;
import com.recipeapp.model.Recipe;
import com.recipeapp.model.RecipeIngredient;
import com.recipeapp.service.RecipeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class RecipeController {

    private final RecipeService recipeService;

    @GetMapping
    public ResponseEntity<List<Recipe>> getAllRecipes() {
        return ResponseEntity.ok(recipeService.getAllRecipesSorted());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Recipe> getRecipeById(@PathVariable Long id) {
        return ResponseEntity.ok(recipeService.getRecipeById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Recipe>> getRecipesByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(recipeService.getRecipesByUserId(userId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Recipe>> searchRecipes(@RequestParam String keyword) {
        return ResponseEntity.ok(recipeService.searchRecipes(keyword));
    }

    @GetMapping("/difficulty/{difficulty}")
    public ResponseEntity<List<Recipe>> getRecipesByDifficulty(@PathVariable Difficulty difficulty) {
        return ResponseEntity.ok(recipeService.getRecipesByDifficulty(difficulty));
    }

    @PostMapping
    public ResponseEntity<?> createRecipe(@RequestBody Map<String, Object> recipeData) {
        log.info("Received recipe creation request: {}", recipeData);

        try {
            Long userId = null;
            if (recipeData.containsKey("user")) {
                Map<String, Object> userMap = (Map<String, Object>) recipeData.get("user");
                userId = ((Number) userMap.get("id")).longValue();
            }

            if (userId == null) {
                return ResponseEntity.badRequest().body("User ID is required");
            }

            Recipe recipe = new Recipe();
            recipe.setName((String) recipeData.get("name"));
            recipe.setDescription((String) recipeData.get("description"));
            recipe.setPrepTime(recipeData.get("prepTime") != null ?
                    ((Number) recipeData.get("prepTime")).intValue() : null);
            recipe.setCookTime(recipeData.get("cookTime") != null ?
                    ((Number) recipeData.get("cookTime")).intValue() : null);
            recipe.setServings(recipeData.get("servings") != null ?
                    ((Number) recipeData.get("servings")).intValue() : 1);
            recipe.setDifficulty(Difficulty.valueOf((String) recipeData.get("difficulty")));
            recipe.setInstructions((String) recipeData.get("instructions"));

            Recipe created = recipeService.createRecipeWithUserId(recipe, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);

        } catch (Exception e) {
            log.error("Error creating recipe", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/{recipeId}/ingredients")
    public ResponseEntity<RecipeIngredient> addIngredient(
            @PathVariable Long recipeId,
            @Valid @RequestBody RecipeService.RecipeIngredientRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recipeService.addIngredientToRecipe(recipeId, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Recipe> updateRecipe(
            @PathVariable Long id,
            @Valid @RequestBody Recipe recipe) {
        return ResponseEntity.ok(recipeService.updateRecipe(id, recipe));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable Long id) {
        recipeService.deleteRecipe(id);
        return ResponseEntity.noContent().build();
    }
}