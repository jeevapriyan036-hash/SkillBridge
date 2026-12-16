# SkillBridge — Student Skill Gap Analyzer & Career Roadmap

A full-stack university-level web application that helps students choose a target tech career role, assess their current skills, analyze exact skill gaps with visual scorecards, and track a personalized learning roadmap.

## Tech Stack

- **Frontend:** React 18 (Vite), JavaScript, CSS3, React Router v6, Axios, Recharts
- **Backend:** Java 17+, Spring Boot 3.4.3, Maven, Spring Data JPA, Spring Security, JWT (JJWT 0.12.6), BCrypt
- **Database:** MySQL 8+ (plus an optional `dev` profile using file-backed H2 in MySQL compatibility mode)

## Core Features

1. **Authentication & Data Isolation**
   - Register, log in, and log out with unique email addresses.
   - Passwords hashed with BCrypt; private endpoints protected via stateless JWT Bearer tokens.
   - All student profile, skill assessment, gap analysis, and roadmap progress endpoints are strictly scoped to the authenticated student.
2. **Student Profile**
   - Manage name, college, degree, year of study, technical interests, and target career role.
3. **Seeded Career Roles (6 Tracks)**
   - **Java Developer:** Java, OOP, SQL, Spring Boot, REST APIs, Git
   - **Python Developer:** Python, OOP, SQL, Flask or Django, REST APIs, Git
   - **Frontend Developer:** HTML, CSS, JavaScript, React, Responsive Design, Git
   - **Full Stack Developer:** HTML, CSS, JavaScript, React, Java, Spring Boot, SQL, Git
   - **Data Analyst:** Excel, SQL, Python, Statistics, Data Visualization
   - **AI/ML Engineer:** Python, Mathematics, Statistics, Machine Learning, Deep Learning, SQL, Git
4. **Skill Assessment**
   - Add, update, and remove skills from the predefined catalog (duplicate skills prevented at both API and database levels).
   - Levels: `Beginner (1)`, `Intermediate (2)`, `Advanced (3)`.
5. **Skill Gap Analysis & Visualizations**
   - Level values: `Missing = 0`, `Beginner = 1`, `Intermediate = 2`, `Advanced = 3`.
   - Per-skill score: $\min(\text{current}, \text{required}) / \text{required} \times 100\%$.
   - Overall Role Readiness % across your target role, plus a 6-role comparison bar chart and skill radar chart.
6. **Personalized Learning Roadmap**
   - Automatically prioritizes missing core foundations (Phase 1) and level-up milestones (Phase 2).
   - Track milestone status (`Not Started`, `In Progress`, `Completed`), estimated hours, and personal notes.

## Project Structure

```text
SkillBridge/
├── backend/       # Spring Boot REST API, JPA entities, JWT security, integration tests
├── frontend/      # React + Vite SPA, Recharts visualizations, CSS3 design system
└── database/      # MySQL reference schema.sql
```

## Running Locally

### 1. Backend (Spring Boot)

**Option A — MySQL (Default):**
Ensure MySQL is running on `localhost:3306` and optionally set environment variables:
- `DB_URL` (default: `jdbc:mysql://localhost:3306/skillbridge?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
- `DB_USERNAME` (default: `root`)
- `DB_PASSWORD` (default: empty)

```powershell
cd backend
mvn spring-boot:run
```

**Option B — Standalone Local Dev (No MySQL required):**
```powershell
cd backend
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Backend runs on `http://localhost:8080`. Roles, skills, and learning steps are seeded automatically on first startup.

### 2. Frontend (React + Vite)

```powershell
cd frontend
npm install
npm run dev
```

Frontend runs on `http://localhost:5173` and proxies `/api/*` requests to `http://localhost:8080`.

### 3. Running Backend Tests

```powershell
cd backend
mvn test
```

## Main API Endpoints

| Method | Endpoint | Auth | Purpose |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Public | Register student & issue JWT |
| `POST` | `/api/auth/login` | Public | Authenticate & issue JWT |
| `GET` | `/api/auth/me` | JWT | Current student summary |
| `GET/PUT` | `/api/profile` | JWT | View / update student profile |
| `GET` | `/api/roles` | Public | List seeded career roles |
| `GET` | `/api/skills` | Public | List predefined skills |
| `GET/POST/PUT/DELETE` | `/api/student-skills` | JWT | CRUD student skill assessments |
| `GET` | `/api/gap-analysis` | JWT | Skill gap scorecard (`?roleId=`) |
| `GET` | `/api/gap-analysis/overview` | JWT | Readiness across all 6 roles |
| `GET` | `/api/roadmap` | JWT | Personalized learning roadmap |
| `PATCH` | `/api/roadmap/steps/{id}/status` | JWT | Update milestone status & notes |
