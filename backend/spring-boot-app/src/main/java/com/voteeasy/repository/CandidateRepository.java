package com.voteeasy.repository;

import com.voteeasy.model.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Candidate Repository
 * 
 * Data access layer for Candidate entity
 * Provides CRUD operations and custom queries for candidate management
 */
@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {
    
    /**
     * Find all candidates for a specific election
     * 
     * @param electionId Election ID
     * @return List of candidates in the election
     */
    @Query("SELECT c FROM Candidate c WHERE c.election.id = :electionId ORDER BY c.name ASC")
    List<Candidate> findByElectionId(Long electionId);
    
    /**
     * Count candidates in an election
     * 
     * @param electionId Election ID
     * @return Number of candidates in the election
     */
    @Query("SELECT COUNT(c) FROM Candidate c WHERE c.election.id = :electionId")
    Long countByElectionId(Long electionId);
    
    /**
     * Find candidates by party
     * 
     * @param party Party name
     * @return List of candidates from the specified party
     */
    List<Candidate> findByParty(String party);
    
    /**
     * Find candidate by name and election
     * 
     * @param name Candidate name
     * @param electionId Election ID
     * @return List of candidates with the specified name in the election
     */
    @Query("SELECT c FROM Candidate c WHERE c.name = :name AND c.election.id = :electionId")
    List<Candidate> findByNameAndElectionId(String name, Long electionId);
}
