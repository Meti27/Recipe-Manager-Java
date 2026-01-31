package com.recipeapp.repository;

import com.recipeapp.model.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    Optional<Ingredient> findByName(String name);

    Optional<Ingredient> findByNameIgnoreCase(String name);

    List<Ingredient> findByCategory(String category);

    List<Ingredient> findByNameContainingIgnoreCase(String keyword);

    @Query("SELECT DISTINCT i.category FROM Ingredient i WHERE i.category IS NOT NULL ORDER BY i.category")
    List<String> findAllCategories();

    boolean existsByNameIgnoreCase(String name);

    List<Ingredient> findAllByOrderByNameAsc();
}