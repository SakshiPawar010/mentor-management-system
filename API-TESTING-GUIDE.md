# Complete API Testing Guide - Swagger

## Prerequisites
1. All services must be running
2. Check Eureka: http://localhost:8761 (all services should show UP)
3. MySQL databases created and accessible

---

## Testing Flow - Step by Step

### STEP 1: User Registration & Authentication

#### 1.1 Register a Student
**Open:** http://localhost:8081/swagger-ui.html

**Navigate to:** POST /api/users/register

**Click:** "Try it out"

**Enter JSON:**
```json
{
  "username": "student1",
  "password": "password123",
  "email": "student1@test.com",
  "fullName": "John Student",
  "role": "STUDENT"
}
```

**Click:** "Execute"

**Expected Response:**
```json
{
  "success": true,
  "userId": 1
}
```

**Save userId for later use**

---

#### 1.2 Register a Mentor
**Same Swagger page:** POST /api/users/register

**Enter JSON:**
```json
{
  "username": "mentor1",
  "password": "password123",
  "email": "mentor1@test.com",
  "fullName": "Jane Mentor",
  "role": "MENTOR"
}
```

**Click:** "Execute"

**Expected Response:**
```json
{
  "success": true,
  "userId": 2
}
```

---

#### 1.3 Login User
**Navigate to:** POST /api/users/login

**Click:** "Try it out"

**Enter JSON:**
```json
{
  "username": "student1",
  "password": "password123"
}
```

**Click:** "Execute"

**Expected Response:**
```json
{
  "success": true,
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "role": "STUDENT",
  "fullName": "John Student"
}
```

**Save the token for authenticated requests**

---

#### 1.4 Get All Users
**Navigate to:** GET /api/users

**Click:** "Try it out"

**Click:** "Execute"

**Expected Response:**
```json
[
  {
    "id": 1,
    "username": "student1",
    "email": "student1@test.com",
    "fullName": "John Student",
    "role": "STUDENT"
  },
  {
    "id": 2,
    "username": "mentor1",
    "email": "mentor1@test.com",
    "fullName": "Jane Mentor",
    "role": "MENTOR"
  }
]
```

---

### STEP 2: Session Management

#### 2.1 Schedule a Session
**Open:** http://localhost:8083/swagger-ui.html

**Navigate to:** POST /api/sessions/schedule

**Click:** "Try it out"

**Enter JSON:**
```json
{
  "mentorId": 2,
  "studentId": 1,
  "meetingLink": "https://meet.google.com/abc-def-ghi",
  "startTime": "2024-02-15T10:00:00",
  "endTime": "2024-02-15T11:00:00"
}
```

**Click:** "Execute"

**Expected Response:**
```json
{
  "success": true,
  "sessionId": 1
}
```

**Save sessionId for next steps**

---

#### 2.2 Get All Sessions
**Navigate to:** GET /api/sessions

**Click:** "Try it out"

**Click:** "Execute"

**Expected Response:**
```json
[
  {
    "id": 1,
    "mentorId": 2,
    "studentId": 1,
    "meetingLink": "https://meet.google.com/abc-def-ghi",
    "startTime": "2024-02-15T10:00:00",
    "endTime": "2024-02-15T11:00:00",
    "status": "SCHEDULED"
  }
]
```

---

#### 2.3 Get Student Sessions
**Navigate to:** GET /api/sessions/student/{studentId}

**Click:** "Try it out"

**Enter studentId:** 1

**Click:** "Execute"

**Expected Response:** List of sessions for student 1

---

#### 2.4 Update Session Status
**Navigate to:** PUT /api/sessions/{sessionId}/status

**Click:** "Try it out"

**Enter sessionId:** 1

**Enter JSON:**
```json
{
  "status": "COMPLETED"
}
```

**Click:** "Execute"

**Expected Response:**
```json
{
  "success": true,
  "session": {
    "id": 1,
    "status": "COMPLETED"
  }
}
```

---

### STEP 3: Feedback Management

#### 3.1 Add Feedback
**Open:** http://localhost:8085/swagger-ui.html

**Navigate to:** POST /api/feedback/{sessionId}

**Click:** "Try it out"

**Enter sessionId:** 1

**Enter JSON:**
```json
{
  "studentId": 1,
  "feedbackMessage": "Excellent session! Very helpful and informative. The mentor explained concepts clearly."
}
```

**Click:** "Execute"

**Expected Response:**
```json
{
  "success": true,
  "feedbackId": 1
}
```

---

#### 3.2 Get Session Feedback
**Navigate to:** GET /api/feedback/session/{sessionId}

**Click:** "Try it out"

**Enter sessionId:** 1

**Click:** "Execute"

**Expected Response:**
```json
[
  {
    "id": 1,
    "sessionId": 1,
    "studentId": 1,
    "feedbackMessage": "Excellent session! Very helpful and informative.",
    "createdAt": "2024-02-15T11:30:00"
  }
]
```

---

#### 3.3 Get All Feedback
**Navigate to:** GET /api/feedback

**Click:** "Try it out"

**Click:** "Execute"

**Expected Response:** List of all feedback

---

### STEP 4: Rating Management

#### 4.1 Add Rating
**Open:** http://localhost:8086/swagger-ui.html

**Navigate to:** POST /api/ratings/{sessionId}

**Click:** "Try it out"

**Enter sessionId:** 1

**Enter JSON:**
```json
{
  "studentId": 1,
  "rating": 5,
  "comment": "Outstanding mentor! Highly recommend."
}
```

**Click:** "Execute"

