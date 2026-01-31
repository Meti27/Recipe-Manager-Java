package com.recipeapp.service;

import com.recipeapp.model.Ingredient;
import com.recipeapp.repository.IngredientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IngredientServiceTest {

    @Mock
    private IngredientRepository ingredientRepository;

    @InjectMocks
    private IngredientService ingredientService;

    @Test
    void getAllIngredientsSorted_ShouldReturnSortedList() {

        Ingredient tomato = new Ingredient();
        tomato.setName("Tomato");

        Ingredient garlic = new Ingredient();
        garlic.setName("Garlic");

        Ingredient basil = new Ingredient();
        basil.setName("Basil");

        when(ingredientRepository.findAll())
                .thenReturn(Arrays.asList(tomato, garlic, basil));


        List<Ingredient> result = ingredientService.getAllIngredientsSorted();


        assertEquals(3, result.size());
        assertEquals("Basil", result.get(0).getName());
        assertEquals("Garlic", result.get(1).getName());
        assertEquals("Tomato", result.get(2).getName());

        verify(ingredientRepository, times(1)).findAll();
    }
}