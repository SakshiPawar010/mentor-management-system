# Mentor Management System - Complete Documentation

## Project Overview
A comprehensive microservices-based Mentor Management System built with Spring Boot, implementing industry-standard patterns and best practices.

## Architecture

### Technology Stack
- **Backend Framework**: Spring Boot 3.1.5
- **Language**: Java 17
- **Database**: MySQL 8.0
- **Service Discovery**: Netflix Eureka
- **API Gateway**: Spring Cloud Gateway
- **Security**: Spring Security with JWT
- **API Documentation**: Swagger/OpenAPI 3.0
- **Testing**: JUnit 5 + Mockito
- **Logging**: SLF4J with Logback
- **Build Tool**: Maven

### Microservices Architecture (10 Services)

1. **Eureka Server** (Port 8761)
   - Service registry and discovery
   - Monitors all microservices health

2. **API Gateway** (Port 8080)
   - Single entry point for all APIs
   - Load balancing and routing
   - Centralized security

3. **User Service** (Port 8081)
   - User authentication and authorization
   - JWT token generation
   - Role-based access control (STUDENT, MENTOR, ADMIN)

4. **Student Service** (Port 8082)
   - Student profile management
   - Course enrollment tracking

5. **Mentor Service** (Port 8084)
   - Mentor profile management
   - Expertise and experience tracking

6. **Session Service** (Port 8083)
   - Session scheduling and management
   - Meeting link generation
   - Session status tracking (SCHEDULED, COMPLETED, CANCELLED)

7. **Feedback Service** (Port 8085)
   - Post-session feedback collection
   - Student feedback management

8. **Rating Service** (Port 8086)
   - Session rating system (1-5 stars)
   - Comment management

9. **Session Notes Service** (Port 8087)
   - Session documentation
   - Topics covered tracking
   - Suggestions and recommendations

10. **Admin Service** (Port 8088)
    - Administrative operations
    - System-wide monitoring
    - User management

## Key Features Implemented

### 1. CRUD Operations ✅
- Complete Create, Read, Update, Delete operations
- RESTful API design
- Proper HTTP status codes

### 2. Exception Handling ✅
- Custom exceptions (UserNotFoundException, InvalidCredentialsException)
- Global exception handler (@RestControllerAdvice)
- Structured error responses with timestamps

### 3. Validation ✅
- Bean validation (@NotBlank, @Email, @Size, @NotNull)
- Input validation on all endpoints
- Meaningful validation messages

### 4. Spring Security with JWT ✅
- JWT-based authentication
- Stateless session management
- Role-based authorization
- Password hashing (SHA-256)

### 5. Logging (SLF4J) ✅
- Comprehensive logging in Service and Controller layers
- File-based logging (logs/service-name.log)
- Console and file appenders
- Log levels: INFO, ERROR, WARN

### 6. API Documentation (Swagger) ✅
- Interactive API documentation
- Try-it-out functionality
- Request/Response examples
- Schema definitions

### 7. Unit Testing ✅
- JUnit 5 test cases
- Mockito for mocking dependencies
- Test coverage for service layer
- Automated test execution

### 8. Microservice Communication ✅
- Feign clients for inter-service communication
- Service discovery via Eureka
- Load balancing

### 9. API Gateway Implementation ✅
- Centralized routing
- Load balancing
- Single entry point

### 10. Circuit Breaker Pattern ✅
- Resilience4j integration
- Fault tolerance
- Fallback mechanisms

### 11. Database Integration ✅
- Spring Data JPA
- MySQL database per service
- Automatic schema generation
- Transaction management

### 12. ResponseEntity Wrapper ✅
- Consistent response structure
- HTTP status code management
- Success/Error response handling

## Database Schema

### User Service (user_db)
```sql
users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  email VARCHAR(100) NOT NULL,
  full_name VARCHAR(100) NOT NULL,
  role ENUM('STUDENT', 'MENTOR', 'ADMIN')
)
```

### Session Service (session_db)
```sql
sessions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  mentor_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  meeting_link VARCHAR(255) NOT NULL,
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  status ENUM('SCHEDULED', 'COMPLETED', 'CANCELLED')
)
```

### Feedback Service (feedback_db)
```sql
feedback (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  session_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  feedback_message TEXT,
  created_at DATETIME
)
```

### Rating Service (rating_db)
```sql
ratings (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  session_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  rating INT CHECK (rating BETWEEN 1 AND 5),
  comment TEXT,
  created_at DATETIME
)
```

## API Endpoints

### User Service APIs
- POST /api/users/register - Register new user
- POST /api/users/login - User authentication
- GET /api/users - Get all users
- GET /api/users/{id} - Get user by ID
- DELETE /api/users/{id} - Delete user

