# Learning Platform

A comprehensive Learning Management System (LMS) built with Spring Boot and Hibernate, demonstrating advanced ORM concepts including entity relationships, lazy loading, and database operations.

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Local Development](#local-development)
  - [Docker Deployment](#docker-deployment)
- [API Documentation](#api-documentation)
- [Database Schema](#database-schema)
- [Testing](#testing)
- [Project Structure](#project-structure)

## Overview

This project is a full-featured educational platform that allows:
- Teachers to create and manage courses with modules, lessons, assignments, and quizzes
- Students to enroll in courses, submit assignments, and take quizzes
- Administrators to manage users and platform settings

The system demonstrates real-world ORM patterns including One-to-One, One-to-Many, and Many-to-Many relationships with proper lazy loading configuration.

## Features

- **User Management**: Support for Students, Teachers, and Admins with role-based functionality
- **Course Management**: Full CRUD operations for courses, modules, and lessons
- **Enrollment System**: Students can enroll/drop courses with progress tracking
- **Assignments**: Teachers create assignments, students submit solutions, teachers grade
- **Quiz System**: Multiple-choice quizzes with automatic scoring
- **Reviews & Ratings**: Students can review completed courses
- **Certificates**: Automatic certificate generation upon course completion
- **Notifications**: System notifications for users
- **Tags & Categories**: Course organization and filtering

## Technology Stack

| Component        | Technology             |
|------------------|------------------------|
| Language         | Java 21                |
| Framework        | Spring Boot 3.4        |
| ORM              | Hibernate / JPA        |
| Database         | PostgreSQL 16          |
| Build Tool       | Maven                  |
| API Docs         | OpenAPI 3 / Swagger UI |
| Testing          | JUnit 5, Mockito, H2   |
| Containerization | Docker, Docker Compose |

## Architecture

The application follows a layered architecture:

```
┌─────────────────────────────────────────────────────────┐
│                    REST Controllers                      │
│   (19 controllers handling HTTP requests/responses)      │
├─────────────────────────────────────────────────────────┤
│                    Service Layer                         │
│   (20 services with business logic)                      │
├─────────────────────────────────────────────────────────┤
│                   Repository Layer                       │
│   (20 Spring Data JPA repositories)                      │
├─────────────────────────────────────────────────────────┤
│                    Entity Layer                          │
│   (21 JPA entities with relationships)                   │
├─────────────────────────────────────────────────────────┤
│                    PostgreSQL                            │
└─────────────────────────────────────────────────────────┘
```

### Entity Relationships

| Relationship                 | Example                                  |
|------------------------------|------------------------------------------|
| One-to-One                   | User ↔ Profile                           |
| One-to-Many                  | Course → Modules → Lessons               |
| Many-to-Many                 | Course ↔ Tags (via join table)           |
| Many-to-Many with attributes | Student ↔ Course (via Enrollment entity) |

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.9+
- PostgreSQL 16+ (or Docker)
- Docker & Docker Compose (for containerized deployment)

### Local Development

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd orm-final-new
   ```

2. **Start PostgreSQL** (using Docker)
   ```bash
   docker compose up -d postgres
   ```

3. **Configure environment** (optional - defaults work for local dev)
   ```bash
   cp .env.example .env
   # Edit .env if needed
   ```

4. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

5. **Access the application**
   - API Base URL: http://localhost:8080/api
   - Swagger UI: http://localhost:8080/api/swagger-ui.html
   - API Docs: http://localhost:8080/api/api-docs

### Docker Deployment

**Full stack deployment** (PostgreSQL + Application):

```bash
# Build and start all services
docker compose --profile app up -d --build

# View logs
docker compose logs -f app

# Stop all services
docker compose --profile app down
```

**Database only** (for local development):

```bash
docker compose up -d postgres

# Optional: Include pgAdmin for database management
docker compose --profile tools up -d
```

### Environment Variables

| Variable                 | Default                 | Description           |
|--------------------------|-------------------------|-----------------------|
| `SPRING_PROFILES_ACTIVE` | `dev`                   | Active Spring profile |
| `DB_HOST`                | `localhost`             | Database host         |
| `DB_PORT`                | `5432`                  | Database port         |
| `DB_NAME`                | `orm_learning_platform` | Database name         |
| `DB_USER`                | `postgres`              | Database username     |
| `DB_PASSWORD`            | `postgres`              | Database password     |
| `SERVER_PORT`            | `8080`                  | Application port      |

## API Documentation

### Interactive Documentation

Once the application is running, access Swagger UI at:
```
http://localhost:8080/api/swagger-ui.html
```

### Key Endpoints

#### Courses
| Method | Endpoint                    | Description             |
|--------|-----------------------------|-------------------------|
| GET    | `/api/courses`              | List all courses        |
| GET    | `/api/courses/published`    | List published courses  |
| GET    | `/api/courses/{id}`         | Get course by ID        |
| GET    | `/api/courses/{id}/details` | Get course with modules |
| POST   | `/api/courses`              | Create new course       |
| PUT    | `/api/courses/{id}`         | Update course           |
| DELETE | `/api/courses/{id}`         | Delete course           |

#### Enrollments
| Method | Endpoint                         | Description               |
|--------|----------------------------------|---------------------------|
| POST   | `/api/enrollments`               | Enroll student in course  |
| GET    | `/api/enrollments/student/{id}`  | Get student's enrollments |
| GET    | `/api/enrollments/course/{id}`   | Get course enrollments    |
| PUT    | `/api/enrollments/{id}/progress` | Update progress           |
| PUT    | `/api/enrollments/{id}/complete` | Mark as completed         |
| DELETE | `/api/enrollments/{id}`          | Drop enrollment           |

#### Assignments & Submissions
| Method | Endpoint                        | Description             |
|--------|---------------------------------|-------------------------|
| POST   | `/api/assignments`              | Create assignment       |
| GET    | `/api/assignments/lesson/{id}`  | Get lesson assignments  |
| POST   | `/api/submissions`              | Submit assignment       |
| PUT    | `/api/submissions/{id}/grade`   | Grade submission        |
| GET    | `/api/submissions/student/{id}` | Get student submissions |

#### Quizzes
| Method | Endpoint                             | Description             |
|--------|--------------------------------------|-------------------------|
| POST   | `/api/quizzes`                       | Create quiz             |
| GET    | `/api/quizzes/{id}`                  | Get quiz with questions |
| POST   | `/api/quiz-submissions`              | Submit quiz answers     |
| GET    | `/api/quiz-submissions/student/{id}` | Get student results     |

#### Users
| Method | Endpoint        | Description       |
|--------|-----------------|-------------------|
| GET    | `/api/students` | List all students |
| GET    | `/api/teachers` | List all teachers |
| POST   | `/api/students` | Create student    |
| POST   | `/api/teachers` | Create teacher    |

## Database Schema

### Core Entities (21 total)

**Users & Profiles:**
- `User` (base class with inheritance)
- `Student`, `Teacher`, `Admin` (subtypes)
- `Profile` (1:1 with User)

**Course Structure:**
- `Category` → `Course` → `Module` → `Lesson`
- `Tag` ↔ `Course` (M:M)

**Learning Activities:**
- `Assignment` → `Submission`
- `Quiz` → `Question` → `AnswerOption`
- `QuizSubmission`

**Enrollment & Progress:**
- `Enrollment` (Student ↔ Course with status/progress)
- `Certificate`
- `CourseReview`
- `Notification`

### ER Diagram (Simplified)

```
User ─────────────── Profile
  │
  ├── Student ────── Enrollment ────── Course ────── Category
  │                      │               │
  │                      │               ├── Module ── Lesson ── Assignment
  │                      │               │               │
  │                      │               ├── Tag        └── Submission
  │                      │               │
  │                      │               └── Quiz ── Question ── AnswerOption
  │                      │                     │
  ├── Teacher            │                     └── QuizSubmission
  │                      │
  └── Admin              ├── CourseReview
                         ├── Certificate
                         └── Notification
```

## Testing

### Run All Tests

```bash
mvn test
```

### Test Categories

| Category          | Description                       | Count |
|-------------------|-----------------------------------|-------|
| Repository Tests  | Data access layer tests with H2   | 43    |
| Service Tests     | Business logic with Mockito mocks | 44    |
| Integration Tests | Full stack with test containers   | 28    |

### Test Configuration

- **H2 Profile** (`application-test.yml`): In-memory database for fast unit tests
- **Testcontainers**: PostgreSQL container for integration tests

### Run Specific Test Categories

```bash
# Repository tests only
mvn test -Dtest="*RepositoryTest"

# Service tests only
mvn test -Dtest="*ServiceTest"

# Integration tests only
mvn test -Dtest="*IntegrationTest"
```

## Project Structure

```
src/
├── main/
│   ├── java/mephi/ormfinalnew/
│   │   ├── config/           # Configuration classes
│   │   │   ├── DataInitializer.java
│   │   │   └── OpenApiConfig.java
│   │   ├── controller/       # REST controllers (19)
│   │   ├── dto/
│   │   │   ├── request/      # Request DTOs
│   │   │   └── response/     # Response DTOs
│   │   ├── entity/           # JPA entities (21)
│   │   │   └── enums/        # Enum types
│   │   ├── exception/        # Custom exceptions
│   │   ├── repository/       # Spring Data repositories (20)
│   │   └── service/          # Business logic services (20)
│   └── resources/
│       ├── application.yml       # Main config
│       ├── application-dev.yml   # Dev profile
│       └── data.sql              # Demo data
├── test/
│   ├── java/mephi/ormfinalnew/
│   │   ├── repository/       # Repository tests
│   │   ├── service/          # Service unit tests
│   │   └── integration/      # Integration tests
│   └── resources/
│       └── application-test.yml  # Test config
├── docker/
│   └── init-scripts/         # DB initialization
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## Demo Data

The application comes with pre-populated demo data (`data.sql`) including:
- 5 Categories (Programming, Database, DevOps, Web Development, Data Science)
- 10 Tags (Java, Spring, Hibernate, etc.)
- Sample teachers and students
- Demo courses with modules, lessons, and assignments

To load demo data, run with the `init-data` profile:
```bash
mvn spring-boot:run -Dspring.profiles.active=dev,init-data
```

## License

MIT License - See LICENSE file for details.
