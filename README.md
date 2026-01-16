# 🗳️ Vote-Easy: Online Voting System with Analytics

![Vote-Easy Logo](https://img.shields.io/badge/Vote--Easy-v1.0.0-blue)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.1-green)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![Python](https://img.shields.io/badge/Python-3.8+-yellow)

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Project Structure](#project-structure)
- [Setup Instructions](#setup-instructions)
- [API Endpoints](#api-endpoints)
- [Screenshots](#screenshots)
- [Academic Project Details](#academic-project-details)
- [Contributors](#contributors)
- [License](#license)

---

## 🌟 Overview

**Vote-Easy** is a secure, scalable, cross-platform online voting system developed as a **Final Year B.Sc Computer Science Project**. The system allows administrators to create and manage elections, voters to cast their votes securely, and provides comprehensive analytics for result visualization.

### Key Highlights

- **Secure Voting**: One vote per voter per election, no vote modification
- **Role-Based Access**: Separate interfaces for Admin and Voter roles
- **Real-Time Results**: Live election results with visual analytics
- **Cross-Platform**: Works seamlessly on Windows, macOS, and Linux
- **Data Analytics**: Python-based analytics module with visualization

---

## ✨ Features

### Admin Features
- ✅ Create and manage elections
- ✅ Add candidates to elections
- ✅ Activate/Deactivate elections
- ✅ View real-time results
- ✅ Monitor voter turnout
- ✅ Generate analytics reports

### Voter Features
- ✅ User registration
- ✅ Secure login
- ✅ View active elections
- ✅ Cast votes (one per election)
- ✅ View voting history
- ✅ Access completed election results

### Analytics Features
- ✅ Vote count analysis
- ✅ Candidate comparison charts
- ✅ Voter turnout statistics
- ✅ Visual reports (bar charts, pie charts)
- ✅ Exportable reports

---

## 🛠️ Technology Stack

### Backend
- **Language**: Java 17
- **Framework**: Spring Boot 3.2.1
- **ORM**: Spring Data JPA + Hibernate
- **Build Tool**: Maven
- **Database**: PostgreSQL 16

### Frontend
- **HTML5**: Semantic markup
- **CSS3**: Modern responsive design
- **JavaScript**: Vanilla JS (no frameworks)
- **AJAX**: Fetch API for backend communication

### Analytics
- **Language**: Python 3.8+
- **Libraries**: 
  - pandas (data processing)
  - numpy (numerical operations)
  - matplotlib (visualization)
  - seaborn (statistical visualization)
  - psycopg2 (PostgreSQL connection)

### Database
- **PostgreSQL 16**: Relational database with proper normalization

---

## 🏗️ System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      Vote-Easy System                        │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌──────────────┐      ┌──────────────┐    ┌─────────────┐ │
│  │   Frontend   │      │   Backend    │    │  Analytics  │ │
│  │  HTML/CSS/JS │◄────►│ Spring Boot  │◄───┤   Python    │ │
│  │              │      │   REST API   │    │  pandas/    │ │
│  │  - Login     │      │              │    │  matplotlib │ │
│  │  - Register  │      │  - Users     │    │             │ │
│  │  - Dashboard │      │  - Elections │    │ - Reports   │ │
│  │  - Voting    │      │  - Votes     │    │ - Charts    │ │
│  └──────────────┘      └──────┬───────┘    └─────────────┘ │
│                               │                              │
│                               ▼                              │
│                        ┌─────────────┐                       │
│                        │ PostgreSQL  │                       │
│                        │  Database   │                       │
│                        │             │                       │
│                        │ - users     │                       │
│                        │ - elections │                       │
│                        │ - candidates│                       │
│                        │ - votes     │                       │
│                        └─────────────┘                       │
└─────────────────────────────────────────────────────────────┘
```

---

## 📂 Project Structure

```
vote-easy/
│
├── backend/
│   └── spring-boot-app/
│       ├── pom.xml                          # Maven configuration
│       └── src/
│           └── main/
│               ├── java/com/voteeasy/
│               │   ├── VoteEasyApplication.java
│               │   ├── model/               # Entity classes
│               │   │   ├── User.java
│               │   │   ├── Role.java
│               │   │   ├── Election.java
│               │   │   ├── Candidate.java
│               │   │   └── Vote.java
│               │   ├── repository/          # Data access layer
│               │   │   ├── UserRepository.java
│               │   │   ├── ElectionRepository.java
│               │   │   ├── CandidateRepository.java
│               │   │   └── VoteRepository.java
│               │   ├── service/             # Business logic layer
│               │   │   ├── UserService.java
│               │   │   ├── ElectionService.java
│               │   │   ├── CandidateService.java
│               │   │   └── VoteService.java
│               │   ├── controller/          # REST controllers
│               │   │   ├── UserController.java
│               │   │   ├── ElectionController.java
│               │   │   ├── CandidateController.java
│               │   │   └── VoteController.java
│               │   └── dto/                 # Data transfer objects
│               │       ├── UserRegistrationDTO.java
│               │       ├── LoginDTO.java
│               │       └── VoteDTO.java
│               └── resources/
│                   └── application.properties
│
├── frontend/
│   ├── html/
│   │   ├── login.html
│   │   ├── register.html
│   │   ├── admin-dashboard.html
│   │   ├── voter-dashboard.html
│   │   └── vote.html
│   ├── css/
│   │   └── style.css
│   └── js/
│       ├── config.js
│       ├── login.js
│       ├── register.js
│       ├── admin-dashboard.js
│       ├── voter-dashboard.js
│       └── vote.js
│
├── analytics/
│   └── python/
│       ├── requirements.txt                 # Python dependencies
│       ├── analytics.py                     # Main analytics module
│       └── .env.example                     # Environment variables template
│
├── database/
│   └── schema.sql                           # PostgreSQL schema
│
├── README.md                                # This file
└── RUNNING_GUIDE.md                         # Detailed setup guide
```

---

## 🚀 Setup Instructions

### Quick Start

1. **Prerequisites**
   - Java 17 or higher
   - Maven 3.6+
   - PostgreSQL 16
   - Python 3.8+
   - A web browser

2. **Database Setup**
   ```bash
   # Create database
   psql -U postgres
   CREATE DATABASE voteeasy_db;
   \q
   
   # Import schema
   psql -U postgres -d voteeasy_db -f database/schema.sql
   ```

3. **Backend Setup**
   ```bash
   cd backend/spring-boot-app
   mvn clean install
   mvn spring-boot:run
   ```

4. **Frontend Setup**
   ```bash
   cd frontend/html
   # Open login.html in your browser
   # Or use a simple HTTP server:
   python -m http.server 8000
   # Then visit: http://localhost:8000/login.html
   ```

5. **Analytics Setup**
   ```bash
   cd analytics/python
   pip install -r requirements.txt
   python analytics.py
   ```

For detailed OS-specific instructions, see [RUNNING_GUIDE.md](RUNNING_GUIDE.md)

---

## 📡 API Endpoints

### User Management
- `POST /api/users/register` - Register new voter
- `POST /api/users/login` - User login
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users/voters` - Get all voters

### Election Management
- `GET /api/elections` - Get all elections
- `POST /api/elections?adminId={id}` - Create election
- `PUT /api/elections/{id}/activate` - Activate election
- `PUT /api/elections/{id}/deactivate` - Deactivate election
- `DELETE /api/elections/{id}` - Delete election

### Candidate Management
- `GET /api/candidates/election/{electionId}` - Get candidates by election
- `POST /api/candidates?electionId={id}` - Add candidate
- `DELETE /api/candidates/{id}` - Delete candidate

### Voting
- `POST /api/votes` - Cast vote
- `GET /api/votes/check?userId={uid}&electionId={eid}` - Check if voted
- `GET /api/votes/election/{electionId}/results/detailed` - Get results

---

## 📸 Screenshots

### Login Page
_[Placeholder for login page screenshot]_

### Admin Dashboard
_[Placeholder for admin dashboard screenshot]_

### Voter Dashboard
_[Placeholder for voter dashboard screenshot]_

### Voting Interface
_[Placeholder for voting interface screenshot]_

### Results & Analytics
_[Placeholder for results page screenshot]_

---

## 🎓 Academic Project Details

### Project Information
- **Course**: B.Sc Computer Science (Final Year)
- **Project Type**: Major Project / Final Year Project
- **Duration**: [Your semester/year]
- **Institution**: [Your college/university name]

### Learning Objectives Achieved
1. ✅ Full-stack web application development
2. ✅ RESTful API design and implementation
3. ✅ Database design and normalization
4. ✅ Security considerations in voting systems
5. ✅ Data analytics and visualization
6. ✅ Cross-platform development practices

### Key Concepts Demonstrated
- **Backend**: Spring Boot, JPA/Hibernate, RESTful services
- **Frontend**: HTML5, CSS3, JavaScript ES6+, Fetch API
- **Database**: PostgreSQL, SQL, database relationships
- **Analytics**: Python, pandas, matplotlib, data visualization
- **Software Engineering**: MVC architecture, layered design, clean code

### Potential Extensions
- 🔐 Enhanced security with JWT authentication
- 📧 Email notifications
- 🔒 Blockchain integration for vote immutability
- 📱 Mobile app development
- 🌍 Multi-language support
- 📊 Advanced ML-based analytics

---

## 👥 Contributors

- **[Your Name]** - Full Stack Development, Database Design, Analytics
- **[Team Member 2]** - (If applicable)
- **[Team Member 3]** - (If applicable)

---

## 📄 License

This project is developed for academic purposes. 

**Note**: This is an educational project and should not be used in production environments without proper security enhancements including:
- Password hashing (BCrypt)
- JWT authentication
- Rate limiting
- Input sanitization
- HTTPS enforcement
- Audit logging

---

## 🙏 Acknowledgments

- Spring Boot Documentation
- PostgreSQL Documentation
- Mozilla Developer Network (MDN)
- Stack Overflow Community
- [Your Institution] Faculty and Mentors

---

## 📞 Contact

For questions or support:
- **Email**: [your.email@example.com]
- **GitHub**: [your-github-username]
- **Project Repository**: [repository-url]

---

**Made with ❤️ for Computer Science Education**