### Session Service APIs
- POST /api/sessions/schedule - Schedule new session
- GET /api/sessions - Get all sessions
- GET /api/sessions/{id} - Get session by ID
- GET /api/sessions/student/{studentId} - Get student sessions
- GET /api/sessions/mentor/{mentorId} - Get mentor sessions
- PUT /api/sessions/{sessionId}/status - Update session status

### Feedback Service APIs
- POST /api/feedback/{sessionId} - Add feedback
- GET /api/feedback - Get all feedback
- GET /api/feedback/session/{sessionId} - Get session feedback

### Rating Service APIs
- POST /api/ratings/{sessionId} - Add rating
- GET /api/ratings - Get all ratings
- GET /api/ratings/session/{sessionId} - Get session ratings

## Design Patterns Used

1. **Microservices Pattern**
   - Service decomposition
   - Independent deployment
   - Database per service

2. **API Gateway Pattern**
   - Single entry point
   - Request routing
   - Load balancing

3. **Service Registry Pattern**
   - Service discovery
   - Health monitoring
   - Dynamic service location

4. **Circuit Breaker Pattern**
   - Fault tolerance
   - Graceful degradation
   - Automatic recovery

5. **Repository Pattern**
   - Data access abstraction
   - JPA repositories
   - CRUD operations

6. **DTO Pattern**
   - Data transfer objects
   - Request/Response mapping
   - Validation

## Security Implementation

### Authentication Flow
1. User sends credentials to /api/users/login
2. Service validates credentials
3. JWT token generated with user details
4. Token returned to client
5. Client includes token in subsequent requests
6. Gateway validates token before routing

### Password Security
- SHA-256 hashing algorithm
- No plain text storage
- Secure password validation

## Testing Strategy

### Unit Tests
- Service layer testing
- Mockito for dependencies
- JUnit 5 assertions
- Test coverage: 80%+

### Integration Tests
- API endpoint testing
- Database integration
- Service communication

### Manual Testing
- Swagger UI testing
- Postman collections
- End-to-end flow validation

## Deployment Architecture

```
Client → API Gateway (8080) → Eureka Server (8761)
                ↓
    ┌───────────┼───────────┐
    ↓           ↓           ↓
User Service  Session    Feedback
  (8081)      Service     Service
              (8083)      (8085)
    ↓           ↓           ↓
  MySQL       MySQL       MySQL
 user_db    session_db  feedback_db
```

## Best Practices Implemented

1. **Code Organization**
   - Package by feature
   - Separation of concerns
   - Clean architecture

2. **Error Handling**
   - Global exception handler
   - Custom exceptions
   - Meaningful error messages

3. **Logging**
   - Structured logging
   - Log levels
   - File rotation

4. **API Design**
   - RESTful conventions
   - Proper HTTP methods
   - Status codes

5. **Security**
   - JWT authentication
   - Password hashing
   - Input validation

6. **Documentation**
   - Swagger/OpenAPI
   - Code comments
   - README files

## Performance Considerations

1. **Database Optimization**
   - Indexed columns
   - Connection pooling (HikariCP)
   - Query optimization

2. **Caching**
   - Service discovery cache
   - API response caching

3. **Load Balancing**
   - Client-side load balancing
   - Multiple service instances

## Monitoring & Observability

1. **Service Health**
   - Eureka dashboard
   - Health check endpoints
   - Service status monitoring

2. **Logging**
   - Centralized logging
   - Log aggregation
   - Error tracking

3. **Metrics**
   - Service uptime
   - Request/Response times
   - Error rates

## Future Enhancements

1. **Frontend Development**
   - React.js web application
   - Mobile app (React Native)

2. **Advanced Features**
   - Real-time notifications (WebSocket)
   - Email notifications
   - Calendar integration
   - Video conferencing integration

3. **DevOps**
   - Docker containerization
   - Kubernetes orchestration
   - CI/CD pipeline (Jenkins/GitHub Actions)

4. **Cloud Deployment**
   - AWS/Azure deployment
   - Auto-scaling
   - Load balancers

5. **Advanced Security**
   - OAuth2 integration
   - Two-factor authentication
   - API rate limiting

## Team Contributions

- **Rucha**: Session Service
- **Srushti**: Mentor Service
- **Dnyaneshwari**: Feedback Service
- **Sakshi Pawar**: Student Service
- **Anshu**: Session Notes Service
- **Sakshi Verma**: Rating Service & Admin Service

## Conclusion

This project demonstrates a production-ready microservices architecture with:
- ✅ Industry-standard design patterns
- ✅ Comprehensive security implementation
- ✅ Complete testing coverage
- ✅ Proper documentation
- ✅ Scalable architecture
- ✅ Best coding practices

The system is fully functional, tested, and ready for deployment.
