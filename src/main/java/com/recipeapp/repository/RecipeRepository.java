package com.recipeapp.repository;

import com.recipeapp.model.Difficulty;
import com.recipeapp.model.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    // WHY: Find all recipes by a specific user
    List<Recipe> findByUserId(Long userId);
    // Generated SQL: SELECT * FROM recipes WHERE user_id = ?

    // WHY: Find recipes by difficulty level
    List<Recipe> findByDifficulty(Difficulty difficulty);
    // Generated SQL: SELECT * FROM recipes WHERE difficulty = ?

    // WHY: Search recipes by name (case-insensitive partial match)
    List<Recipe> findByNameContainingIgnoreCase(String keyword);
    // Generated SQL: SELECT * FROM recipes WHERE LOWER(name) LIKE LOWER(?%)
    // Example: findByNameContaining("pasta") finds "Pasta Carbonara", "Tomato Pasta"

    // WHY: Find easy/quick recipes (custom logic)
    List<Recipe> findByDifficultyAndPrepTimeLessThan(Difficulty difficulty, Integer maxPrepTime);
    // Generated SQL: SELECT * FROM recipes WHERE difficulty = ? AND prep_time < ?

    // WHY: Find recipes with at least X servings
    List<Recipe> findByServingsGreaterThanEqual(Integer minServings);

    // CUSTOM QUERY using @Query annotation
    // WHY: Sometimes method names get too long, or you need complex logic
    @Query("SELECT r FROM Recipe r WHERE r.user.id = :userId AND r.difficulty = :difficulty")
    List<Recipe> findUserRecipesByDifficulty(
            @Param("userId") Long userId,
            @Param("difficulty") Difficulty difficulty
    );
    // WHY: JPQL (Java Persistence Query Language) - uses entity names, not table names

    // WHY: Count recipes by user
    Long countByUserId(Long userId);

    // WHY: Native SQL query (when you need database-specific features)
    @Query(value = "SELECT * FROM recipes WHERE prep_time + cook_time <= :maxTime",
            nativeQuery = true)
    List<Recipe> findQuickRecipes(@Param("maxTime") Integer maxTime);
    // WHY: nativeQuery = true means this is actual SQL, not JPQL
}