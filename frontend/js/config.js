/**
 * Vote-Easy Configuration
 * 
 * Central configuration file for API endpoints and constants
 * Update API_BASE_URL to match your backend server
 */

// API Configuration
const API_BASE_URL = 'http://localhost:8080/api';

// API Endpoints
const API = {
    // User endpoints
    LOGIN: `${API_BASE_URL}/users/login`,
    REGISTER: `${API_BASE_URL}/users/register`,
    GET_USER: (id) => `${API_BASE_URL}/users/${id}`,
    GET_ALL_USERS: `${API_BASE_URL}/users`,
    GET_VOTERS: `${API_BASE_URL}/users/voters`,
    
    // Election endpoints
    GET_ALL_ELECTIONS: `${API_BASE_URL}/elections`,
    GET_ELECTION: (id) => `${API_BASE_URL}/elections/${id}`,
    CREATE_ELECTION: `${API_BASE_URL}/elections`,
    UPDATE_ELECTION: (id) => `${API_BASE_URL}/elections/${id}`,
    DELETE_ELECTION: (id) => `${API_BASE_URL}/elections/${id}`,
    ACTIVATE_ELECTION: (id) => `${API_BASE_URL}/elections/${id}/activate`,
    DEACTIVATE_ELECTION: (id) => `${API_BASE_URL}/elections/${id}/deactivate`,
    GET_ACTIVE_ELECTIONS: `${API_BASE_URL}/elections/active`,
    GET_RUNNING_ELECTIONS: `${API_BASE_URL}/elections/running`,
    GET_COMPLETED_ELECTIONS: `${API_BASE_URL}/elections/completed`,
    
    // Candidate endpoints
    GET_ALL_CANDIDATES: `${API_BASE_URL}/candidates`,
    GET_CANDIDATE: (id) => `${API_BASE_URL}/candidates/${id}`,
    ADD_CANDIDATE: `${API_BASE_URL}/candidates`,
    UPDATE_CANDIDATE: (id) => `${API_BASE_URL}/candidates/${id}`,
    DELETE_CANDIDATE: (id) => `${API_BASE_URL}/candidates/${id}`,
    GET_ELECTION_CANDIDATES: (electionId) => `${API_BASE_URL}/candidates/election/${electionId}`,
    
    // Vote endpoints
    CAST_VOTE: `${API_BASE_URL}/votes`,
    CHECK_VOTED: `${API_BASE_URL}/votes/check`,
    GET_USER_VOTES: (userId) => `${API_BASE_URL}/votes/user/${userId}`,
    GET_ELECTION_RESULTS: (electionId) => `${API_BASE_URL}/votes/election/${electionId}/results/detailed`,
    GET_VOTE_COUNT: (electionId) => `${API_BASE_URL}/votes/election/${electionId}/count`,
    GET_TURNOUT: (electionId) => `${API_BASE_URL}/votes/election/${electionId}/turnout`
};

// Session Storage Keys
const STORAGE_KEYS = {
    USER: 'voteeasy_user',
    USER_ID: 'voteeasy_user_id',
    USER_ROLE: 'voteeasy_user_role',
    USER_NAME: 'voteeasy_user_name'
};

/**
 * Get current user from session storage
 */
function getCurrentUser() {
    const user = sessionStorage.getItem(STORAGE_KEYS.USER);
    return user ? JSON.parse(user) : null;
}

/**
 * Save user to session storage
 */
function saveUser(user) {
    sessionStorage.setItem(STORAGE_KEYS.USER, JSON.stringify(user));
    sessionStorage.setItem(STORAGE_KEYS.USER_ID, user.id);
    sessionStorage.setItem(STORAGE_KEYS.USER_ROLE, user.role.name);
    sessionStorage.setItem(STORAGE_KEYS.USER_NAME, user.fullName);
}

/**
 * Clear user session
 */
function clearSession() {
    sessionStorage.removeItem(STORAGE_KEYS.USER);
    sessionStorage.removeItem(STORAGE_KEYS.USER_ID);
    sessionStorage.removeItem(STORAGE_KEYS.USER_ROLE);
    sessionStorage.removeItem(STORAGE_KEYS.USER_NAME);
}

/**
 * Check if user is authenticated
 */
function isAuthenticated() {
    return getCurrentUser() !== null;
}

/**
 * Check if user is admin
 */
function isAdmin() {
    const role = sessionStorage.getItem(STORAGE_KEYS.USER_ROLE);
    return role === 'ADMIN';
}

/**
 * Check if user is voter
 */
function isVoter() {
    const role = sessionStorage.getItem(STORAGE_KEYS.USER_ROLE);
    return role === 'VOTER';
}

/**
 * Logout function
 */
function logout() {
    clearSession();
    window.location.href = 'login.html';
}

/**
 * Format date for display
 */
function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleString('en-US', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

/**
 * Show message
 */
function showMessage(elementId, message, type = 'success') {
    const messageEl = document.getElementById(elementId);
    if (messageEl) {
        messageEl.textContent = message;
        messageEl.className = `message ${type}`;
        messageEl.style.display = 'block';
    }
}

/**
 * Hide message
 */
function hideMessage(elementId) {
    const messageEl = document.getElementById(elementId);
    if (messageEl) {
        messageEl.style.display = 'none';
    }
}
