package com.recipeapp.repository;

import com.recipeapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository  // WHY: Marks this as a Spring Data repository
public interface UserRepository extends JpaRepository<User, Long> {
    // WHY: JpaRepository<User, Long> means:
    //      - User = Entity type
    //      - Long = Primary key type

    // FREE METHODS from JpaRepository:
    // - save(User user)              → INSERT or UPDATE
    // - findById(Long id)            → SELECT by ID
    // - findAll()                    → SELECT all users
    // - deleteById(Long id)          → DELETE by ID
    // - count()                      → COUNT rows

    // CUSTOM QUERY METHODS:
    // WHY: Spring generates SQL from method names!
    // Method name pattern: findBy + FieldName + Condition

    Optional<User> findByUsername(String username);
    // Generated SQL: SELECT * FROM users WHERE username = ?

    Optional<User> findByEmail(String email);
    // Generated SQL: SELECT * FROM users WHERE email = ?

    boolean existsByUsername(String username);
    // Generated SQL: SELECT COUNT(*) > 0 FROM users WHERE username = ?
    // WHY: Useful for validation (checking if username taken)

    boolean existsByEmail(String email);
    // Generated SQL: SELECT COUNT(*) > 0 FROM users WHERE email = ?
}