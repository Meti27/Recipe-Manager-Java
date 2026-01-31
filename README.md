Recipe Management System
Motivation

The motivation for developing this project was to apply the theoretical concepts learned in the Java course to a practical, real-world application. The project was designed to strengthen understanding of object-oriented programming, RESTful API development, database design, and full-stack application architecture using Spring Boot and MariaDB.
Another important motivation was to gain experience in structuring a larger project with multiple entities, relationships, and layers while following clean code and best practices.

Introduction

The Recipe Management System is a full-stack application designed to manage recipes, ingredients, and meal planning data in a structured and scalable way. The backend is implemented as a RESTful API using Spring Boot and Maven, while data persistence is handled through a relational MariaDB database.
The system is designed to be extendable, allowing additional features such as authentication, meal planning, and nutritional analysis to be added in the future.

The Problem Solved

Managing recipes using unstructured tools such as notes, documents, or spreadsheets often leads to poor organization, data duplication, and difficulty searching or updating information. Handling relationships between recipes and ingredients becomes increasingly complex without a proper data model.

This project addresses these problems by providing:

Centralized storage of recipes and ingredients

Structured relationships between entities

Efficient searching and filtering

Data validation and error handling through a backend API

The Solution

The solution is implemented as a layered Spring Boot application following REST architecture principles. The system separates responsibilities into controllers, services, repositories, and model entities.
A relational database schema is used to manage complex relationships, such as the many-to-many association between recipes and ingredients, ensuring data consistency and scalability.

Used Components
Backend

Java 17

Spring Boot

Spring Data JPA

Hibernate ORM

Maven

Lombok

Database

MariaDB

Testing and Utilities

JUnit 5

Mockito

SLF4J Logging

Frontend

React

JavaScript

HTML and CSS

Key Features Demonstrated
Database Design

The system uses six relational tables:

Users

Recipes

Ingredients

Recipe_Ingredients

Meal_Plans

Planned_Meals

This design supports normalized data storage and efficient querying.

Object-Oriented Programming

Use of Comparable for automatic alphabetical sorting

Enums for difficulty level, meal type, and days of the week

Encapsulation using private fields with getters and setters

Clear separation of responsibilities across classes

Error Handling

Try-catch blocks in service layer methods

Custom exceptions for invalid or duplicate data

Logging for debugging and monitoring

RESTful API Design

Standard HTTP methods (GET, POST, PUT, DELETE)

Proper HTTP status codes

Clean and predictable URL structure

JSON-based request and response handling

Important Code Components
Recipe Entity
@Entity
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int prepTime;
    private int cookTime;

    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;
}


Explanation:
This entity represents a recipe stored in the database. The @Entity annotation maps the class to a database table. The difficulty field uses an enum to ensure type safety and readable database values.

Recipe Controller
@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping
    public List<Recipe> getAllRecipes() {
        return recipeService.getAllRecipes();
    }
}


Explanation:
The controller exposes REST endpoints that allow clients to interact with the system. It delegates business logic to the service layer, keeping the controller clean and focused on request handling.

## User Interface Screenshots
### Dashboard ![Recipe List](screenshots/Dashboard.png)
### Recipe List Page ![Recipe List](screenshots/recipe-list.png)
### Add Recipe Page ![Add Recipe](screenshots/add-recipe.png)
### Recipe Details Page ![Recipe Details](screenshots/ingridient-list.png)
Setup Instructions
Prerequisites

Java 17 or higher

MariaDB

Maven

Database Configuration

Create a MariaDB database and configure the connection in application.properties:

spring.datasource.url=jdbc:mariadb://localhost:3306/recipe_db
spring.datasource.username=recipeapp
spring.datasource.password=passswordexample

Running the Application
./mvnw clean install
./mvnw spring-boot:run


The API will be available at http://localhost:8081.

Testing

The project includes unit tests for the service layer using JUnit and Mockito. These tests ensure that business logic works as expected and that error conditions are handled correctly.

./mvnw test

Learning Outcomes

Through this project, the following concepts were applied and reinforced:

Relational database modeling

Object-oriented programming principles

RESTful API design

Exception handling and validation

Unit testing and mocking

Layered application architecture

Conclusion

The Recipe Management System demonstrates how Java, Spring Boot, and MariaDB can be used together to build a structured and maintainable backend application. The project successfully solves the problem of organizing recipes and ingredients while applying core software engineering principles learned during the course.
This project provides a strong foundation for future enhancements and more complex enterprise-level applications.

Author

Muhamed Iseni
Java Course Project – Student ID: 131939

License

This project was created for educational purposes as part of a university Java course.