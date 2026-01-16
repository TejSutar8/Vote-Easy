package com.voteeasy.repository;

import com.voteeasy.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Vote Repository
 * 
 * Data access layer for Vote entity
 * Provides CRUD operations and custom queries for voting operations
 */
@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {
    
    /**
     * Find all votes for a specific election
     * 
     * @param electionId Election ID
     * @return List of votes in the election
     */
    @Query("SELECT v FROM Vote v WHERE v.election.id = :electionId")
    List<Vote> findByElectionId(Long electionId);
    
    /**
     * Find all votes cast by a specific user
     * 
     * @param userId User ID
     * @return List of votes cast by the user
     */
    @Query("SELECT v FROM Vote v WHERE v.user.id = :userId")
    List<Vote> findByUserId(Long userId);
    
    /**
     * Find vote by user and election
     * Used to check if user has already voted in an election
     * 
     * @param userId User ID
     * @param electionId Election ID
     * @return Optional containing the vote if found
     */
    @Query("SELECT v FROM Vote v WHERE v.user.id = :userId AND v.election.id = :electionId")
    Optional<Vote> findByUserIdAndElectionId(Long userId, Long electionId);
    
    /**
     * Check if user has already voted in an election
     * 
     * @param userId User ID
     * @param electionId Election ID
     * @return true if user has voted, false otherwise
     */
    @Query("SELECT COUNT(v) > 0 FROM Vote v WHERE v.user.id = :userId AND v.election.id = :electionId")
    boolean existsByUserIdAndElectionId(Long userId, Long electionId);
    
    /**
     * Count total votes for a specific candidate
     * 
     * @param candidateId Candidate ID
     * @return Number of votes for the candidate
     */
    @Query("SELECT COUNT(v) FROM Vote v WHERE v.candidate.id = :candidateId")
    Long countByCandidateId(Long candidateId);
    
    /**
     * Count total votes in an election
     * 
     * @param electionId Election ID
     * @return Total number of votes cast in the election
     */
    @Query("SELECT COUNT(v) FROM Vote v WHERE v.election.id = :electionId")
    Long countByElectionId(Long electionId);
    
    /**
     * Get vote count for each candidate in an election
     * Returns result as [candidateId, voteCount]
     * 
     * @param electionId Election ID
     * @return List of Object arrays containing candidate ID and vote count
     */
    @Query("SELECT v.candidate.id, COUNT(v) FROM Vote v WHERE v.election.id = :electionId GROUP BY v.candidate.id ORDER BY COUNT(v) DESC")
    List<Object[]> getVoteCountByCandidateForElection(Long electionId);
}
