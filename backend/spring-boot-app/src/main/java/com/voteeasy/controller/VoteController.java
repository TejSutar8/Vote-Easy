package com.voteeasy.controller;

import com.voteeasy.dto.VoteDTO;
import com.voteeasy.model.Vote;
import com.voteeasy.service.VoteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Vote Controller
 * 
 * REST API endpoints for voting operations and results
 * Base URL: /api/votes
 */
@RestController
@RequestMapping("/votes")
@CrossOrigin(origins = "*")
public class VoteController {

    @Autowired
    private VoteService voteService;

    /**
     * Cast a vote
     * POST /api/votes
     * 
     * @param voteDTO Vote data
     * @return Cast vote confirmation
     */
    @PostMapping
    public ResponseEntity<?> castVote(@Valid @RequestBody VoteDTO voteDTO) {
        try {
            Vote vote = voteService.castVote(voteDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Vote cast successfully");
            response.put("voteId", vote.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Check if user has voted in an election
     * GET /api/votes/check?userId={userId}&electionId={electionId}
     * 
     * @param userId User ID
     * @param electionId Election ID
     * @return Whether user has voted
     */
    @GetMapping("/check")
    public ResponseEntity<?> checkIfVoted(@RequestParam Long userId, @RequestParam Long electionId) {
        boolean hasVoted = voteService.hasUserVoted(userId, electionId);
        Map<String, Object> response = new HashMap<>();
        response.put("hasVoted", hasVoted);
        return ResponseEntity.ok(response);
    }

    /**
     * Get votes for an election
     * GET /api/votes/election/{electionId}
     * 
     * @param electionId Election ID
     * @return List of votes (admin only in production)
     */
    @GetMapping("/election/{electionId}")
    public ResponseEntity<List<Vote>> getVotesByElection(@PathVariable Long electionId) {
        List<Vote> votes = voteService.getVotesByElectionId(electionId);
        return ResponseEntity.ok(votes);
    }

    /**
     * Get votes cast by a user
     * GET /api/votes/user/{userId}
     * 
     * @param userId User ID
     * @return List of votes cast by the user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Vote>> getVotesByUser(@PathVariable Long userId) {
        List<Vote> votes = voteService.getVotesByUserId(userId);
        return ResponseEntity.ok(votes);
    }

    /**
     * Get total votes for a candidate
     * GET /api/votes/candidate/{candidateId}/count
     * 
     * @param candidateId Candidate ID
     * @return Vote count
     */
    @GetMapping("/candidate/{candidateId}/count")
    public ResponseEntity<?> getVoteCountForCandidate(@PathVariable Long candidateId) {
        Long count = voteService.getVoteCountForCandidate(candidateId);
        Map<String, Object> response = new HashMap<>();
        response.put("candidateId", candidateId);
        response.put("voteCount", count);
        return ResponseEntity.ok(response);
    }

    /**
     * Get total votes in an election
     * GET /api/votes/election/{electionId}/count
     * 
     * @param electionId Election ID
     * @return Total vote count
     */
    @GetMapping("/election/{electionId}/count")
    public ResponseEntity<?> getTotalVotesInElection(@PathVariable Long electionId) {
        Long count = voteService.getTotalVotesInElection(electionId);
        Map<String, Object> response = new HashMap<>();
        response.put("electionId", electionId);
        response.put("totalVotes", count);
        return ResponseEntity.ok(response);
    }

    /**
     * Get election results
     * GET /api/votes/election/{electionId}/results
     * 
     * @param electionId Election ID
     * @return Election results (vote count per candidate)
     */
    @GetMapping("/election/{electionId}/results")
    public ResponseEntity<?> getElectionResults(@PathVariable Long electionId) {
        try {
            Map<Long, Long> results = voteService.getElectionResults(electionId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("electionId", electionId);
            response.put("results", results);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Get detailed election results with candidate names
     * GET /api/votes/election/{electionId}/results/detailed
     * 
     * @param electionId Election ID
     * @return Detailed election results
     */
    @GetMapping("/election/{electionId}/results/detailed")
    public ResponseEntity<?> getDetailedElectionResults(@PathVariable Long electionId) {
        try {
            Map<String, Long> results = voteService.getDetailedElectionResults(electionId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("electionId", electionId);
            response.put("results", results);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Get voter turnout for an election
     * GET /api/votes/election/{electionId}/turnout
     * 
     * @param electionId Election ID
     * @return Voter turnout percentage
     */
    @GetMapping("/election/{electionId}/turnout")
    public ResponseEntity<?> getVoterTurnout(@PathVariable Long electionId) {
        try {
            double turnout = voteService.getVoterTurnout(electionId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("electionId", electionId);
            response.put("turnoutPercentage", turnout);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }
}
