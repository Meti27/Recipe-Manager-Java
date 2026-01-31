package com.recipeapp.repository;

import com.recipeapp.model.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, Long> {

    // WHY: Get all ingredients for a specific recipe
    List<RecipeIngredient> findByRecipeId(Long recipeId);
    // Use case: Show ingredient list when viewing recipe details

    // WHY: Find all recipes that use a specific ingredient
    List<RecipeIngredient> findByIngredientId(Long ingredientId);
    // Use case: "What can I make with tomatoes?"

    // WHY: Check if recipe already has this ingredient (prevent duplicates)
    Optional<RecipeIngredient> findByRecipeIdAndIngredientId(Long recipeId, Long ingredientId);

    // WHY: Delete all ingredients for a recipe (when updating recipe)
    void deleteByRecipeId(Long recipeId);

    // COMPLEX QUERY: Find recipes that contain ALL specified ingredients
    // This is useful for "search by available ingredients" feature
    @Query("SELECT ri.recipe.id FROM RecipeIngredient ri " +
            "WHERE ri.ingredient.id IN :ingredientIds " +
            "GROUP BY ri.recipe.id " +
            "HAVING COUNT(DISTINCT ri.ingredient.id) = :count")
    List<Long> findRecipeIdsByAllIngredients(
            @Param("ingredientIds") List<Long> ingredientIds,
            @Param("count") Long count
    );
    // WHY: "I have pasta, tomato, garlic - what can I make?"

    // WHY: Count how many ingredients in a recipe
    Long countByRecipeId(Long recipeId);
}