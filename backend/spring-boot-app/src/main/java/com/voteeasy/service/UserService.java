package com.voteeasy.service;

import com.voteeasy.dto.LoginDTO;
import com.voteeasy.dto.UserRegistrationDTO;
import com.voteeasy.model.Role;
import com.voteeasy.model.User;
import com.voteeasy.repository.RoleRepository;
import com.voteeasy.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

/**
 * User Service
 * 
 * Business logic layer for user management operations
 * Handles registration, authentication, and user queries
 */
@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    /**
     * Register a new voter
     * 
     * @param registrationDTO User registration data
     * @return Registered user
     * @throws RuntimeException if username or email already exists
     */
    public User registerVoter(UserRegistrationDTO registrationDTO) {
        // Check if username already exists
        if (userRepository.existsByUsername(registrationDTO.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(registrationDTO.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Get VOTER role
        Role voterRole = roleRepository.findByName("VOTER")
                .orElseThrow(() -> new RuntimeException("VOTER role not found"));

        // Create new user
        User user = new User();
        user.setUsername(registrationDTO.getUsername());
        user.setEmail(registrationDTO.getEmail());
        user.setPassword(registrationDTO.getPassword()); // Note: Should hash password in production
        user.setFullName(registrationDTO.getFullName());
        user.setRole(voterRole);
        user.setIsActive(true);

        return userRepository.save(user);
    }

    /**
     * Authenticate user login
     * 
     * @param loginDTO Login credentials
     * @return User if credentials are valid
     * @throws RuntimeException if credentials are invalid
     */
    public User login(LoginDTO loginDTO) {
        return userRepository.findByUsernameAndPassword(
                loginDTO.getUsername(), 
                loginDTO.getPassword()
        ).orElseThrow(() -> new RuntimeException("Invalid username or password"));
    }

    /**
     * Get user by ID
     * 
     * @param id User ID
     * @return User
     * @throws RuntimeException if user not found
     */
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    /**
     * Get user by username
     * 
     * @param username Username
     * @return Optional containing user if found
     */
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Get all users
     * 
     * @return List of all users
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Get all voters
     * 
     * @return List of all voters
     */
    public List<User> getAllVoters() {
        return userRepository.findByRoleName("VOTER");
    }

    /**
     * Get all admins
     * 
     * @return List of all admins
     */
    public List<User> getAllAdmins() {
        return userRepository.findByRoleName("ADMIN");
    }

    /**
     * Update user
     * 
     * @param id User ID
     * @param user Updated user data
     * @return Updated user
     * @throws RuntimeException if user not found
     */
    public User updateUser(Long id, User user) {
        User existingUser = getUserById(id);
        
        existingUser.setFullName(user.getFullName());
        existingUser.setEmail(user.getEmail());
        existingUser.setIsActive(user.getIsActive());
        
        return userRepository.save(existingUser);
    }

    /**
     * Delete user
     * 
     * @param id User ID
     * @throws RuntimeException if user not found
     */
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    /**
     * Check if user is admin
     * 
     * @param userId User ID
     * @return true if user is admin, false otherwise
     */
    public boolean isAdmin(Long userId) {
        User user = getUserById(userId);
        return "ADMIN".equals(user.getRole().getName());
    }

    /**
     * Check if user is voter
     * 
     * @param userId User ID
     * @return true if user is voter, false otherwise
     */
    public boolean isVoter(Long userId) {
        User user = getUserById(userId);
        return "VOTER".equals(user.getRole().getName());
    }
}
