package com.voteeasy.repository;

import com.voteeasy.model.Election;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Election Repository
 * 
 * Data access layer for Election entity
 * Provides CRUD operations and custom queries for election management
 */
@Repository
public interface ElectionRepository extends JpaRepository<Election, Long> {
    
    /**
     * Find all active elections
     * 
     * @return List of active elections
     */
    List<Election> findByIsActiveTrue();
    
    /**
     * Find all inactive elections
     * 
     * @return List of inactive elections
     */
    List<Election> findByIsActiveFalse();
    
    /**
     * Find elections created by a specific user
     * 
     * @param userId User ID
     * @return List of elections created by the user
     */
    @Query("SELECT e FROM Election e WHERE e.createdBy.id = :userId ORDER BY e.createdAt DESC")
    List<Election> findByCreatedById(Long userId);
    
    /**
     * Find currently running elections
     * (Active elections within their start and end dates)
     * 
     * @param now Current timestamp
     * @return List of currently running elections
     */
    @Query("SELECT e FROM Election e WHERE e.isActive = true AND e.startDate <= :now AND e.endDate >= :now")
    List<Election> findCurrentlyRunningElections(LocalDateTime now);
    
    /**
     * Find upcoming elections
     * 
     * @param now Current timestamp
     * @return List of upcoming elections
     */
    @Query("SELECT e FROM Election e WHERE e.startDate > :now ORDER BY e.startDate ASC")
    List<Election> findUpcomingElections(LocalDateTime now);
    
    /**
     * Find completed elections
     * 
     * @param now Current timestamp
     * @return List of completed elections
     */
    @Query("SELECT e FROM Election e WHERE e.endDate < :now ORDER BY e.endDate DESC")
    List<Election> findCompletedElections(LocalDateTime now);
    
    /**
     * Find all elections ordered by creation date
     * 
     * @return List of all elections ordered by creation date (newest first)
     */
    List<Election> findAllByOrderByCreatedAtDesc();
}
