/**
 * Vote Page JavaScript
 */

let currentUser = null;
let electionId = null;
let selectedCandidate = null;

document.addEventListener('DOMContentLoaded', async function() {
    // Check authentication
    if (!isAuthenticated() || !isVoter()) {
        window.location.href = 'login.html';
        return;
    }

    currentUser = getCurrentUser();

    // Get election ID from URL
    const urlParams = new URLSearchParams(window.location.search);
    electionId = urlParams.get('electionId');

    if (!electionId) {
        alert('Invalid election');
        window.location.href = 'voter-dashboard.html';
        return;
    }

    // Check if user has already voted
    const hasVoted = await checkIfVoted(currentUser.id, electionId);
    if (hasVoted) {
        alert('You have already voted in this election');
        window.location.href = 'voter-dashboard.html';
        return;
    }

    loadElectionDetails();
    loadCandidates();
});

// Load Election Details
async function loadElectionDetails() {
    try {
        const response = await fetch(API.GET_ELECTION(electionId));
        const election = await response.json();

        document.getElementById('electionTitle').textContent = election.title;
        document.getElementById('electionDescription').textContent = election.description || 'No description available';
    } catch (error) {
        console.error('Error loading election details:', error);
        alert('Error loading election details');
        window.location.href = 'voter-dashboard.html';
    }
}

// Load Candidates
async function loadCandidates() {
    try {
        const response = await fetch(API.GET_ELECTION_CANDIDATES(electionId));
        const candidates = await response.json();

        const candidatesList = document.getElementById('candidatesList');
        candidatesList.innerHTML = '';

        if (candidates.length === 0) {
            candidatesList.innerHTML = '<div class="empty-state"><h3>No candidates</h3><p>No candidates have been added to this election yet</p></div>';
            return;
        }

        candidates.forEach(candidate => {
            const card = document.createElement('div');
            card.className = 'candidate-card';
            card.setAttribute('data-candidate-id', candidate.id);
            card.innerHTML = `
                <h3>${candidate.name}</h3>
                ${candidate.party ? `<div class="party">${candidate.party}</div>` : ''}
                ${candidate.description ? `<div class="description">${candidate.description}</div>` : ''}
                <button onclick="selectCandidate(${candidate.id}, '${candidate.name}')" class="btn btn-primary btn-vote">Select</button>
            `;
            candidatesList.appendChild(card);
        });
    } catch (error) {
        console.error('Error loading candidates:', error);
    }
}

// Select Candidate
function selectCandidate(candidateId, candidateName) {
    selectedCandidate = candidateId;

    // Remove selection from all cards
    document.querySelectorAll('.candidate-card').forEach(card => {
        card.classList.remove('selected');
    });

    // Add selection to clicked card
    const selectedCard = document.querySelector(`[data-candidate-id="${candidateId}"]`);
    if (selectedCard) {
        selectedCard.classList.add('selected');
    }

    // Show confirmation section
    document.getElementById('selectedCandidateName').textContent = candidateName;
    document.getElementById('confirmSection').style.display = 'block';

    // Scroll to confirmation
    document.getElementById('confirmSection').scrollIntoView({ behavior: 'smooth' });
}

// Confirm Vote
async function confirmVote() {
    if (!selectedCandidate) {
        alert('Please select a candidate');
        return;
    }

    const voteData = {
        userId: currentUser.id,
        electionId: parseInt(electionId),
        candidateId: selectedCandidate
    };

    try {
        const response = await fetch(API.CAST_VOTE, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(voteData)
        });

        const data = await response.json();

        if (data.success) {
            showMessage('message', 'Vote cast successfully! Thank you for voting.', 'success');
            
            setTimeout(() => {
                window.location.href = 'voter-dashboard.html';
            }, 2000);
        } else {
            showMessage('message', data.message || 'Failed to cast vote', 'error');
        }
    } catch (error) {
        console.error('Error casting vote:', error);
        showMessage('message', 'Network error. Please try again.', 'error');
    }
}

// Cancel Vote
function cancelVote() {
    selectedCandidate = null;
    document.querySelectorAll('.candidate-card').forEach(card => {
        card.classList.remove('selected');
    });
    document.getElementById('confirmSection').style.display = 'none';
}

// Check if User Has Voted
async function checkIfVoted(userId, electionId) {
    try {
        const response = await fetch(`${API.CHECK_VOTED}?userId=${userId}&electionId=${electionId}`);
        const data = await response.json();
        return data.hasVoted;
    } catch (error) {
        console.error('Error checking vote status:', error);
        return false;
    }
}

// Go Back to Dashboard
function goBack() {
    window.location.href = 'voter-dashboard.html';
}
