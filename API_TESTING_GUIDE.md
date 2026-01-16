# 🧪 Vote-Easy API Testing Guide

This document provides example API requests for testing the Vote-Easy backend using tools like Postman, cURL, or browser.

---

## 🔗 Base URL

```
http://localhost:8080/api
```

---

## 👤 User Management APIs

### 1. Register New Voter

**Endpoint:** `POST /users/register`

**Request Body:**
```json
{
    "username": "newvoter",
    "email": "newvoter@example.com",
    "password": "password123",
    "fullName": "New Voter Name"
}
```

**cURL Command:**
```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "newvoter",
    "email": "newvoter@example.com",
    "password": "password123",
    "fullName": "New Voter Name"
  }'
```

---

### 2. User Login

**Endpoint:** `POST /users/login`

**Request Body:**
```json
{
    "username": "admin",
    "password": "admin123"
}
```

**cURL Command:**
```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

**Expected Response:**
```json
{
    "success": true,
    "message": "Login successful",
    "user": {
        "id": 1,
        "username": "admin",
        "email": "admin@voteeasy.com",
        "fullName": "System Administrator",
        "role": {
            "id": 1,
            "name": "ADMIN"
        },
        "isActive": true
    }
}
```

---

### 3. Get All Voters

**Endpoint:** `GET /users/voters`

**cURL Command:**
```bash
curl http://localhost:8080/api/users/voters
```

---

## 🗳️ Election Management APIs

### 1. Create Election

**Endpoint:** `POST /elections?adminId=1`

**Request Body:**
```json
{
    "title": "Student Council Election 2026",
    "description": "Annual student council election",
    "startDate": "2026-03-01T09:00:00",
    "endDate": "2026-03-15T18:00:00"
}
```

**cURL Command:**
```bash
curl -X POST "http://localhost:8080/api/elections?adminId=1" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Student Council Election 2026",
    "description": "Annual student council election",
    "startDate": "2026-03-01T09:00:00",
    "endDate": "2026-03-15T18:00:00"
  }'
```

---

### 2. Get All Elections

**Endpoint:** `GET /elections`

**cURL Command:**
```bash
curl http://localhost:8080/api/elections
```

---

### 3. Get Active Elections

**Endpoint:** `GET /elections/active`

**cURL Command:**
```bash
curl http://localhost:8080/api/elections/active
```

---

### 4. Activate Election

**Endpoint:** `PUT /elections/{id}/activate`

**cURL Command:**
```bash
curl -X PUT http://localhost:8080/api/elections/1/activate
```

---

### 5. Deactivate Election

**Endpoint:** `PUT /elections/{id}/deactivate`

**cURL Command:**
```bash
curl -X PUT http://localhost:8080/api/elections/1/deactivate
```

---

## 👥 Candidate Management APIs

### 1. Add Candidate

**Endpoint:** `POST /candidates?electionId=1`

**Request Body:**
```json
{
    "name": "John Smith",
    "party": "Progressive Party",
    "description": "Experienced leader with vision for change"
}
```

**cURL Command:**
```bash
curl -X POST "http://localhost:8080/api/candidates?electionId=1" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Smith",
    "party": "Progressive Party",
    "description": "Experienced leader with vision for change"
  }'
```

---

### 2. Get Candidates by Election

**Endpoint:** `GET /candidates/election/{electionId}`

**cURL Command:**
```bash
curl http://localhost:8080/api/candidates/election/1
```

---

### 3. Delete Candidate

**Endpoint:** `DELETE /candidates/{id}`

**cURL Command:**
```bash
curl -X DELETE http://localhost:8080/api/candidates/1
```

---

## 🗳️ Voting APIs

### 1. Cast Vote

**Endpoint:** `POST /votes`

**Request Body:**
```json
{
    "userId": 2,
    "electionId": 1,
    "candidateId": 1
}
```

**cURL Command:**
```bash
curl -X POST http://localhost:8080/api/votes \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 2,
    "electionId": 1,
    "candidateId": 1
  }'
