# Mentor Management System

A production-grade **microservices-based backend application** built with Java 17 and Spring Boot 3.1, designed to connect students with mentors for structured learning sessions. The system handles user management, session booking, feedback, ratings, notifications, and report generation across 10 independently deployable services.

> Built as a portfolio project to demonstrate real-world backend engineering skills including microservices architecture, REST API design, JWT security, inter-service communication, fault tolerance, and CI/CD.

---

## Architecture Overview

```
                        ┌─────────────────┐
                        │   API Gateway   │  :8090
                        │ (Spring Cloud)  │
                        └────────┬────────┘
                                 │ routes all /api/** requests
                                 │
          ┌──────────────────────┼──────────────────────┐
          │                      │                      │
   ┌──────▼──────┐       ┌───────▼───────┐      ┌───────▼──────┐
   │ user-service│       │student-service│      │mentor-service│
   │   :8081     │       │    :8082      │      │    :8084     │
   └─────────────┘       └───────────────┘      └──────────────┘
          │                      │                      │
   ┌──────▼──────┐       ┌───────▼──────┐      ┌───────▼──────┐
   │session-svc  │       │feedback-svc  │      │ rating-svc   │
   │   :8083     │       │    :8085     │      │    :8086     │
   └─────────────┘       └──────────────┘      └──────────────┘
          │                      │                      │
   ┌──────▼──────┐       ┌───────▼──────┐      ┌───────▼──────┐
   │session-notes│       │ admin-svc    │      │ report-svc   │
   │   :8087     │       │    :8088     │      │    :8089     │
   └─────────────┘       └──────────────┘      └──────────────┘
                                 │
                        ┌────────▼────────┐
                        │notification-svc │  :8091
                        └─────────────────┘

          All services register with Eureka Server :8761
```

---

## Tech Stack

| Category | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.1.5 |
| Microservices | Spring Cloud 2022.0.4 |
| Service Discovery | Netflix Eureka |
| API Gateway | Spring Cloud Gateway |
| Inter-service Communication | OpenFeign |
| Security | Spring Security 6 + JWT (jjwt 0.11.5) |
| Database | MySQL 8.3 |
| ORM | Spring Data JPA + Hibernate 6 |
| Fault Tolerance | Resilience4j (Circuit Breaker, Retry, Rate Limiter) |
| Report Generation | Apache POI (Excel .xlsx) |
| AI Feature | AWS Bedrock (Interview Prep) |
| Email | Spring Mail + Gmail SMTP |
| API Documentation | Springdoc OpenAPI + Swagger UI |
| Build Tool | Maven 3.9 |
| Testing | JUnit 5 + Mockito |
| Containerization | Docker + Docker Compose |
| CI/CD | Jenkins + GitHub Actions |
| Deployment | Kubernetes (K8s manifests included) |

---

## Microservices

| Service | Port | Database | Responsibility |
|---|---|---|---|
| eureka-server | 8761 | — | Service registry and discovery |
| api-gateway | 8090 | — | Centralized routing, CORS, load balancing |
| user-service | 8081 | user_db | Authentication, JWT generation, user CRUD, in-app notifications |
| student-service | 8082 | student_db | Student profiles, AI-powered interview prep via AWS Bedrock |
| mentor-service | 8084 | mentor_db | Mentor profiles, expertise management |
| session-service | 8083 | session_db | Session creation, booking lifecycle (OPEN→BOOKED→SCHEDULED→COMPLETED) |
| session-notes-service | 8087 | session_notes_db | Session notes created by mentors |
| feedback-service | 8085 | feedback_db | Student feedback on completed sessions |
| rating-service | 8086 | rating_db | Star ratings (1–5) with duplicate prevention |
| admin-service | 8088 | — | Admin dashboard, aggregated stats via Feign |
| report-service | 8089 | — | Excel report generation per mentor per month |
| notification-service | 8091 | — | Email notifications via Gmail SMTP |

---

## Key Features

