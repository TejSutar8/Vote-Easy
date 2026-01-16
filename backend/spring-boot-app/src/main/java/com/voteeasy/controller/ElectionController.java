package com.voteeasy.controller;

import com.voteeasy.model.Election;
import com.voteeasy.service.ElectionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Election Controller
 * 
 * REST API endpoints for election management operations
 * Base URL: /api/elections
 */
@RestController
@RequestMapping("/elections")
@CrossOrigin(origins = "*")
public class ElectionController {

    @Autowired
    private ElectionService electionService;

    /**
     * Create a new election
     * POST /api/elections?adminId={adminId}
     * 
     * @param election Election data
     * @param adminId Admin user ID
     * @return Created election
     */
    @PostMapping
    public ResponseEntity<?> createElection(@Valid @RequestBody Election election, 
                                           @RequestParam Long adminId) {
        try {
            Election createdElection = electionService.createElection(election, adminId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Election created successfully");
            response.put("election", createdElection);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Get election by ID
     * GET /api/elections/{id}
     * 
     * @param id Election ID
     * @return Election data
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getElectionById(@PathVariable Long id) {
        try {
            Election election = electionService.getElectionById(id);
            return ResponseEntity.ok(election);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    /**
     * Get all elections
     * GET /api/elections
     * 
     * @return List of all elections
     */
    @GetMapping
    public ResponseEntity<List<Election>> getAllElections() {
        List<Election> elections = electionService.getAllElections();
        return ResponseEntity.ok(elections);
    }

    /**
     * Get active elections
     * GET /api/elections/active
     * 
     * @return List of active elections
     */
    @GetMapping("/active")
    public ResponseEntity<List<Election>> getActiveElections() {
        List<Election> elections = electionService.getActiveElections();
        return ResponseEntity.ok(elections);
    }

    /**
     * Get currently running elections
     * GET /api/elections/running
     * 
     * @return List of currently running elections
     */
    @GetMapping("/running")
    public ResponseEntity<List<Election>> getCurrentlyRunningElections() {
        List<Election> elections = electionService.getCurrentlyRunningElections();
        return ResponseEntity.ok(elections);
    }

    /**
     * Get upcoming elections
     * GET /api/elections/upcoming
     * 
     * @return List of upcoming elections
     */
    @GetMapping("/upcoming")
    public ResponseEntity<List<Election>> getUpcomingElections() {
        List<Election> elections = electionService.getUpcomingElections();
        return ResponseEntity.ok(elections);
    }

    /**
     * Get completed elections
     * GET /api/elections/completed
     * 
     * @return List of completed elections
     */
    @GetMapping("/completed")
    public ResponseEntity<List<Election>> getCompletedElections() {
        List<Election> elections = electionService.getCompletedElections();
        return ResponseEntity.ok(elections);
    }

    /**
     * Update election
     * PUT /api/elections/{id}
     * 
     * @param id Election ID
     * @param election Updated election data
     * @return Updated election
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateElection(@PathVariable Long id, @RequestBody Election election) {
        try {
            Election updatedElection = electionService.updateElection(id, election);
            return ResponseEntity.ok(updatedElection);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Activate election
     * PUT /api/elections/{id}/activate
     * 
     * @param id Election ID
     * @return Updated election
     */
    @PutMapping("/{id}/activate")
    public ResponseEntity<?> activateElection(@PathVariable Long id) {
        try {
            Election election = electionService.activateElection(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Election activated successfully");
            response.put("election", election);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Deactivate election
     * PUT /api/elections/{id}/deactivate
     * 
     * @param id Election ID
     * @return Updated election
     */
    @PutMapping("/{id}/deactivate")
    public ResponseEntity<?> deactivateElection(@PathVariable Long id) {
        try {
            Election election = electionService.deactivateElection(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Election deactivated successfully");
            response.put("election", election);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Delete election
     * DELETE /api/elections/{id}
     * 
     * @param id Election ID
     * @return Success message
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteElection(@PathVariable Long id) {
        try {
            electionService.deleteElection(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Election deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }
}
