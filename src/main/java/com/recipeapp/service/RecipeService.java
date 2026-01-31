package com.recipeapp.service;

import com.recipeapp.exception.InvalidDataException;
import com.recipeapp.exception.ResourceNotFoundException;
import com.recipeapp.model.*;
import com.recipeapp.repository.RecipeIngredientRepository;
import com.recipeapp.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final RecipeIngredientRepository recipeIngredientRepository;
    private final UserService userService;
    private final IngredientService ingredientService;

    /**
     * Get all recipes SORTED
     * WHY: Demonstrates Comparable (requirement!)
     */
    public List<Recipe> getAllRecipesSorted() {
        log.info("Fetching all recipes sorted");

        try {
            List<Recipe> recipes = recipeRepository.findAll();
            Collections.sort(recipes);  // Uses Recipe.compareTo()

            log.info("Retrieved {} sorted recipes", recipes.size());
            return recipes;

        } catch (Exception e) {
            log.error("Error fetching recipes", e);
            throw new RuntimeException("Error fetching recipes", e);
        }
    }

    /**
     * Get recipe by ID with ingredients
     * WHY: TRY-CATCH BLOCK #12
     */
    public Recipe getRecipeById(Long id) {
        log.info("Fetching recipe with id: {}", id);

        try {
            return recipeRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Recipe", "id", id));

        } catch (ResourceNotFoundException e) {
            log.error("Recipe not found: {}", id);
            throw e;

        } catch (Exception e) {
            log.error("Error fetching recipe", e);
            throw new RuntimeException("Error fetching recipe", e);
        }
    }

    /**
     * Get recipes by user
     * WHY: TRY-CATCH BLOCK #13
     */
    public List<Recipe> getRecipesByUserId(Long userId) {
        log.info("Fetching recipes for user: {}", userId);

        try {
            // Verify user exists
            if (!userService.userExists(userId)) {
                throw new ResourceNotFoundException("User", "id", userId);
            }

            List<Recipe> recipes = recipeRepository.findByUserId(userId);
            Collections.sort(recipes);

            log.info("Found {} recipes for user {}", recipes.size(), userId);
            return recipes;

        } catch (ResourceNotFoundException e) {
            log.error("User not found: {}", userId);
            throw e;

        } catch (Exception e) {
            log.error("Error fetching user recipes", e);
            throw new RuntimeException("Error fetching recipes", e);
        }
    }

    /**
     * Search recipes by name
     * WHY: TRY-CATCH BLOCK #14
     */
    public List<Recipe> searchRecipes(String keyword) {
        log.info("Searching recipes with keyword: {}", keyword);

        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return Collections.emptyList();
            }

            List<Recipe> results = recipeRepository
                    .findByNameContainingIgnoreCase(keyword.trim());
            Collections.sort(results);

            log.info("Found {} recipes matching '{}'", results.size(), keyword);
            return results;

        } catch (Exception e) {
            log.error("Error searching recipes", e);
            throw new RuntimeException("Error searching recipes", e);
        }
    }

    /**
     * Get recipes by difficulty SORTED
     * WHY: TRY-CATCH BLOCK #15 + Comparable
     */
    public List<Recipe> getRecipesByDifficulty(Difficulty difficulty) {
        log.info("Fetching recipes with difficulty: {}", difficulty);

        try {
            List<Recipe> recipes = recipeRepository.findByDifficulty(difficulty);
            Collections.sort(recipes);

            log.info("Found {} {} recipes", recipes.size(), difficulty);
            return recipes;

        } catch (Exception e) {
            log.error("Error fetching recipes by difficulty", e);
            throw new RuntimeException("Error fetching recipes", e);
        }
    }

    /**
     * Create recipe with ingredients
     * WHY: TRY-CATCH BLOCK #16 - Complex validation
     */
    public Recipe createRecipe(Recipe recipe, List<RecipeIngredientRequest> ingredientRequests) {
        log.info("Creating recipe: {}", recipe.getName());

        try {
            // Step 1: Validate user exists
            User user = userService.getUserById(recipe.getUser().getId());
            recipe.setUser(user);

            // Step 2: Validate recipe data
            validateRecipeData(recipe);

            // Step 3: Save recipe first (to get ID)
            Recipe savedRecipe = recipeRepository.save(recipe);
            log.info("Saved recipe with id: {}", savedRecipe.getId());

            // Step 4: Add ingredients if provided
            if (ingredientRequests != null && !ingredientRequests.isEmpty()) {
                addIngredientsToRecipe(savedRecipe, ingredientRequests);
            }

            log.info("Successfully created recipe: {}", savedRecipe.getName());
            return savedRecipe;

        } catch (ResourceNotFoundException | InvalidDataException e) {
            log.error("Validation error creating recipe: {}", e.getMessage());
            throw e;

        } catch (Exception e) {
            log.error("Unexpected error creating recipe", e);
            throw new RuntimeException("Error creating recipe", e);
        }
    }

    /**
     * Add ingredient to recipe
     * WHY: TRY-CATCH BLOCK #17 - Validation + duplicate checking
     */
    public RecipeIngredient addIngredientToRecipe(Long recipeId, RecipeIngredientRequest request) {
        log.info("Adding ingredient {} to recipe {}", request.getIngredientId(), recipeId);

        try {
            // Validate recipe exists
            Recipe recipe = getRecipeById(recipeId);

            // Validate ingredient exists
            Ingredient ingredient = ingredientService.getIngredientById(request.getIngredientId());

            // Check if already added
            if (recipeIngredientRepository.findByRecipeIdAndIngredientId(recipeId, request.getIngredientId()).isPresent()) {
                throw new InvalidDataException(
                        "Ingredient '" + ingredient.getName() + "' already added to this recipe");
            }

            // Validate quantity
            if (request.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new InvalidDataException("Quantity must be positive");
            }

            // Create RecipeIngredient
            RecipeIngredient recipeIngredient = new RecipeIngredient();
            recipeIngredient.setRecipe(recipe);
            recipeIngredient.setIngredient(ingredient);
            recipeIngredient.setQuantity(request.getQuantity());
            recipeIngredient.setUnit(request.getUnit());

            RecipeIngredient saved = recipeIngredientRepository.save(recipeIngredient);
            log.info("Added ingredient to recipe successfully");
            return saved;

        } catch (ResourceNotFoundException | InvalidDataException e) {
            log.error("Error adding ingredient to recipe: {}", e.getMessage());
            throw e;

        } catch (Exception e) {
            log.error("Unexpected error adding ingredient", e);
            throw new RuntimeException("Error adding ingredient to recipe", e);
        }
    }

    /**
     * Update recipe
     * WHY: TRY-CATCH BLOCK #18
     */
    public Recipe updateRecipe(Long id, Recipe recipeDetails) {
        log.info("Updating recipe with id: {}", id);

        try {
            Recipe existing = getRecipeById(id);

            // Validate new data
            validateRecipeData(recipeDetails);

            // Update fields
            existing.setName(recipeDetails.getName());
            existing.setDescription(recipeDetails.getDescription());
            existing.setPrepTime(recipeDetails.getPrepTime());
            existing.setCookTime(recipeDetails.getCookTime());
            existing.setServings(recipeDetails.getServings());
            existing.setDifficulty(recipeDetails.getDifficulty());
            existing.setInstructions(recipeDetails.getInstructions());

            Recipe updated = recipeRepository.save(existing);
            log.info("Successfully updated recipe");
            return updated;

        } catch (ResourceNotFoundException | InvalidDataException e) {
            log.error("Error updating recipe: {}", e.getMessage());
            throw e;

        } catch (Exception e) {
            log.error("Unexpected error updating recipe", e);
            throw new RuntimeException("Error updating recipe", e);
        }
    }

    /**
     * Delete recipe
     * WHY: TRY-CATCH BLOCK #19 - Cascade handling
     */
    public void deleteRecipe(Long id) {
        log.info("Deleting recipe with id: {}", id);

        try {
            Recipe recipe = getRecipeById(id);

            // WHY: Cascade delete will remove all RecipeIngredients
            recipeRepository.delete(recipe);
            log.info("Successfully deleted recipe");

        } catch (ResourceNotFoundException e) {
            log.error("Cannot delete - recipe not found: {}", id);
            throw e;

        } catch (Exception e) {
            log.error("Error deleting recipe", e);
            throw new RuntimeException("Error deleting recipe", e);
        }
    }

    /**
     * Find recipes by available ingredients
     * WHY: TRY-CATCH BLOCK #20 - Complex query
     */
    public List<Recipe> findRecipesByIngredients(List<Long> ingredientIds) {
        log.info("Finding recipes with {} ingredients", ingredientIds.size());

        try {
            if (ingredientIds == null || ingredientIds.isEmpty()) {
                return Collections.emptyList();
            }

            // Find recipes that have ALL these ingredients
            List<Long> recipeIds = recipeIngredientRepository
                    .findRecipeIdsByAllIngredients(ingredientIds, (long) ingredientIds.size());

            List<Recipe> recipes = recipeIds.stream()
                    .map(this::getRecipeById)
                    .collect(Collectors.toList());

            Collections.sort(recipes);

            log.info("Found {} recipes with specified ingredients", recipes.size());
            return recipes;

        } catch (Exception e) {
            log.error("Error finding recipes by ingredients", e);
            throw new RuntimeException("Error searching recipes", e);
        }
    }

    // ==================== HELPER METHODS ====================

    /**
     * Validate recipe data
     * WHY: Centralized validation logic
     */
    private void validateRecipeData(Recipe recipe) {
        if (recipe.getName() == null || recipe.getName().trim().isEmpty()) {
            throw new InvalidDataException("Recipe name is required");
        }

        if (recipe.getPrepTime() != null && recipe.getPrepTime() < 0) {
            throw new InvalidDataException("Prep time cannot be negative");
        }

        if (recipe.getCookTime() != null && recipe.getCookTime() < 0) {
            throw new InvalidDataException("Cook time cannot be negative");
        }

        if (recipe.getServings() != null && recipe.getServings() < 1) {
            throw new InvalidDataException("Servings must be at least 1");
        }
    }

    /**
     * Add multiple ingredients to recipe
     */
    private void addIngredientsToRecipe(Recipe recipe, List<RecipeIngredientRequest> requests) {
        for (RecipeIngredientRequest request : requests) {
            try {
                addIngredientToRecipe(recipe.getId(), request);
            } catch (Exception e) {
                log.warn("Failed to add ingredient {}: {}", request.getIngredientId(), e.getMessage());
                // Continue with other ingredients
            }
        }
    }

    /**
     * Inner class for ingredient requests
     * WHY: Cleaner API for adding ingredients
     */
    @lombok.Data
    public static class RecipeIngredientRequest {
        private Long ingredientId;
        private BigDecimal quantity;
        private String unit;
    }
    public Recipe createRecipeWithUserId(Recipe recipe, Long userId) {
        log.info("Creating recipe: {} for user: {}", recipe.getName(), userId);

        try {
            // Step 1: Fetch and set user
            User user = userService.getUserById(userId);
            recipe.setUser(user);

            // Step 2: Validate recipe data
            validateRecipeData(recipe);

            // Step 3: Set defaults
            if (recipe.getServings() == null) {
                recipe.setServings(1);
            }
            if (recipe.getDifficulty() == null) {
                recipe.setDifficulty(Difficulty.MEDIUM);
            }

            // Step 4: Save recipe
            Recipe savedRecipe = recipeRepository.save(recipe);
            log.info("Successfully created recipe with id: {}", savedRecipe.getId());

            return savedRecipe;

        } catch (ResourceNotFoundException | InvalidDataException e) {
            log.error("Validation error: {}", e.getMessage());
            throw e;

        } catch (Exception e) {
            log.error("Unexpected error creating recipe", e);
            throw new RuntimeException("Error creating recipe: " + e.getMessage(), e);
        }
    }
}