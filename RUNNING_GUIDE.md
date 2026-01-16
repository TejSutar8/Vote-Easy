# 🚀 Vote-Easy: Complete Running Guide

This guide provides **step-by-step instructions** for setting up and running the Vote-Easy application on **Windows, macOS, and Linux**.

---

## 📋 Table of Contents

1. [Prerequisites](#prerequisites)
2. [Database Setup](#database-setup)
3. [Backend Setup](#backend-setup)
4. [Frontend Setup](#frontend-setup)
5. [Analytics Setup](#analytics-setup)
6. [Testing the Application](#testing-the-application)
7. [Troubleshooting](#troubleshooting)

---

## 1. Prerequisites

### 📦 Required Software

| Software | Version | Purpose |
|----------|---------|---------|
| Java JDK | 17+ | Backend runtime |
| Maven | 3.6+ | Build tool |
| PostgreSQL | 16+ | Database |
| Python | 3.8+ | Analytics |
| Git | Latest | Version control |
| Web Browser | Modern | Frontend access |

---

### Installation Guides by OS

#### 🪟 Windows

**1. Install Java JDK 17**
```powershell
# Download from Oracle or use Chocolatey
choco install openjdk17

# Verify installation
java -version
```

**2. Install Maven**
```powershell
# Using Chocolatey
choco install maven

# Verify installation
mvn -version
```

**3. Install PostgreSQL**
```powershell
# Download from https://www.postgresql.org/download/windows/
# Or use Chocolatey
choco install postgresql

# During installation, remember the password you set for 'postgres' user
```

**4. Install Python**
```powershell
# Download from https://www.python.org/downloads/
# Or use Chocolatey
choco install python

# Verify installation
python --version
pip --version
```

**5. Install Git**
```powershell
# Download from https://git-scm.com/download/win
# Or use Chocolatey
choco install git
```

---

#### 🍎 macOS

**1. Install Java JDK 17**
```bash
# Using Homebrew
brew install openjdk@17

# Add to PATH
echo 'export PATH="/usr/local/opt/openjdk@17/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc

# Verify installation
java -version
```

**2. Install Maven**
```bash
# Using Homebrew
brew install maven

# Verify installation
mvn -version
```

**3. Install PostgreSQL**
```bash
# Using Homebrew
brew install postgresql@16

# Start PostgreSQL service
brew services start postgresql@16

# Create postgres user if needed
createuser -s postgres
```

**4. Install Python**
```bash
# Python 3 usually comes pre-installed on macOS
# Check version
python3 --version

# Install pip if not available
curl https://bootstrap.pypa.io/get-pip.py -o get-pip.py
python3 get-pip.py
```

**5. Install Git**
```bash
# Usually pre-installed, or use Homebrew
brew install git
```

---

#### 🐧 Linux (Ubuntu/Debian)

**1. Install Java JDK 17**
```bash
# Update package list
sudo apt update

# Install OpenJDK 17
sudo apt install openjdk-17-jdk -y

# Verify installation
java -version
```

**2. Install Maven**
```bash
# Install Maven
sudo apt install maven -y

# Verify installation
mvn -version
```

**3. Install PostgreSQL**
```bash
# Install PostgreSQL
sudo apt install postgresql postgresql-contrib -y

# Start PostgreSQL service
sudo systemctl start postgresql
sudo systemctl enable postgresql

# Switch to postgres user
sudo -i -u postgres
psql
# Set password for postgres user
\password postgres
# Enter your password when prompted
\q
exit
```

**4. Install Python**
```bash
# Python 3 is usually pre-installed
python3 --version

# Install pip
sudo apt install python3-pip -y

# Install venv
sudo apt install python3-venv -y
```

**5. Install Git**
```bash
sudo apt install git -y
```

---

## 2. Database Setup

### Step 1: Create Database

#### Windows (PowerShell)
```powershell
# Open psql command line
psql -U postgres

# In psql prompt:
CREATE DATABASE voteeasy_db;
\q
```

#### macOS / Linux (Terminal)
```bash
# Access PostgreSQL
psql -U postgres

# In psql prompt:
CREATE DATABASE voteeasy_db;
\q
```

### Step 2: Import Schema

#### Windows
```powershell
# Navigate to project directory
cd D:\Tej\Vote-Easy

# Import schema
psql -U postgres -d voteeasy_db -f database\schema.sql
```

#### macOS / Linux
```bash
# Navigate to project directory
cd /path/to/Vote-Easy

# Import schema
psql -U postgres -d voteeasy_db -f database/schema.sql
```

### Step 3: Verify Database

```sql
# Connect to database
psql -U postgres -d voteeasy_db

# List tables
\dt

# You should see:
# - roles
# - users
# - elections
# - candidates
# - votes

# Check sample data
SELECT * FROM users;

# Exit
\q
```

---

## 3. Backend Setup

### Step 1: Configure Database Connection

#### Option A: Using Environment Variables (Recommended)

**Windows (PowerShell)**
```powershell
# Set environment variables
$env:DATABASE_URL="jdbc:postgresql://localhost:5432/voteeasy_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_postgres_password"
```

**macOS / Linux (Terminal)**
```bash
# Set environment variables
export DATABASE_URL="jdbc:postgresql://localhost:5432/voteeasy_db"
export DB_USERNAME="postgres"
export DB_PASSWORD="your_postgres_password"
```

#### Option B: Edit application.properties

Edit `backend/spring-boot-app/src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/voteeasy_db
spring.datasource.username=postgres
spring.datasource.password=your_postgres_password
```

### Step 2: Build and Run Backend

#### Windows
```powershell
# Navigate to backend directory
cd D:\Tej\Vote-Easy\backend\spring-boot-app

# Clean and build project
mvn clean install

# Run the application
mvn spring-boot:run
```

#### macOS / Linux
```bash
# Navigate to backend directory
cd /path/to/Vote-Easy/backend/spring-boot-app

# Clean and build project
mvn clean install

# Run the application
mvn spring-boot:run
```

### Step 3: Verify Backend

Open your browser and navigate to:
- `http://localhost:8080/api/elections`

You should see JSON data (empty array `[]` if no elections exist, or sample data).

**Backend is now running on:** `http://localhost:8080/api`

⚠️ **Keep this terminal window open!** The backend must keep running.

---

## 4. Frontend Setup

The frontend is pure HTML/CSS/JavaScript and doesn't require a build process.

### Option A: Using Live Server (Recommended)

#### Method 1: Python HTTP Server

**Windows (PowerShell)**
```powershell
# Navigate to frontend directory
cd D:\Tej\Vote-Easy\frontend\html

# Start HTTP server on port 8000
python -m http.server 8000
```

**macOS / Linux (Terminal)**
```bash
# Navigate to frontend directory
cd /path/to/Vote-Easy/frontend/html

# Start HTTP server on port 8000
python3 -m http.server 8000
```

Open browser and visit: `http://localhost:8000/login.html`

#### Method 2: VS Code Live Server Extension

1. Open VS Code
2. Install "Live Server" extension
3. Right-click on `frontend/html/login.html`
4. Select "Open with Live Server"

#### Method 3: Node.js http-server (if you have Node.js)

```bash
# Install http-server globally
npm install -g http-server

# Navigate to frontend directory
cd frontend/html

# Start server
http-server -p 8000
```

### Option B: Direct File Access

Simply open `frontend/html/login.html` in your browser.

⚠️ **Note**: Some features might not work with `file://` protocol due to CORS restrictions. Using a local server is recommended.

---

## 5. Analytics Setup

### Step 1: Install Python Dependencies

#### Windows
```powershell
# Navigate to analytics directory
cd D:\Tej\Vote-Easy\analytics\python

# Create virtual environment (optional but recommended)
python -m venv venv

# Activate virtual environment
.\venv\Scripts\Activate.ps1

# Install dependencies
pip install -r requirements.txt
```

#### macOS / Linux
```bash
# Navigate to analytics directory
cd /path/to/Vote-Easy/analytics/python

# Create virtual environment (optional but recommended)
python3 -m venv venv

# Activate virtual environment
source venv/bin/activate

# Install dependencies
pip install -r requirements.txt
```

### Step 2: Configure Database Connection

Copy the example environment file:
```bash
cp .env.example .env
```

Edit `.env` file:
```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=voteeasy_db
DB_USER=postgres
DB_PASSWORD=your_postgres_password
```

### Step 3: Run Analytics

```bash
# Make sure virtual environment is activated
# Run analytics module
python analytics.py
```

The script will:
1. Connect to the database
2. Show available elections
3. Ask you to select an election ID
4. Generate comprehensive reports and visualizations
5. Save outputs to `analytics_output/` directory

---

## 6. Testing the Application

### Step-by-Step Testing Guide

#### 1. **Access the Application**
   - Open browser: `http://localhost:8000/login.html`

#### 2. **Test Admin Login**
   ```
   Username: admin
   Password: admin123
   ```
   
   **What to test:**
   - ✅ Create a new election
   - ✅ Add candidates to the election
   - ✅ Activate the election
   - ✅ View all elections
   - ✅ Access results tab

#### 3. **Test Voter Registration**
   - Click "Register as Voter"
   - Fill in the form:
     - Full Name: Test User
     - Username: testvoter
     - Email: test@example.com
     - Password: password123
   - Submit and verify success

#### 4. **Test Voter Login**
   ```
   Username: testvoter (or john_doe for sample data)
   Password: password123
   ```
   
   **What to test:**
   - ✅ View active elections
   - ✅ Click "Vote Now" on an active election
   - ✅ Select a candidate
   - ✅ Confirm vote
   - ✅ Verify vote recorded
   - ✅ Check that you cannot vote again
   - ✅ View voting history

#### 5. **Test Results & Analytics**
   - Login as admin
   - Go to "Results" tab
   - Select a completed election
   - Verify results display correctly
   - Run Python analytics script
   - Check generated reports and charts

---

## 7. Troubleshooting

### Common Issues and Solutions

#### ❌ Backend won't start

**Issue**: Port 8080 already in use
```
Solution:
1. Check if another application is using port 8080
2. Change port in application.properties:
   server.port=8081
3. Update frontend config.js API_BASE_URL accordingly
```

**Issue**: Database connection failed
```
Solution:
1. Verify PostgreSQL is running:
   - Windows: Check Services
   - macOS/Linux: sudo systemctl status postgresql
2. Check credentials in application.properties
3. Verify database exists: psql -U postgres -l
```

---

#### ❌ Frontend can't connect to backend

**Issue**: CORS errors or network errors
```
Solution:
1. Verify backend is running (check terminal)
2. Test backend directly: http://localhost:8080/api/elections
3. Check API_BASE_URL in frontend/js/config.js
4. Ensure you're using HTTP server, not file:// protocol
```

---

#### ❌ Analytics module errors

**Issue**: psycopg2 installation failed
```
Windows Solution:
pip install psycopg2-binary

macOS Solution:
brew install postgresql
pip install psycopg2-binary

Linux Solution:
sudo apt-get install python3-dev libpq-dev
pip install psycopg2
```

**Issue**: Database connection error in analytics
```
Solution:
1. Check .env file exists and has correct credentials
2. Verify PostgreSQL is accessible
3. Test connection: psql -U postgres -d voteeasy_db
```

---

#### ❌ Maven build errors

**Issue**: Java version mismatch
```
Solution:
1. Check Java version: java -version
2. Ensure Java 17 or higher is installed
3. Update JAVA_HOME environment variable
```

**Issue**: Dependencies download failed
```
Solution:
1. Check internet connection
2. Clear Maven cache:
   mvn dependency:purge-local-repository
3. Rebuild: mvn clean install
```

---

### Platform-Specific Issues

#### Windows

**PowerShell Execution Policy**
```powershell
# If scripts are blocked:
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
```

**Path Issues**
```powershell
# Always use absolute paths or navigate to correct directory
cd D:\Tej\Vote-Easy
```

---

#### macOS

**Homebrew Issues**
```bash
# Update Homebrew
brew update
brew upgrade
```

**Permission Denied**
```bash
# Use sudo for system-wide installations
sudo <command>
```

---

#### Linux

**Permission Issues**
```bash
# PostgreSQL access
sudo -u postgres psql

# File permissions
chmod +x script_name.sh
```

---

## 🎯 Quick Reference Commands

### Start Everything (After Initial Setup)

#### Terminal 1: Backend
```bash
cd backend/spring-boot-app
mvn spring-boot:run
```

#### Terminal 2: Frontend
```bash
cd frontend/html
python -m http.server 8000
```

#### Terminal 3: Analytics (When Needed)
```bash
cd analytics/python
source venv/bin/activate  # macOS/Linux
# OR
.\venv\Scripts\Activate.ps1  # Windows
python analytics.py
```

---

## 📞 Getting Help

If you encounter issues:

1. **Check the error message carefully**
2. **Verify all prerequisites are installed**
3. **Ensure all services are running**
4. **Check firewall/antivirus settings**
5. **Review application logs**

---

## ✅ Success Checklist

Before your project demo/viva:

- [ ] Database schema imported successfully
- [ ] Backend starts without errors
- [ ] Can access backend API endpoints
- [ ] Frontend loads in browser
- [ ] Can login as admin
- [ ] Can create elections
- [ ] Can add candidates
- [ ] Can register as voter
- [ ] Can cast votes
- [ ] Can view results
- [ ] Analytics script runs successfully
- [ ] Reports and charts generate correctly

---

**🎉 Congratulations! Your Vote-Easy application is now ready to use!**

---

## 📚 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Python Pandas](https://pandas.pydata.org/docs/)
- [Matplotlib Documentation](https://matplotlib.org/stable/contents.html)

---

**Made for B.Sc Computer Science Students** 🎓
