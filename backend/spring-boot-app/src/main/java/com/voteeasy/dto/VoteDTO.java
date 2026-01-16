package com.voteeasy.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Vote DTO
 * 
 * Data Transfer Object for casting a vote
 */
public class VoteDTO {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Election ID is required")
    private Long electionId;

    @NotNull(message = "Candidate ID is required")
    private Long candidateId;

    // Constructors
    public VoteDTO() {
    }

    public VoteDTO(Long userId, Long electionId, Long candidateId) {
        this.userId = userId;
        this.electionId = electionId;
        this.candidateId = candidateId;
    }

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getElectionId() {
        return electionId;
    }

    public void setElectionId(Long electionId) {
        this.electionId = electionId;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
    }
}
