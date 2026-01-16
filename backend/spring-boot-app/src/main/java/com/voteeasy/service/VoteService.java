package com.voteeasy.service;

import com.voteeasy.dto.VoteDTO;
import com.voteeasy.model.Candidate;
import com.voteeasy.model.Election;
import com.voteeasy.model.User;
import com.voteeasy.model.Vote;
import com.voteeasy.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Vote Service
 * 
 * Business logic layer for voting operations
 * Handles vote casting, validation, and result counting
 */
@Service
@Transactional
public class VoteService {

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ElectionService electionService;

    @Autowired
    private CandidateService candidateService;

    /**
     * Cast a vote
     * 
     * @param voteDTO Vote data
     * @return Cast vote
     * @throws RuntimeException if validation fails
     */
    public Vote castVote(VoteDTO voteDTO) {
        // Validate user
        User user = userService.getUserById(voteDTO.getUserId());
        if (!userService.isVoter(voteDTO.getUserId())) {
            throw new RuntimeException("Only voters can cast votes");
        }

        // Validate election
        Election election = electionService.getElectionById(voteDTO.getElectionId());
        if (!electionService.isElectionAcceptingVotes(voteDTO.getElectionId())) {
            throw new RuntimeException("Election is not currently accepting votes");
        }

        // Check if user has already voted
        if (hasUserVoted(voteDTO.getUserId(), voteDTO.getElectionId())) {
            throw new RuntimeException("User has already voted in this election");
        }

        // Validate candidate
        Candidate candidate = candidateService.getCandidateById(voteDTO.getCandidateId());
        if (!candidate.getElection().getId().equals(voteDTO.getElectionId())) {
            throw new RuntimeException("Candidate does not belong to this election");
        }

        // Create and save vote
        Vote vote = new Vote(user, election, candidate);
        return voteRepository.save(vote);
    }

    /**
     * Check if user has already voted in an election
     * 
     * @param userId User ID
     * @param electionId Election ID
     * @return true if user has voted, false otherwise
     */
    public boolean hasUserVoted(Long userId, Long electionId) {
        return voteRepository.existsByUserIdAndElectionId(userId, electionId);
    }

    /**
     * Get all votes for an election
     * 
     * @param electionId Election ID
     * @return List of votes
     */
    public List<Vote> getVotesByElectionId(Long electionId) {
        return voteRepository.findByElectionId(electionId);
    }

    /**
     * Get votes cast by a user
     * 
     * @param userId User ID
     * @return List of votes cast by the user
     */
    public List<Vote> getVotesByUserId(Long userId) {
        return voteRepository.findByUserId(userId);
    }

    /**
     * Get total votes for a candidate
     * 
     * @param candidateId Candidate ID
     * @return Number of votes
     */
    public Long getVoteCountForCandidate(Long candidateId) {
        return voteRepository.countByCandidateId(candidateId);
    }

    /**
     * Get total votes in an election
     * 
     * @param electionId Election ID
     * @return Total number of votes
     */
    public Long getTotalVotesInElection(Long electionId) {
        return voteRepository.countByElectionId(electionId);
    }

    /**
     * Get election results
     * Returns vote count for each candidate
     * 
     * @param electionId Election ID
     * @return Map of candidate ID to vote count
     */
    public Map<Long, Long> getElectionResults(Long electionId) {
        // Verify election exists
        electionService.getElectionById(electionId);

        List<Object[]> results = voteRepository.getVoteCountByCandidateForElection(electionId);
        Map<Long, Long> resultMap = new HashMap<>();

        for (Object[] result : results) {
            Long candidateId = (Long) result[0];
            Long voteCount = (Long) result[1];
            resultMap.put(candidateId, voteCount);
        }

        // Add candidates with zero votes
        List<Candidate> candidates = candidateService.getCandidatesByElectionId(electionId);
        for (Candidate candidate : candidates) {
            resultMap.putIfAbsent(candidate.getId(), 0L);
        }

        return resultMap;
    }

    /**
     * Get detailed election results with candidate information
     * 
     * @param electionId Election ID
     * @return Map of candidate name to vote count
     */
    public Map<String, Long> getDetailedElectionResults(Long electionId) {
        Map<Long, Long> results = getElectionResults(electionId);
        Map<String, Long> detailedResults = new HashMap<>();

        for (Map.Entry<Long, Long> entry : results.entrySet()) {
            Candidate candidate = candidateService.getCandidateById(entry.getKey());
            detailedResults.put(candidate.getName(), entry.getValue());
        }

        return detailedResults;
    }

    /**
     * Get voter turnout percentage for an election
     * 
     * @param electionId Election ID
     * @return Turnout percentage
     */
    public double getVoterTurnout(Long electionId) {
        Long totalVotes = getTotalVotesInElection(electionId);
        Long totalVoters = (long) userService.getAllVoters().size();

        if (totalVoters == 0) {
            return 0.0;
        }

        return (totalVotes * 100.0) / totalVoters;
    }
}
