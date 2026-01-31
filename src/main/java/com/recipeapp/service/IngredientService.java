package com.recipeapp.service;

import com.recipeapp.exception.DuplicateResourceException;
import com.recipeapp.exception.ResourceNotFoundException;
import com.recipeapp.model.Ingredient;
import com.recipeapp.repository.IngredientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class IngredientService {

    private final IngredientRepository ingredientRepository;

    /**
     * Get all ingredients SORTED
     * WHY: Demonstrates Comparable interface usage (your requirement!)
     */
    public List<Ingredient> getAllIngredientsSorted() {
        log.info("Fetching all ingredients sorted alphabetically");

        try {
            List<Ingredient> ingredients = ingredientRepository.findAll();

            // WHY: Using Comparable interface we implemented in Ingredient.java
            Collections.sort(ingredients);  // Sorts using compareTo() method

            log.info("Retrieved and sorted {} ingredients", ingredients.size());
            return ingredients;

        } catch (Exception e) {
            log.error("Error fetching sorted ingredients", e);
            throw new RuntimeException("Error fetching ingredients", e);
        }
    }

    /**
     * Get ingredient by ID
     * WHY: TRY-CATCH BLOCK #6
     */
    public Ingredient getIngredientById(Long id) {
        log.info("Fetching ingredient with id: {}", id);

        try {
            return ingredientRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Ingredient", "id", id));

        } catch (ResourceNotFoundException e) {
            log.error("Ingredient not found: {}", id);
            throw e;

        } catch (Exception e) {
            log.error("Error fetching ingredient", e);
            throw new RuntimeException("Error fetching ingredient", e);
        }
    }

    /**
     * Search ingredients by keyword
     * WHY: TRY-CATCH BLOCK #7 - Autocomplete feature
     */
    public List<Ingredient> searchIngredients(String keyword) {
        log.info("Searching ingredients with keyword: {}", keyword);

        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return Collections.emptyList();
            }

            List<Ingredient> results = ingredientRepository
                    .findByNameContainingIgnoreCase(keyword.trim());

            // WHY: Sort results using Comparable
            Collections.sort(results);

            log.info("Found {} ingredients matching '{}'", results.size(), keyword);
            return results;

        } catch (Exception e) {
            log.error("Error searching ingredients with keyword: {}", keyword, e);
            throw new RuntimeException("Error searching ingredients", e);
        }
    }

    /**
     * Get ingredients by category SORTED
     * WHY: TRY-CATCH BLOCK #8 + Comparable sorting
     */
    public List<Ingredient> getIngredientsByCategory(String category) {
        log.info("Fetching ingredients in category: {}", category);

        try {
            List<Ingredient> ingredients = ingredientRepository.findByCategory(category);

            // WHY: Sort within category
            Collections.sort(ingredients);

            log.info("Found {} ingredients in category '{}'", ingredients.size(), category);
            return ingredients;

        } catch (Exception e) {
            log.error("Error fetching ingredients by category: {}", category, e);
            throw new RuntimeException("Error fetching ingredients", e);
        }
    }

    /**
     * Get all categories
     * WHY: For dropdown menus
     */
    public List<String> getAllCategories() {
        log.info("Fetching all ingredient categories");

        try {
            return ingredientRepository.findAllCategories();

        } catch (Exception e) {
            log.error("Error fetching categories", e);
            throw new RuntimeException("Error fetching categories", e);
        }
    }

    /**
     * Create ingredient
     * WHY: TRY-CATCH BLOCK #9 - Duplicate checking + normalization
     */
    public Ingredient createIngredient(Ingredient ingredient) {
        log.info("Creating new ingredient: {}", ingredient.getName());

        try {
            // WHY: Normalize name (capitalize first letter)
            String normalizedName = capitalizeFirstLetter(ingredient.getName().trim());

            // WHY: Check for duplicates (case-insensitive)
            if (ingredientRepository.existsByNameIgnoreCase(normalizedName)) {
                throw new DuplicateResourceException("Ingredient", "name", normalizedName);
            }

            ingredient.setName(normalizedName);

            // WHY: Normalize category
            if (ingredient.getCategory() != null) {
                ingredient.setCategory(capitalizeFirstLetter(ingredient.getCategory().trim()));
            }

            Ingredient saved = ingredientRepository.save(ingredient);
            log.info("Successfully created ingredient with id: {}", saved.getId());
            return saved;

        } catch (DuplicateResourceException e) {
            log.error("Duplicate ingredient: {}", e.getMessage());
            throw e;

        } catch (Exception e) {
            log.error("Error creating ingredient", e);
            throw new RuntimeException("Error creating ingredient", e);
        }
    }

    /**
     * Update ingredient
     * WHY: TRY-CATCH BLOCK #10
     */
    public Ingredient updateIngredient(Long id, Ingredient ingredientDetails) {
        log.info("Updating ingredient with id: {}", id);

        try {
            Ingredient existing = ingredientRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Ingredient", "id", id));

            String newName = capitalizeFirstLetter(ingredientDetails.getName().trim());

            // Check if new name is taken (by another ingredient)
            if (!existing.getName().equalsIgnoreCase(newName)) {
                if (ingredientRepository.existsByNameIgnoreCase(newName)) {
                    throw new DuplicateResourceException("Ingredient", "name", newName);
                }
            }

            existing.setName(newName);
            existing.setCategory(capitalizeFirstLetter(ingredientDetails.getCategory()));
            existing.setUnitOfMeasure(ingredientDetails.getUnitOfMeasure());

            Ingredient updated = ingredientRepository.save(existing);
            log.info("Successfully updated ingredient with id: {}", id);
            return updated;

        } catch (ResourceNotFoundException | DuplicateResourceException e) {
            log.error("Error updating ingredient: {}", e.getMessage());
            throw e;

        } catch (Exception e) {
            log.error("Unexpected error updating ingredient", e);
            throw new RuntimeException("Error updating ingredient", e);
        }
    }

    /**
     * Delete ingredient
     * WHY: TRY-CATCH BLOCK #11 - Handle foreign key constraint
     */
    public void deleteIngredient(Long id) {
        log.info("Deleting ingredient with id: {}", id);

        try {
            Ingredient ingredient = ingredientRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Ingredient", "id", id));

            // WHY: If ingredient is used in recipes, this will throw exception
            // because we set ON DELETE RESTRICT in database
            ingredientRepository.delete(ingredient);
            log.info("Successfully deleted ingredient with id: {}", id);

        } catch (ResourceNotFoundException e) {
            log.error("Cannot delete - ingredient not found: {}", id);
            throw e;

        } catch (Exception e) {
            log.error("Error deleting ingredient - may be used in recipes", e);
            throw new RuntimeException(
                    "Cannot delete ingredient - it is used in existing recipes", e);
        }
    }

    // WHY: Helper method for string formatting
    private String capitalizeFirstLetter(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }
}