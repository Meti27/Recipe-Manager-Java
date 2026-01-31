package com.recipeapp.repository;

import com.recipeapp.model.DayOfWeek;
import com.recipeapp.model.MealType;
import com.recipeapp.model.PlannedMeal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlannedMealRepository extends JpaRepository<PlannedMeal, Long> {

    List<PlannedMeal> findByMealPlanId(Long mealPlanId);

    List<PlannedMeal> findByMealPlanIdAndDayOfWeek(Long mealPlanId, DayOfWeek dayOfWeek);

    Optional<PlannedMeal> findByMealPlanIdAndDayOfWeekAndMealType(
            Long mealPlanId,
            DayOfWeek dayOfWeek,
            MealType mealType
    );


    List<PlannedMeal> findByRecipeId(Long recipeId);

    void deleteByMealPlanId(Long mealPlanId);

    boolean existsByMealPlanIdAndDayOfWeekAndMealType(
            Long mealPlanId,
            DayOfWeek dayOfWeek,
            MealType mealType
    );

    @Query("SELECT DISTINCT ri FROM RecipeIngredient ri " +
            "JOIN ri.recipe r " +
            "JOIN PlannedMeal pm ON pm.recipe.id = r.id " +
            "WHERE pm.mealPlan.id = :mealPlanId")
    List<Object> findAllIngredientsForMealPlan(@Param("mealPlanId") Long mealPlanId);
}