```

---

### 2. Check if User Voted

**Endpoint:** `GET /votes/check?userId={userId}&electionId={electionId}`

**cURL Command:**
```bash
curl "http://localhost:8080/api/votes/check?userId=2&electionId=1"
```

**Expected Response:**
```json
{
    "hasVoted": true
}
```

---

### 3. Get Election Results

**Endpoint:** `GET /votes/election/{electionId}/results/detailed`

**cURL Command:**
```bash
curl http://localhost:8080/api/votes/election/1/results/detailed
```

**Expected Response:**
```json
{
    "success": true,
    "electionId": 1,
    "results": {
        "Alice Johnson": 15,
        "Michael Brown": 12,
        "Sarah Davis": 8
    }
}
```

---

### 4. Get Vote Count

**Endpoint:** `GET /votes/election/{electionId}/count`

**cURL Command:**
```bash
curl http://localhost:8080/api/votes/election/1/count
```

---

### 5. Get Voter Turnout

**Endpoint:** `GET /votes/election/{electionId}/turnout`

**cURL Command:**
```bash
curl http://localhost:8080/api/votes/election/1/turnout
```

**Expected Response:**
```json
{
    "success": true,
    "electionId": 1,
    "turnoutPercentage": 75.5
}
```

---

## 🧪 Complete Testing Workflow

### Step 1: Setup
```bash
# 1. Verify backend is running
curl http://localhost:8080/api/elections

# 2. Login as admin
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}'
```

### Step 2: Create Election
```bash
# Create new election
curl -X POST "http://localhost:8080/api/elections?adminId=1" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Election",
    "description": "Testing election",
    "startDate": "2026-01-20T09:00:00",
    "endDate": "2026-01-25T18:00:00"
  }'

# Note the returned election ID (e.g., 2)
```

### Step 3: Add Candidates
```bash
# Add Candidate 1
curl -X POST "http://localhost:8080/api/candidates?electionId=2" \
  -H "Content-Type: application/json" \
  -d '{"name": "Candidate A", "party": "Party A", "description": "Description A"}'

# Add Candidate 2
curl -X POST "http://localhost:8080/api/candidates?electionId=2" \
  -H "Content-Type: application/json" \
  -d '{"name": "Candidate B", "party": "Party B", "description": "Description B"}'
```

### Step 4: Activate Election
```bash
curl -X PUT http://localhost:8080/api/elections/2/activate
```

### Step 5: Register Voters and Vote
```bash
# Register voter
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testvoter1",
    "email": "testvoter1@example.com",
    "password": "password123",
    "fullName": "Test Voter One"
  }'

# Cast vote (note the returned user ID)
curl -X POST http://localhost:8080/api/votes \
  -H "Content-Type: application/json" \
  -d '{"userId": 5, "electionId": 2, "candidateId": 3}'
```

### Step 6: Check Results
```bash
# Get detailed results
curl http://localhost:8080/api/votes/election/2/results/detailed

# Get turnout
curl http://localhost:8080/api/votes/election/2/turnout
```

---

## 🐛 Error Responses

### Common Error Scenarios

**1. User Already Exists**
```json
{
    "success": false,
    "message": "Username already exists"
}
```

**2. Invalid Login**
```json
{
    "success": false,
    "message": "Invalid username or password"
}
```

**3. Already Voted**
```json
{
    "success": false,
    "message": "User has already voted in this election"
}
```

**4. Election Not Active**
```json
{
    "success": false,
    "message": "Election is not currently accepting votes"
}
```

---

## 📊 Postman Collection

You can import this JSON into Postman for easy testing:

```json
{
    "info": {
        "name": "Vote-Easy API",
        "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
    },
    "item": [
        {
            "name": "Users",
            "item": [
                {
                    "name": "Login",
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "url": "http://localhost:8080/api/users/login",
                        "body": {
                            "mode": "raw",
                            "raw": "{\"username\":\"admin\",\"password\":\"admin123\"}"
                        }
                    }
                },
                {
                    "name": "Register",
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "url": "http://localhost:8080/api/users/register",
                        "body": {
                            "mode": "raw",
                            "raw": "{\"username\":\"newvoter\",\"email\":\"voter@example.com\",\"password\":\"password123\",\"fullName\":\"New Voter\"}"
                        }
                    }
                }
            ]
        }
    ]
}
```

---

## 🎯 Quick Test Checklist

Use this checklist for rapid testing:

- [ ] Backend starts successfully
- [ ] Can access /api/elections
- [ ] Admin login works
- [ ] Can create election
- [ ] Can add candidates
- [ ] Can activate election
- [ ] Voter registration works
- [ ] Voter login works
- [ ] Can cast vote
- [ ] Cannot vote twice
- [ ] Results display correctly
- [ ] Turnout calculates correctly

---

**Happy Testing! 🚀**