### User Management
- Role-based registration for STUDENT, MENTOR, and ADMIN
- JWT-based stateless authentication with BCrypt password encoding
- Auto-creation of Student/Mentor profile on user registration
- In-app notification system stored in user_db

### Session Lifecycle
- Mentors create sessions with subject, time, and meeting link
- Students browse and book available sessions
- Full status flow: `OPEN` → `BOOKED` → `SCHEDULED` → `COMPLETED` / `CANCELLED` / `MISSED`
- Email notifications sent at every status change

### Feedback & Ratings
- Students can submit feedback and star ratings only on COMPLETED sessions
- Duplicate submission prevention at repository level
- Average rating calculation per mentor

### Admin Dashboard
- Aggregated student and mentor counts via Feign clients
- View all feedback and ratings across the platform
- Generate downloadable Excel reports per mentor per month

### AI Interview Prep
- Students can access AI-powered interview preparation via AWS Bedrock integration in student-service

### Fault Tolerance
- Resilience4j Circuit Breaker on all inter-service Feign calls
- Retry with configurable attempts and wait duration
- Rate Limiter to protect high-traffic endpoints

---

## API Endpoints Summary

### User Service — `/api/users`
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users/register` | Register new user |
| POST | `/api/users/login` | Authenticate and get JWT |
| GET | `/api/users/{id}` | Get user by ID |
| DELETE | `/api/users/{id}` | Delete user |
| GET | `/api/users/role/{role}` | Get users by role |

### Student Service — `/api/students`
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/students` | Get all students |
| GET | `/api/students/{id}` | Get student by ID |
| PUT | `/api/students/{id}` | Update student profile |
| DELETE | `/api/students/{id}` | Delete student |
| POST | `/api/students/interview-prep` | AI interview prep (AWS Bedrock) |

### Session Service — `/api/sessions`
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/sessions` | Create session (Mentor) |
| GET | `/api/sessions` | Get all sessions |
| POST | `/api/sessions/{id}/book` | Book a session (Student) |
| PUT | `/api/sessions/{id}/confirm` | Confirm booking (Mentor) |
| PUT | `/api/sessions/{id}/complete` | Mark as completed |
| PUT | `/api/sessions/{id}/cancel` | Cancel session |
| GET | `/api/sessions/{id}/bookings` | Get session bookings |

### Admin Service — `/api/admin`
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/admin/students/count` | Total students count |
| GET | `/api/admin/mentors/count` | Total mentors count |
| GET | `/api/admin/feedback` | All feedback |
| GET | `/api/admin/ratings` | All ratings |
| GET | `/api/admin/reports/mentor/{id}` | Download Excel report |
| GET | `/api/admin/health` | Health check all services |

---

## Project Structure

```
mentor-management-system/
├── eureka-server/
├── api-gateway/
├── user-service/
│   ├── controller/        # UserController, NotificationController
│   ├── entity/            # User, Notification
│   ├── repository/        # UserRepository, NotificationRepository
│   ├── service/           # UserService
│   ├── filter/            # JwtAuthenticationFilter
│   ├── config/            # SecurityConfig, SwaggerConfig
│   └── util/              # JwtUtil
├── student-service/
├── mentor-service/
├── session-service/
├── session-notes-service/
├── feedback-service/
├── rating-service/
├── admin-service/
├── report-service/
├── notification-service/
├── ui/                    # Frontend (HTML/CSS/JS)
├── k8s/                   # Kubernetes manifests
├── .github/workflows/     # GitHub Actions CI pipeline
├── docker-compose.yml
├── Jenkinsfile
└── database-setup.sql
```

---

## Getting Started

### Prerequisites
- Java 17+
- MySQL 8.0+
- Maven 3.9+

### Step 1: Set Up Databases
Run in MySQL Workbench or MySQL CLI:
```sql
CREATE DATABASE IF NOT EXISTS user_db;
CREATE DATABASE IF NOT EXISTS student_db;
CREATE DATABASE IF NOT EXISTS mentor_db;
CREATE DATABASE IF NOT EXISTS session_db;
CREATE DATABASE IF NOT EXISTS feedback_db;
CREATE DATABASE IF NOT EXISTS rating_db;
CREATE DATABASE IF NOT EXISTS session_notes_db;
```

