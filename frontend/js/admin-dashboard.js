/**
 * Admin Dashboard JavaScript
 */

let currentUser = null;

document.addEventListener('DOMContentLoaded', function() {
    // Check authentication
    if (!isAuthenticated() || !isAdmin()) {
        window.location.href = 'login.html';
        return;
    }

    currentUser = getCurrentUser();
    document.getElementById('adminName').textContent = currentUser.fullName;

    loadElections();
    loadCandidates();
    populateElectionSelects();
});

// Tab Management
function showTab(tabName) {
    // Hide all tabs
    document.querySelectorAll('.tab-content').forEach(tab => {
        tab.classList.remove('active');
    });
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.classList.remove('active');
    });

    // Show selected tab
    document.getElementById(tabName + '-tab').classList.add('active');
    event.target.classList.add('active');

    // Reload data for specific tabs
    if (tabName === 'elections') {
        loadElections();
    } else if (tabName === 'candidates') {
        loadCandidates();
    }
}

// Load Elections
async function loadElections() {
    try {
        const response = await fetch(API.GET_ALL_ELECTIONS);
        const elections = await response.json();

        const electionsList = document.getElementById('electionsList');
        electionsList.innerHTML = '';

        if (elections.length === 0) {
            electionsList.innerHTML = '<div class="empty-state"><h3>No elections found</h3><p>Create your first election to get started</p></div>';
            return;
        }

        elections.forEach(election => {
            const card = document.createElement('div');
            card.className = 'card';
            card.innerHTML = `
                <h3>${election.title} ${election.isActive ? '<span class="badge badge-success">Active</span>' : '<span class="badge badge-danger">Inactive</span>'}</h3>
                <p>${election.description || 'No description'}</p>
                <p><strong>Start:</strong> ${formatDate(election.startDate)}</p>
                <p><strong>End:</strong> ${formatDate(election.endDate)}</p>
                <div class="card-actions">
                    <button onclick="toggleElectionStatus(${election.id}, ${election.isActive})" class="btn ${election.isActive ? 'btn-danger' : 'btn-success'}">
                        ${election.isActive ? 'Deactivate' : 'Activate'}
                    </button>
                    <button onclick="deleteElection(${election.id})" class="btn btn-danger">Delete</button>
                </div>
            `;
            electionsList.appendChild(card);
        });
    } catch (error) {
        console.error('Error loading elections:', error);
    }
}

// Create Election
document.getElementById('createElectionForm').addEventListener('submit', async function(e) {
    e.preventDefault();

    const electionData = {
        title: document.getElementById('electionTitle').value,
        description: document.getElementById('electionDescription').value,
        startDate: document.getElementById('startDate').value,
        endDate: document.getElementById('endDate').value,
        isActive: false
    };

    try {
        const response = await fetch(`${API.CREATE_ELECTION}?adminId=${currentUser.id}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(electionData)
        });

        const data = await response.json();

        if (data.success) {
            showMessage('createElectionMessage', 'Election created successfully!', 'success');
            e.target.reset();
            loadElections();
            populateElectionSelects();
        } else {
            showMessage('createElectionMessage', data.message, 'error');
        }
    } catch (error) {
        console.error('Error creating election:', error);
        showMessage('createElectionMessage', 'Error creating election', 'error');
    }
});

// Toggle Election Status
async function toggleElectionStatus(electionId, isActive) {
    try {
        const url = isActive ? API.DEACTIVATE_ELECTION(electionId) : API.ACTIVATE_ELECTION(electionId);
        const response = await fetch(url, { method: 'PUT' });
        const data = await response.json();

        if (data.success) {
            alert(data.message);
            loadElections();
        }
    } catch (error) {
        console.error('Error toggling election status:', error);
    }
}

// Delete Election
async function deleteElection(electionId) {
    if (!confirm('Are you sure you want to delete this election?')) {
        return;
    }

    try {
        const response = await fetch(API.DELETE_ELECTION(electionId), { method: 'DELETE' });
        const data = await response.json();

        if (data.success) {
            alert('Election deleted successfully');
            loadElections();
            populateElectionSelects();
        } else {
            alert(data.message);
        }
    } catch (error) {
        console.error('Error deleting election:', error);
        alert('Error deleting election');
    }
}

// Populate Election Selects
async function populateElectionSelects() {
    try {
        const response = await fetch(API.GET_ALL_ELECTIONS);
        const elections = await response.json();

        // Populate add candidate form
        const electionSelect = document.getElementById('electionSelect');
        electionSelect.innerHTML = '<option value="">Select Election</option>';
        elections.forEach(election => {
            electionSelect.innerHTML += `<option value="${election.id}">${election.title}</option>`;
        });

        // Populate results select
        const resultsSelect = document.getElementById('resultsElectionSelect');
        resultsSelect.innerHTML = '<option value="">Select Election</option>';
        elections.forEach(election => {
            resultsSelect.innerHTML += `<option value="${election.id}">${election.title}</option>`;
        });
    } catch (error) {
        console.error('Error loading elections for selects:', error);
    }
}

// Add Candidate
document.getElementById('addCandidateForm').addEventListener('submit', async function(e) {
    e.preventDefault();

    const electionId = document.getElementById('electionSelect').value;
    const candidateData = {
        name: document.getElementById('candidateName').value,
        party: document.getElementById('candidateParty').value,
        description: document.getElementById('candidateDescription').value
    };

    try {
        const response = await fetch(`${API.ADD_CANDIDATE}?electionId=${electionId}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(candidateData)
        });

        const data = await response.json();

        if (data.success) {
            showMessage('addCandidateMessage', 'Candidate added successfully!', 'success');
            e.target.reset();
            loadCandidates();
        } else {
            showMessage('addCandidateMessage', data.message, 'error');
        }
    } catch (error) {
        console.error('Error adding candidate:', error);
        showMessage('addCandidateMessage', 'Error adding candidate', 'error');
    }
});

