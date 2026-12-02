# Mentor Management System - Microservices

## Architecture
- **Eureka Server** (8761) - Service Discovery
- **API Gateway** (8080) - Single entry point
- **User Service** (8081) - Authentication & User Management
- **Student Service** (8082) - Student operations (Sakshi Pawar)
- **Session Service** (8083) - Session management (Rucha)
- **Mentor Service** (8084) - Mentor operations (Srushti)
- **Feedback Service** (8085) - Feedback management (Dnyaneshwari)
- **Rating Service** (8086) - Rating system (Sakshi Verma)
- **Session Notes Service** (8087) - Session notes (Anshu)
- **Admin Service** (8088) - Admin operations

## Setup Instructions

### 1. Database Setup
Create MySQL databases:
```sql
CREATE DATABASE user_db;
CREATE DATABASE student_db;
CREATE DATABASE mentor_db;
CREATE DATABASE session_db;
CREATE DATABASE feedback_db;
CREATE DATABASE rating_db;
CREATE DATABASE session_notes_db;
CREATE DATABASE admin_db;
```

### 2. Start Services (in order)
1. Start Eureka Server: `mvn spring-boot:run` in eureka-server/
2. Start API Gateway: `mvn spring-boot:run` in api-gateway/
3. Start all other services in any order

### 3. Access Points
- Eureka Dashboard: http://localhost:8761
- API Gateway: http://localhost:8080
- All APIs accessible through Gateway at http://localhost:8080/api/

## API Endpoints

### User Service
- POST /api/users/register - Register user
- POST /api/users/login - Login
- GET /api/users/{id} - Get user

### Student Service  
- POST /api/students/register - Register student
- GET /api/students - Get all students

### Session Service
- POST /api/sessions/schedule - Schedule session
- GET /api/sessions/student/{id} - Get student sessions
- GET /api/sessions/mentor/{id} - Get mentor sessions

### Feedback Service
- POST /api/feedback/{sessionId} - Add feedback
- GET /api/feedback/session/{sessionId} - Get session feedback

## Team Responsibilities
- **Rucha**: Session Service
- **Srushti**: Mentor Service  
- **Dnyaneshwari**: Feedback Service
- **Sakshi Pawar**: Student Service
- **Anshu**: Session Notes Service
- **Sakshi Verma**: Rating Service & Admin Service