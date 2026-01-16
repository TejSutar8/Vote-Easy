/**
 * Voter Dashboard JavaScript
 */

let currentUser = null;

document.addEventListener('DOMContentLoaded', function() {
    // Check authentication
    if (!isAuthenticated() || !isVoter()) {
        window.location.href = 'login.html';
        return;
    }

    currentUser = getCurrentUser();
    document.getElementById('voterName').textContent = currentUser.fullName;

    loadActiveElections();
    loadMyVotes();
    populateResultsSelect();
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
    if (tabName === 'active-elections') {
        loadActiveElections();
    } else if (tabName === 'my-votes') {
        loadMyVotes();
    }
}

// Load Active Elections
async function loadActiveElections() {
    try {
        const response = await fetch(API.GET_RUNNING_ELECTIONS);
        const elections = await response.json();

        const electionsList = document.getElementById('activeElectionsList');
        electionsList.innerHTML = '';

        if (elections.length === 0) {
            electionsList.innerHTML = '<div class="empty-state"><h3>No active elections</h3><p>There are no elections available for voting at this time</p></div>';
            return;
        }

        for (const election of elections) {
            // Check if user has already voted
            const hasVoted = await checkIfVoted(currentUser.id, election.id);

            const card = document.createElement('div');
            card.className = 'card';
            card.innerHTML = `
                <h3>${election.title}</h3>
                <p>${election.description || 'No description'}</p>
                <p><strong>End Date:</strong> ${formatDate(election.endDate)}</p>
                ${hasVoted ? 
                    '<p style="color: green; font-weight: 600;">✓ You have already voted in this election</p>' : 
                    `<div class="card-actions">
                        <button onclick="goToVote(${election.id})" class="btn btn-primary">Vote Now</button>
                    </div>`
                }
            `;
            electionsList.appendChild(card);
        }
    } catch (error) {
        console.error('Error loading active elections:', error);
    }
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

// Go to Vote Page
function goToVote(electionId) {
    window.location.href = `vote.html?electionId=${electionId}`;
}

// Load My Votes
async function loadMyVotes() {
    try {
        const response = await fetch(API.GET_USER_VOTES(currentUser.id));
        const votes = await response.json();

        const myVotesList = document.getElementById('myVotesList');
        myVotesList.innerHTML = '';

        if (votes.length === 0) {
            myVotesList.innerHTML = '<div class="empty-state"><h3>No voting history</h3><p>You haven\'t cast any votes yet</p></div>';
            return;
        }

        for (const vote of votes) {
            // Fetch election and candidate details
            try {
                const electionResponse = await fetch(API.GET_ELECTION(vote.election.id));
                const election = await electionResponse.json();

                const candidateResponse = await fetch(API.GET_CANDIDATE(vote.candidate.id));
                const candidate = await candidateResponse.json();

                const card = document.createElement('div');
                card.className = 'card';
                card.innerHTML = `
                    <h3>${election.title}</h3>
                    <p><strong>Voted For:</strong> ${candidate.name}</p>
                    <p><strong>Party:</strong> ${candidate.party || 'Independent'}</p>
                    <p><strong>Voted At:</strong> ${formatDate(vote.votedAt)}</p>
                `;
                myVotesList.appendChild(card);
            } catch (err) {
                console.error('Error loading vote details:', err);
            }
        }
    } catch (error) {
        console.error('Error loading my votes:', error);
    }
}

// Populate Results Select
async function populateResultsSelect() {
    try {
        const response = await fetch(API.GET_COMPLETED_ELECTIONS);
        const elections = await response.json();

        const resultsSelect = document.getElementById('resultsElectionSelect');
        resultsSelect.innerHTML = '<option value="">Select Completed Election</option>';
        
        elections.forEach(election => {
            resultsSelect.innerHTML += `<option value="${election.id}">${election.title}</option>`;
        });
    } catch (error) {
        console.error('Error loading completed elections:', error);
    }
}

// View Results
async function viewResults() {
    const electionId = document.getElementById('resultsElectionSelect').value;
    if (!electionId) {
        return;
    }

    try {
        const [resultsResponse, candidatesResponse, countResponse, turnoutResponse] = await Promise.all([
            fetch(API.GET_ELECTION_RESULTS(electionId)),
            fetch(API.GET_ELECTION_CANDIDATES(electionId)),
            fetch(API.GET_VOTE_COUNT(electionId)),
            fetch(API.GET_TURNOUT(electionId))
        ]);

        const resultsData = await resultsResponse.json();
        const candidates = await candidatesResponse.json();
        const countData = await countResponse.json();
        const turnoutData = await turnoutResponse.json();

        const resultsDisplay = document.getElementById('resultsDisplay');
        resultsDisplay.innerHTML = '';

        if (resultsData.success) {
            const results = resultsData.results;
            const totalVotes = countData.totalVotes || 0;
            const turnout = turnoutData.turnoutPercentage || 0;

            resultsDisplay.innerHTML = `<div class="stats-grid">
                <div class="stat-card">
                    <h3>Total Votes</h3>
                    <div class="stat-value">${totalVotes}</div>
                </div>
                <div class="stat-card">
                    <h3>Voter Turnout</h3>
                    <div class="stat-value">${turnout.toFixed(1)}%</div>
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
