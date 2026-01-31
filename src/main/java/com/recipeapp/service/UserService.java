package com.recipeapp.service;

import com.recipeapp.exception.DuplicateResourceException;
import com.recipeapp.exception.ResourceNotFoundException;
import com.recipeapp.model.User;
import com.recipeapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service  // WHY: Marks this as a Spring service component
@RequiredArgsConstructor  // WHY: Lombok generates constructor for final fields (dependency injection)
@Slf4j  // WHY: Lombok provides logger (log.info, log.error, etc.)
@Transactional  // WHY: All methods run in a database transaction
public class UserService {

    // WHY: Constructor injection (better than @Autowired)
    private final UserRepository userRepository;

    /**
     * Get all users
     * WHY: Simple read operation, no complex error handling needed
     */
    public List<User> getAllUsers() {
        log.info("Fetching all users");
        return userRepository.findAll();
    }

    /**
     * Get user by ID
     * WHY: TRY-CATCH BLOCK #1 - Handle database errors
     */
    public User getUserById(Long id) {
        log.info("Fetching user with id: {}", id);

        try {
            return userRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
            // WHY: Optional.orElseThrow() - throws exception if user not found

        } catch (ResourceNotFoundException e) {
            log.error("User not found with id: {}", id);
            throw e;  // Re-throw to controller

        } catch (Exception e) {
            // WHY: Catch any unexpected database errors
            log.error("Error fetching user with id: {}", id, e);
            throw new RuntimeException("Error fetching user", e);
        }
    }

    /**
     * Get user by username
     * WHY: TRY-CATCH BLOCK #2
     */
    public User getUserByUsername(String username) {
        log.info("Fetching user with username: {}", username);

        try {
            return userRepository.findByUsername(username)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        } catch (ResourceNotFoundException e) {
            log.error("User not found with username: {}", username);
            throw e;

        } catch (Exception e) {
            log.error("Error fetching user by username: {}", username, e);
            throw new RuntimeException("Error fetching user", e);
        }
    }

    /**
     * Create a new user
     * WHY: TRY-CATCH BLOCK #3 - Validation + duplicate checking
     */
    public User createUser(User user) {
        log.info("Creating new user: {}", user.getUsername());

        try {
            // WHY: Validation - check for duplicates
            if (userRepository.existsByUsername(user.getUsername())) {
                throw new DuplicateResourceException("User", "username", user.getUsername());
            }

            if (userRepository.existsByEmail(user.getEmail())) {
                throw new DuplicateResourceException("User", "email", user.getEmail());
            }

            // WHY: Business logic - normalize email to lowercase
            user.setEmail(user.getEmail().toLowerCase());

            User savedUser = userRepository.save(user);
            log.info("Successfully created user with id: {}", savedUser.getId());
            return savedUser;

        } catch (DuplicateResourceException e) {
            log.error("Duplicate user: {}", e.getMessage());
            throw e;

        } catch (Exception e) {
            // WHY: Catch database constraint violations, connection errors, etc.
            log.error("Error creating user: {}", user.getUsername(), e);
            throw new RuntimeException("Error creating user", e);
        }
    }

    /**
     * Update existing user
     * WHY: TRY-CATCH BLOCK #4 - Complex validation
     */
    public User updateUser(Long id, User userDetails) {
        log.info("Updating user with id: {}", id);

        try {
            // Step 1: Find existing user
            User existingUser = userRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

            // Step 2: Check if new username is taken (by someone else)
            if (!existingUser.getUsername().equals(userDetails.getUsername())) {
                if (userRepository.existsByUsername(userDetails.getUsername())) {
                    throw new DuplicateResourceException("User", "username", userDetails.getUsername());
                }
            }

            // Step 3: Check if new email is taken (by someone else)
            if (!existingUser.getEmail().equals(userDetails.getEmail())) {
                if (userRepository.existsByEmail(userDetails.getEmail())) {
                    throw new DuplicateResourceException("User", "email", userDetails.getEmail());
                }
            }

            // Step 4: Update fields
            existingUser.setUsername(userDetails.getUsername());
            existingUser.setEmail(userDetails.getEmail().toLowerCase());
            existingUser.setDietaryPreferences(userDetails.getDietaryPreferences());

            User updatedUser = userRepository.save(existingUser);
            log.info("Successfully updated user with id: {}", id);
            return updatedUser;

        } catch (ResourceNotFoundException | DuplicateResourceException e) {
            log.error("Error updating user: {}", e.getMessage());
            throw e;

        } catch (Exception e) {
            log.error("Unexpected error updating user with id: {}", id, e);
            throw new RuntimeException("Error updating user", e);
        }
    }

    /**
     * Delete user
     * WHY: TRY-CATCH BLOCK #5 - Handle foreign key constraints
     */
    public void deleteUser(Long id) {
        log.info("Deleting user with id: {}", id);

        try {
            // Check if user exists
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

            // WHY: Cascade delete will remove all user's recipes and meal plans
            userRepository.delete(user);
            log.info("Successfully deleted user with id: {}", id);

        } catch (ResourceNotFoundException e) {
            log.error("Cannot delete - user not found: {}", id);
            throw e;

        } catch (Exception e) {
            // WHY: Catches constraint violations if cascade fails
            log.error("Error deleting user with id: {}", id, e);
            throw new RuntimeException("Error deleting user - may have dependent data", e);
        }
    }

    /**
     * Check if user exists
     * WHY: Simple helper method
     */
    public boolean userExists(Long id) {
        return userRepository.existsById(id);
    }
}