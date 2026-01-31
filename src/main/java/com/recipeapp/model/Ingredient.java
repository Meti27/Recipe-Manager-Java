package com.recipeapp.model;

import com.fasterxml.jackson.annotation.JsonIgnore;  // ADD THIS
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ingredients")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ingredient implements Comparable<Ingredient> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Ingredient name is required")
    @Column(unique = true, nullable = false, length = 100)
    private String name;

    @Column(length = 50)
    private String category;

    @Column(name = "unit_of_measure", length = 20)
    private String unitOfMeasure;

    @OneToMany(mappedBy = "ingredient", cascade = CascadeType.ALL)
    @ToString.Exclude
    @JsonIgnore  // ADD THIS
    private List<RecipeIngredient> recipeIngredients = new ArrayList<>();

    @Override
    public int compareTo(Ingredient other) {
        return this.name.compareToIgnoreCase(other.name);
    }
}