package com.recipeapp.repository;

import com.recipeapp.model.MealPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MealPlanRepository extends JpaRepository<MealPlan, Long> {

    List<MealPlan> findByUserId(Long userId);

    Optional<MealPlan> findByUserIdAndWeekStartDate(Long userId, LocalDate weekStartDate);

    List<MealPlan> findByUserIdAndWeekStartDateBetween(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );

    List<MealPlan> findByUserIdOrderByWeekStartDateDesc(Long userId);


    boolean existsByUserIdAndWeekStartDate(Long userId, LocalDate weekStartDate);


    @Query("SELECT mp FROM MealPlan mp WHERE mp.user.id = :userId AND mp.weekStartDate >= :today ORDER BY mp.weekStartDate")
    List<MealPlan> findUpcomingMealPlans(
            @Param("userId") Long userId,
            @Param("today") LocalDate today
    );
}