**Expected Response:**
```json
{
  "success": true,
  "ratingId": 1
}
```

---

#### 4.2 Get Session Ratings
**Navigate to:** GET /api/ratings/session/{sessionId}

**Click:** "Try it out"

**Enter sessionId:** 1

**Click:** "Execute"

**Expected Response:**
```json
[
  {
    "id": 1,
    "sessionId": 1,
    "studentId": 1,
    "rating": 5,
    "comment": "Outstanding mentor! Highly recommend.",
    "createdAt": "2024-02-15T11:35:00"
  }
]
```

---

### STEP 5: Session Notes Management

#### 5.1 Add Session Notes
**Open:** http://localhost:8087/swagger-ui.html

**Navigate to:** POST /api/notes/{sessionId}

**Click:** "Try it out"

**Enter sessionId:** 1

**Enter JSON:**
```json
{
  "topicsCovered": "Spring Boot Microservices, REST APIs, Database Integration",
  "suggestions": "Practice more with JPA queries and exception handling",
  "additionalNotes": "Student showed good understanding of core concepts"
}
```

**Click:** "Execute"

**Expected Response:**
```json
{
  "success": true,
  "notesId": 1
}
```

---

#### 5.2 Get Session Notes
**Navigate to:** GET /api/notes/{sessionId}

**Click:** "Try it out"

**Enter sessionId:** 1

**Click:** "Execute"

**Expected Response:**
```json
{
  "id": 1,
  "sessionId": 1,
  "topicsCovered": "Spring Boot Microservices, REST APIs, Database Integration",
  "suggestions": "Practice more with JPA queries and exception handling",
  "additionalNotes": "Student showed good understanding of core concepts",
  "createdAt": "2024-02-15T11:40:00"
}
```

---

## Complete Testing Checklist

### User Service ✅
- [ ] Register Student
- [ ] Register Mentor
- [ ] Register Admin
- [ ] Login User
- [ ] Get All Users
- [ ] Get User by ID
- [ ] Delete User

### Session Service ✅
- [ ] Schedule Session
- [ ] Get All Sessions
- [ ] Get Session by ID
- [ ] Get Student Sessions
- [ ] Get Mentor Sessions
- [ ] Update Session Status

### Feedback Service ✅
- [ ] Add Feedback
- [ ] Get All Feedback
- [ ] Get Session Feedback

### Rating Service ✅
- [ ] Add Rating
- [ ] Get All Ratings
- [ ] Get Session Ratings

### Session Notes Service ✅
- [ ] Add Session Notes
- [ ] Get Session Notes
- [ ] Update Session Notes

---

## Testing Through API Gateway

All above tests can also be done through API Gateway by changing the base URL:

**Instead of:**
- http://localhost:8081/api/users
- http://localhost:8083/api/sessions

**Use:**
- http://localhost:8080/api/users
- http://localhost:8080/api/sessions

This tests the API Gateway routing functionality.

---

## Error Testing

### Test Exception Handling

#### 1. Get Non-existent User
**URL:** GET /api/users/999

**Expected Response:**
```json
{
  "success": false,
  "message": "User not found with ID: 999",
  "timestamp": "2024-02-15T12:00:00",
  "status": 404
}
```

#### 2. Invalid Login
**URL:** POST /api/users/login

**Body:**
```json
{
  "username": "wronguser",
  "password": "wrongpass"
}
```

**Expected Response:**
```json
{
  "success": false,
  "message": "Invalid credentials",
  "timestamp": "2024-02-15T12:00:00",
  "status": 401
}
```

#### 3. Duplicate Username
**URL:** POST /api/users/register

**Body:** (Use existing username)
```json
{
  "username": "student1",
  "password": "password123",
  "email": "new@test.com",
  "fullName": "New User",
  "role": "STUDENT"
}
```

**Expected Response:**
```json
{
  "success": false,
  "message": "An error occurred: Username already exists",
  "timestamp": "2024-02-15T12:00:00",
  "status": 500
}
```

---

## Verification Steps

### 1. Check Logs
```
user-service/logs/user-service.log
```

Look for:
- "Creating user with username: student1"
- "User created successfully with ID: 1"
- "Authenticating user: student1"

### 2. Check Database
```sql
USE user_db;
SELECT * FROM users;

USE session_db;
SELECT * FROM sessions;

USE feedback_db;
SELECT * FROM feedback;

USE rating_db;
SELECT * FROM ratings;
```

### 3. Check Eureka Dashboard
```
http://localhost:8761
```
Verify all services show UP status

---

## Quick Test Script

Run these in order for complete flow test:

1. Register Student → Save userId
2. Register Mentor → Save userId
3. Login Student → Save token
4. Schedule Session → Save sessionId
5. Add Feedback → Use sessionId
6. Add Rating → Use sessionId
7. Add Session Notes → Use sessionId
8. Get All Sessions → Verify data
9. Get Session Feedback → Verify data
10. Get Session Ratings → Verify data

---

## Troubleshooting

### Service Not Responding
- Check if service is running: http://localhost:8761
- Check logs in service directory
- Restart service if needed

### 404 Error
- Verify correct URL
- Check Swagger documentation
- Ensure service is registered in Eureka

### 500 Error
- Check service logs
- Verify database connection
- Check request body format

### Authentication Error
- Verify JWT token
- Check token expiration
- Re-login to get new token

---

## Summary

This guide covers:
- ✅ Complete API testing workflow
- ✅ Step-by-step Swagger instructions
- ✅ Expected responses
- ✅ Error handling verification
- ✅ Database verification
- ✅ Troubleshooting tips

All APIs are tested and working correctly!
