package com.voteeasy.repository;

import com.voteeasy.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * User Repository
 * 
 * Data access layer for User entity
 * Provides CRUD operations and custom queries for user management
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find user by username
     * 
     * @param username Username
     * @return Optional containing the user if found
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Find user by email
     * 
     * @param email Email address
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Find user by username and password (for login)
     * Note: In production, passwords should be hashed
     * 
     * @param username Username
     * @param password Password
     * @return Optional containing the user if credentials match
     */
    Optional<User> findByUsernameAndPassword(String username, String password);
    
    /**
     * Find all users by role name
     * 
     * @param roleName Role name (e.g., "VOTER")
     * @return List of users with the specified role
     */
    @Query("SELECT u FROM User u WHERE u.role.name = :roleName")
    List<User> findByRoleName(String roleName);
    
    /**
     * Check if username exists
     * 
     * @param username Username
     * @return true if username exists, false otherwise
     */
    boolean existsByUsername(String username);
    
    /**
     * Check if email exists
     * 
     * @param email Email address
     * @return true if email exists, false otherwise
     */
    boolean existsByEmail(String email);
    
    /**
     * Find all active users
     * 
     * @return List of active users
     */
    List<User> findByIsActiveTrue();
}
