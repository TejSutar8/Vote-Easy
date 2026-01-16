package com.voteeasy.controller;

import com.voteeasy.model.Candidate;
import com.voteeasy.service.CandidateService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Candidate Controller
 * 
 * REST API endpoints for candidate management operations
 * Base URL: /api/candidates
 */
@RestController
@RequestMapping("/candidates")
@CrossOrigin(origins = "*")
public class CandidateController {

    @Autowired
    private CandidateService candidateService;

    /**
     * Add a candidate to an election
     * POST /api/candidates?electionId={electionId}
     * 
     * @param candidate Candidate data
     * @param electionId Election ID
     * @return Created candidate
     */
    @PostMapping
    public ResponseEntity<?> addCandidate(@Valid @RequestBody Candidate candidate, 
                                         @RequestParam Long electionId) {
        try {
            Candidate createdCandidate = candidateService.addCandidate(candidate, electionId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Candidate added successfully");
            response.put("candidate", createdCandidate);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Get candidate by ID
     * GET /api/candidates/{id}
     * 
     * @param id Candidate ID
     * @return Candidate data
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getCandidateById(@PathVariable Long id) {
        try {
            Candidate candidate = candidateService.getCandidateById(id);
            return ResponseEntity.ok(candidate);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    /**
     * Get all candidates
     * GET /api/candidates
     * 
     * @return List of all candidates
     */
    @GetMapping
    public ResponseEntity<List<Candidate>> getAllCandidates() {
        List<Candidate> candidates = candidateService.getAllCandidates();
        return ResponseEntity.ok(candidates);
    }

    /**
     * Get candidates for a specific election
     * GET /api/candidates/election/{electionId}
     * 
     * @param electionId Election ID
     * @return List of candidates in the election
     */
    @GetMapping("/election/{electionId}")
    public ResponseEntity<List<Candidate>> getCandidatesByElection(@PathVariable Long electionId) {
        List<Candidate> candidates = candidateService.getCandidatesByElectionId(electionId);
        return ResponseEntity.ok(candidates);
    }

    /**
     * Get candidates by party
     * GET /api/candidates/party/{party}
     * 
     * @param party Party name
     * @return List of candidates from the party
     */
    @GetMapping("/party/{party}")
    public ResponseEntity<List<Candidate>> getCandidatesByParty(@PathVariable String party) {
        List<Candidate> candidates = candidateService.getCandidatesByParty(party);
        return ResponseEntity.ok(candidates);
    }

    /**
     * Update candidate
     * PUT /api/candidates/{id}
     * 
     * @param id Candidate ID
     * @param candidate Updated candidate data
     * @return Updated candidate
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCandidate(@PathVariable Long id, @RequestBody Candidate candidate) {
        try {
            Candidate updatedCandidate = candidateService.updateCandidate(id, candidate);
            return ResponseEntity.ok(updatedCandidate);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Delete candidate
     * DELETE /api/candidates/{id}
     * 
     * @param id Candidate ID
     * @return Success message
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCandidate(@PathVariable Long id) {
        try {
            candidateService.deleteCandidate(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Candidate deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }
}
