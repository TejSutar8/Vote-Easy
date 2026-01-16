package com.voteeasy.service;

import com.voteeasy.model.Candidate;
import com.voteeasy.model.Election;
import com.voteeasy.repository.CandidateRepository;
import com.voteeasy.repository.ElectionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Candidate Service
 * 
 * Business logic layer for candidate management operations
 */
@Service
@Transactional
public class CandidateService {

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private ElectionRepository electionRepository;

    /**
     * Add a candidate to an election
     * 
     * @param candidate Candidate data
     * @param electionId Election ID
     * @return Created candidate
     * @throws RuntimeException if election not found or has started
     */
    public Candidate addCandidate(Candidate candidate, Long electionId) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> new RuntimeException("Election not found with id: " + electionId));

        // Prevent adding candidates to elections that have started
        if (LocalDateTime.now().isAfter(election.getStartDate())) {
            throw new RuntimeException("Cannot add candidates to an election that has already started");
        }

        candidate.setElection(election);
        return candidateRepository.save(candidate);
    }

    /**
     * Get candidate by ID
     * 
     * @param id Candidate ID
     * @return Candidate
     * @throws RuntimeException if candidate not found
     */
    public Candidate getCandidateById(Long id) {
        return candidateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidate not found with id: " + id));
    }

    /**
     * Get all candidates
     * 
     * @return List of all candidates
     */
    public List<Candidate> getAllCandidates() {
        return candidateRepository.findAll();
    }

    /**
     * Get candidates for a specific election
     * 
     * @param electionId Election ID
     * @return List of candidates in the election
     */
    public List<Candidate> getCandidatesByElectionId(Long electionId) {
        return candidateRepository.findByElectionId(electionId);
    }

    /**
     * Get candidates by party
     * 
     * @param party Party name
     * @return List of candidates from the party
     */
    public List<Candidate> getCandidatesByParty(String party) {
        return candidateRepository.findByParty(party);
    }

    /**
     * Count candidates in an election
     * 
     * @param electionId Election ID
     * @return Number of candidates
     */
    public Long countCandidatesInElection(Long electionId) {
        return candidateRepository.countByElectionId(electionId);
    }

    /**
     * Update candidate
     * 
     * @param id Candidate ID
     * @param candidate Updated candidate data
     * @return Updated candidate
     * @throws RuntimeException if candidate not found or election has started
     */
    public Candidate updateCandidate(Long id, Candidate candidate) {
        Candidate existingCandidate = getCandidateById(id);

        // Prevent updates if election has started
        if (LocalDateTime.now().isAfter(existingCandidate.getElection().getStartDate())) {
            throw new RuntimeException("Cannot update candidate after election has started");
        }

        existingCandidate.setName(candidate.getName());
        existingCandidate.setParty(candidate.getParty());
        existingCandidate.setDescription(candidate.getDescription());
        existingCandidate.setPhotoUrl(candidate.getPhotoUrl());

        return candidateRepository.save(existingCandidate);
    }

    /**
     * Delete candidate
     * 
     * @param id Candidate ID
     * @throws RuntimeException if candidate not found or election has started
     */
    public void deleteCandidate(Long id) {
        Candidate candidate = getCandidateById(id);

        // Prevent deletion if election has started
        if (LocalDateTime.now().isAfter(candidate.getElection().getStartDate())) {
            throw new RuntimeException("Cannot delete candidate after election has started");
        }

        candidateRepository.deleteById(id);
    }
}
