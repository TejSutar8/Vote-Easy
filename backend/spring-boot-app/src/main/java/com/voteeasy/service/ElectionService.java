package com.voteeasy.service;

import com.voteeasy.model.Candidate;
import com.voteeasy.model.Election;
import com.voteeasy.model.User;
import com.voteeasy.repository.ElectionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Election Service
 * 
 * Business logic layer for election management operations
 * Handles CRUD operations and election status management
 */
@Service
@Transactional
public class ElectionService {

    @Autowired
    private ElectionRepository electionRepository;

    @Autowired
    private UserService userService;

    /**
     * Create a new election
     * 
     * @param election Election data
     * @param adminId Admin user ID creating the election
     * @return Created election
     * @throws RuntimeException if user is not admin or dates are invalid
     */
    public Election createElection(Election election, Long adminId) {
        // Verify user is admin
        User admin = userService.getUserById(adminId);
        if (!userService.isAdmin(adminId)) {
            throw new RuntimeException("Only admins can create elections");
        }

        // Validate dates
        if (election.getEndDate().isBefore(election.getStartDate())) {
            throw new RuntimeException("End date must be after start date");
        }

        election.setCreatedBy(admin);
        election.setIsActive(false); // Elections start as inactive
        return electionRepository.save(election);
    }

    /**
     * Get election by ID
     * 
     * @param id Election ID
     * @return Election
     * @throws RuntimeException if election not found
     */
    public Election getElectionById(Long id) {
        return electionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Election not found with id: " + id));
    }

    /**
     * Get all elections
     * 
     * @return List of all elections
     */
    public List<Election> getAllElections() {
        return electionRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * Get all active elections
     * 
     * @return List of active elections
     */
    public List<Election> getActiveElections() {
        return electionRepository.findByIsActiveTrue();
    }

    /**
     * Get currently running elections
     * (Active elections within their time window)
     * 
     * @return List of currently running elections
     */
    public List<Election> getCurrentlyRunningElections() {
        return electionRepository.findCurrentlyRunningElections(LocalDateTime.now());
    }

    /**
     * Get upcoming elections
     * 
     * @return List of upcoming elections
     */
    public List<Election> getUpcomingElections() {
        return electionRepository.findUpcomingElections(LocalDateTime.now());
    }

    /**
     * Get completed elections
     * 
     * @return List of completed elections
     */
    public List<Election> getCompletedElections() {
        return electionRepository.findCompletedElections(LocalDateTime.now());
    }

    /**
     * Get elections created by a specific admin
     * 
     * @param adminId Admin user ID
     * @return List of elections created by the admin
     */
    public List<Election> getElectionsByAdmin(Long adminId) {
        return electionRepository.findByCreatedById(adminId);
    }

    /**
     * Update election
     * 
     * @param id Election ID
     * @param election Updated election data
     * @return Updated election
     * @throws RuntimeException if election not found or has already started
     */
    public Election updateElection(Long id, Election election) {
        Election existingElection = getElectionById(id);

        // Prevent updates to elections that have started
        if (LocalDateTime.now().isAfter(existingElection.getStartDate())) {
            throw new RuntimeException("Cannot update election that has already started");
        }

        existingElection.setTitle(election.getTitle());
        existingElection.setDescription(election.getDescription());
        existingElection.setStartDate(election.getStartDate());
        existingElection.setEndDate(election.getEndDate());

        return electionRepository.save(existingElection);
    }

    /**
     * Activate an election
     * 
     * @param id Election ID
     * @return Updated election
     * @throws RuntimeException if election not found
     */
    public Election activateElection(Long id) {
        Election election = getElectionById(id);
        election.setIsActive(true);
        return electionRepository.save(election);
    }

    /**
     * Deactivate an election
     * 
     * @param id Election ID
     * @return Updated election
     * @throws RuntimeException if election not found
     */
    public Election deactivateElection(Long id) {
        Election election = getElectionById(id);
        election.setIsActive(false);
        return electionRepository.save(election);
    }

    /**
     * Delete election
     * 
     * @param id Election ID
     * @throws RuntimeException if election not found or has votes
     */
    public void deleteElection(Long id) {
        Election election = getElectionById(id);

        // Prevent deletion of elections that have started
        if (LocalDateTime.now().isAfter(election.getStartDate())) {
            throw new RuntimeException("Cannot delete election that has already started");
        }

        electionRepository.deleteById(id);
    }

    /**
     * Check if election is currently accepting votes
     * 
     * @param electionId Election ID
     * @return true if election is accepting votes, false otherwise
     */
    public boolean isElectionAcceptingVotes(Long electionId) {
        Election election = getElectionById(electionId);
        LocalDateTime now = LocalDateTime.now();
        
        return election.getIsActive() &&
               !now.isBefore(election.getStartDate()) &&
               !now.isAfter(election.getEndDate());
    }

    /**
     * Get candidates for an election
     * 
     * @param electionId Election ID
     * @return List of candidates
     */
    public List<Candidate> getElectionCandidates(Long electionId) {
        Election election = getElectionById(electionId);
        return election.getCandidates();
    }
}