### Step 2: Configure Environment Variables
```cmd
set DB_PASSWORD=your_mysql_password
set DB_USERNAME=root
set AWS_ACCESS_KEY_ID=your_aws_key
set AWS_SECRET_ACCESS_KEY=your_aws_secret
set MAIL_PASSWORD=your_gmail_app_password
```

### Step 3: Run the Application
```cmd
start-app.bat
```
This script rebuilds all JARs and starts all 12 services in the correct order.

### Step 4: Access the Application
| Service | URL |
|---|---|
| UI Login Page | Open `ui/index.html` in browser |
| Eureka Dashboard | http://localhost:8761 |
| API Gateway | http://localhost:8090 |
| Swagger UI (any service) | http://localhost:{port}/swagger-ui/index.html |

Default admin credentials:
- Username: `admin`
- Password: `admin123`

---

## Swagger UI Links

| Service | Swagger URL |
|---|---|
| User Service | http://localhost:8081/swagger-ui/index.html |
| Student Service | http://localhost:8082/swagger-ui/index.html |
| Session Service | http://localhost:8083/swagger-ui/index.html |
| Mentor Service | http://localhost:8084/swagger-ui/index.html |
| Feedback Service | http://localhost:8085/swagger-ui/index.html |
| Rating Service | http://localhost:8086/swagger-ui/index.html |
| Session Notes | http://localhost:8087/swagger-ui/index.html |
| Admin Service | http://localhost:8088/swagger-ui/index.html |
| Report Service | http://localhost:8089/swagger-ui/index.html |

---

## Security Implementation

- All endpoints protected with JWT Bearer token authentication
- Tokens validated in `JwtAuthenticationFilter` in every service
- Role-based access: `ADMIN`, `MENTOR`, `STUDENT`
- BCrypt password encoding with strength factor 10
- JWT propagated across Feign client calls via request interceptor
- Passwords and secrets externalized to environment variables — no hardcoded credentials

---

## Testing

Unit tests written with JUnit 5 and Mockito covering service layer logic:

| Service | Test Class | Tests |
|---|---|---|
| user-service | UserServiceTest | 9 tests |
| student-service | StudentServiceTest | 6 tests |
| mentor-service | MentorServiceTest | 9 tests |
| feedback-service | FeedbackServiceTest | 7 tests |
| rating-service | RatingServiceTest | 9 tests |

Run all tests:
```cmd
mvn test
```

---

## CI/CD Pipeline

### GitHub Actions
Automatically triggers on every push to `main` or `develop`:
- Builds all 12 services
- Runs all unit tests
- Uploads test reports as artifacts

### Jenkins
`Jenkinsfile` included for Jenkins-based pipeline with:
- Maven build
- Docker image creation
- Push to Docker registry

---

## Docker Support

Build and run with Docker Compose:
```cmd
docker-compose up --build
```

Kubernetes manifests available in `k8s/` folder for each service.

---

## Environment Variables Reference

| Variable | Used By | Description |
|---|---|---|
| `DB_PASSWORD` | All DB services | MySQL root password |
| `DB_USERNAME` | All DB services | MySQL username (default: root) |
| `DB_URL` | All DB services | Full JDBC URL (optional override) |
| `AWS_ACCESS_KEY_ID` | student-service | AWS credentials for Bedrock |
| `AWS_SECRET_ACCESS_KEY` | student-service | AWS secret key |
| `AWS_REGION` | student-service | AWS region (default: us-east-1) |
| `MAIL_USERNAME` | notification-service | Gmail address for sending emails |
| `MAIL_PASSWORD` | notification-service | Gmail App Password |

See `.env.example` for a template.

---

## Author

**Sakshi Pawar**
- GitHub: [@SakshiPawar010](https://github.com/SakshiPawar010)
- Project: [mentor-management-system](https://github.com/SakshiPawar010/mentor-management-system)