// Load Candidates
async function loadCandidates() {
    try {
        const response = await fetch(API.GET_ALL_CANDIDATES);
        const candidates = await response.json();

        const candidatesList = document.getElementById('candidatesList');
        candidatesList.innerHTML = '<h3>All Candidates</h3>';

        if (candidates.length === 0) {
            candidatesList.innerHTML += '<div class="empty-state"><p>No candidates added yet</p></div>';
            return;
        }

        // Group candidates by election (if needed, display all for now)
        candidates.forEach(candidate => {
            const card = document.createElement('div');
            card.className = 'card';
            card.innerHTML = `
                <h3>${candidate.name}</h3>
                <p><strong>Party:</strong> ${candidate.party || 'Independent'}</p>
                <p>${candidate.description || 'No description'}</p>
                <div class="card-actions">
                    <button onclick="deleteCandidate(${candidate.id})" class="btn btn-danger">Delete</button>
                </div>
            `;
            candidatesList.appendChild(card);
        });
    } catch (error) {
        console.error('Error loading candidates:', error);
    }
}

// Delete Candidate
async function deleteCandidate(candidateId) {
    if (!confirm('Are you sure you want to delete this candidate?')) {
        return;
    }

    try {
        const response = await fetch(API.DELETE_CANDIDATE(candidateId), { method: 'DELETE' });
        const data = await response.json();

        if (data.success) {
            alert('Candidate deleted successfully');
            loadCandidates();
        } else {
            alert(data.message);
        }
    } catch (error) {
        console.error('Error deleting candidate:', error);
        alert('Error deleting candidate');
    }
}

// View Results
async function viewResults() {
    const electionId = document.getElementById('resultsElectionSelect').value;
    if (!electionId) {
        return;
    }

    try {
        const [resultsResponse, candidatesResponse, countResponse] = await Promise.all([
            fetch(API.GET_ELECTION_RESULTS(electionId)),
            fetch(API.GET_ELECTION_CANDIDATES(electionId)),
            fetch(API.GET_VOTE_COUNT(electionId))
        ]);

        const resultsData = await resultsResponse.json();
        const candidates = await candidatesResponse.json();
        const countData = await countResponse.json();

        const resultsDisplay = document.getElementById('resultsDisplay');
        resultsDisplay.innerHTML = '';

        if (resultsData.success) {
            const results = resultsData.results;
            const totalVotes = countData.totalVotes || 0;

            resultsDisplay.innerHTML = `<div class="stats-grid">
                <div class="stat-card">
                    <h3>Total Votes</h3>
                    <div class="stat-value">${totalVotes}</div>
                </div>
            </div>`;

            const resultsContainer = document.createElement('div');
            resultsContainer.className = 'results-container';

            // Sort candidates by vote count
            const sortedResults = Object.entries(results).sort((a, b) => b[1] - a[1]);

            sortedResults.forEach(([candidateName, voteCount], index) => {
                const percentage = totalVotes > 0 ? (voteCount / totalVotes * 100).toFixed(1) : 0;
                const isWinner = index === 0 && voteCount > 0;

                const resultItem = document.createElement('div');
                resultItem.className = `result-item ${isWinner ? 'result-winner' : ''}`;
                resultItem.innerHTML = `
                    <div class="candidate-info">
                        <div class="candidate-name">${candidateName}</div>
                    </div>
                    <div class="vote-count">${voteCount}</div>
                    <div class="vote-bar">
                        <div class="vote-bar-fill" style="width: ${percentage}%">${percentage}%</div>
                    </div>
                `;
                resultsContainer.appendChild(resultItem);
            });

            resultsDisplay.appendChild(resultsContainer);
        }
    } catch (error) {
        console.error('Error loading results:', error);
    }
}
