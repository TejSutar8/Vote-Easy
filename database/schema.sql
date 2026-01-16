-- =============================================
-- Vote-Easy Database Schema
-- PostgreSQL Database Schema for Online Voting System
-- =============================================

-- Drop existing tables (in reverse order of dependencies)
DROP TABLE IF EXISTS votes CASCADE;
DROP TABLE IF EXISTS candidates CASCADE;
DROP TABLE IF EXISTS elections CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS roles CASCADE;

-- =============================================
-- Table: roles
-- Description: Stores user role types (ADMIN, VOTER)
-- =============================================
CREATE TABLE roles (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- Table: users
-- Description: Stores all user accounts (admin and voters)
-- =============================================
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL, -- Should store hashed password
    full_name VARCHAR(255) NOT NULL,
    role_id INTEGER NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- =============================================
-- Table: elections
-- Description: Stores election details
-- =============================================
CREATE TABLE elections (
    id SERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    is_active BOOLEAN DEFAULT FALSE,
    created_by INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE
);

-- =============================================
-- Table: candidates
-- Description: Stores candidates for each election
-- =============================================
CREATE TABLE candidates (
    id SERIAL PRIMARY KEY,
    election_id INTEGER NOT NULL,
    name VARCHAR(255) NOT NULL,
    party VARCHAR(100),
    description TEXT,
    photo_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (election_id) REFERENCES elections(id) ON DELETE CASCADE
);

-- =============================================
-- Table: votes
-- Description: Stores voting records (one vote per user per election)
-- =============================================
CREATE TABLE votes (
    id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL,
    election_id INTEGER NOT NULL,
    candidate_id INTEGER NOT NULL,
    voted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (election_id) REFERENCES elections(id) ON DELETE CASCADE,
    FOREIGN KEY (candidate_id) REFERENCES candidates(id) ON DELETE CASCADE,
    UNIQUE (user_id, election_id) -- Ensures one vote per user per election
);

-- =============================================
-- Indexes for Performance
-- =============================================
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_role ON users(role_id);
CREATE INDEX idx_elections_active ON elections(is_active);
CREATE INDEX idx_elections_dates ON elections(start_date, end_date);
CREATE INDEX idx_candidates_election ON candidates(election_id);
CREATE INDEX idx_votes_election ON votes(election_id);
CREATE INDEX idx_votes_candidate ON votes(candidate_id);
CREATE INDEX idx_votes_user_election ON votes(user_id, election_id);

-- =============================================
-- Initial Data: Roles
-- =============================================
INSERT INTO roles (name, description) VALUES
('ADMIN', 'System administrator with full access'),
('VOTER', 'Regular voter with voting privileges');

-- =============================================
-- Initial Data: Admin User
-- Default Admin Credentials:
-- Username: admin
-- Password: admin123 (plain text for demo - should be hashed in production)
-- =============================================
INSERT INTO users (username, email, password, full_name, role_id) VALUES
('admin', 'admin@voteeasy.com', 'admin123', 'System Administrator', 1);

-- =============================================
-- Sample Data: Voters (For Testing)
-- =============================================
INSERT INTO users (username, email, password, full_name, role_id) VALUES
('john_doe', 'john@example.com', 'password123', 'John Doe', 2),
('jane_smith', 'jane@example.com', 'password123', 'Jane Smith', 2),
('bob_wilson', 'bob@example.com', 'password123', 'Bob Wilson', 2);

-- =============================================
-- Sample Data: Elections (For Testing)
-- =============================================
INSERT INTO elections (title, description, start_date, end_date, is_active, created_by) VALUES
('University Student Council Election 2026', 
 'Annual election for student council president and vice president', 
 '2026-02-01 09:00:00', 
 '2026-02-15 18:00:00', 
 TRUE, 
 1);

-- =============================================
-- Sample Data: Candidates (For Testing)
-- =============================================
INSERT INTO candidates (election_id, name, party, description) VALUES
(1, 'Alice Johnson', 'Progressive Party', 'Experienced leader focused on student welfare and infrastructure'),
(1, 'Michael Brown', 'Unity Party', 'Advocate for academic excellence and campus diversity'),
(1, 'Sarah Davis', 'Independent', 'Fresh perspective with focus on sustainability and technology');

-- =============================================
-- Views for Analytics
-- =============================================

-- View: Election Results Summary
CREATE VIEW vw_election_results AS
SELECT 
    e.id AS election_id,
    e.title AS election_title,
    c.id AS candidate_id,
    c.name AS candidate_name,
    c.party,
    COUNT(v.id) AS vote_count
FROM elections e
LEFT JOIN candidates c ON e.id = c.election_id
LEFT JOIN votes v ON c.id = v.candidate_id
GROUP BY e.id, e.title, c.id, c.name, c.party
ORDER BY e.id, vote_count DESC;

-- View: Voter Turnout
CREATE VIEW vw_voter_turnout AS
SELECT 
    e.id AS election_id,
    e.title AS election_title,
    COUNT(DISTINCT u.id) AS total_eligible_voters,
    COUNT(DISTINCT v.user_id) AS total_votes_cast,
    ROUND((COUNT(DISTINCT v.user_id)::NUMERIC / NULLIF(COUNT(DISTINCT u.id), 0)) * 100, 2) AS turnout_percentage
FROM elections e
CROSS JOIN users u
LEFT JOIN votes v ON e.id = v.election_id AND u.id = v.user_id
WHERE u.role_id = 2 -- Only voters
GROUP BY e.id, e.title;

-- =============================================
-- End of Schema
-- =============================================
