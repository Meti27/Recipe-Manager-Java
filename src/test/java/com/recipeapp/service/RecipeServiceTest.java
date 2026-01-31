package com.recipeapp.service;

import com.recipeapp.model.Difficulty;
import com.recipeapp.model.Recipe;
import com.recipeapp.model.User;
import com.recipeapp.repository.RecipeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private RecipeService recipeService;

    @Test
    void getAllRecipesSorted_ShouldReturnSortedList() {
        // Given
        Recipe pasta = new Recipe();
        pasta.setName("Pasta");

        Recipe salad = new Recipe();
        salad.setName("Salad");

        Recipe burger = new Recipe();
        burger.setName("Burger");

        when(recipeRepository.findAll())
                .thenReturn(Arrays.asList(pasta, salad, burger));

        List<Recipe> result = recipeService.getAllRecipesSorted();


        assertEquals(3, result.size());
        assertEquals("Burger", result.get(0).getName());
        assertEquals("Pasta", result.get(1).getName());
        assertEquals("Salad", result.get(2).getName());
    }

    @Test
    void getRecipesByDifficulty_ShouldFilterByDifficulty() {
        Recipe easyRecipe = new Recipe();
        easyRecipe.setName("Easy Salad");
        easyRecipe.setDifficulty(Difficulty.EASY);

        when(recipeRepository.findByDifficulty(Difficulty.EASY))
                .thenReturn(Arrays.asList(easyRecipe));

        List<Recipe> result = recipeService.getRecipesByDifficulty(Difficulty.EASY);

        assertEquals(1, result.size());
        assertEquals("Easy Salad", result.get(0).getName());
        assertEquals(Difficulty.EASY, result.get(0).getDifficulty());
    }
}