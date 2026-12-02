# 🗑️ Admin Delete Functionality — Developer Guide

## Overview
The Admin Dashboard supports deleting both **Students** and **Mentors** from the system.
Deleting a student/mentor also deletes their associated user account from `user_db`.

---

## How It Works (End-to-End Flow)

```
Admin clicks Delete
      ↓
openDeleteModal('student'/'mentor', id, name)   [admin-dashboard.html]
      ↓
Confirmation Modal appears — "Are you sure?"
      ↓
confirmDelete()                                  [admin-dashboard.html]
      ↓
api.delete(`/api/admin/students/${id}`)
  OR api.delete(`/api/admin/mentors/${id}`)      [api.js]
      ↓
DELETE http://localhost:8088/api/admin/students/{id}
  OR  DELETE http://localhost:8088/api/admin/mentors/{id}   [admin-service :8088]
      ↓
AdminController.deleteStudent(id)
  OR AdminController.deleteMentor(id)            [AdminController.java]
      ↓
StudentServiceClient.deleteStudent(id)  → DELETE http://localhost:8082/api/students/{id}
  OR MentorServiceClient.deleteMentor(id) → DELETE http://localhost:8084/api/mentors/{id}
      ↓
StudentService.deleteStudent(id)  — deletes student + calls user-service to delete user
  OR MentorService.deleteMentor(id) — deletes mentor + calls user-service to delete user
      ↓
Success toast shown + table auto-refreshed
```

---

## 1. Frontend — `admin-dashboard.html`

### Delete Button (per row)
```js
onclick="openDeleteModal('student', ${s.id}, '${s.fullName}')"
onclick="openDeleteModal('mentor',  ${m.id}, '${m.fullName}')"
```

### Confirmation Modal
- Modal ID: `delete-modal`
- Shows: `"Are you sure you want to delete <name> (ID: x)?"`
- Buttons: **Cancel** / **Delete**

### confirmDelete() function
```js
const path = deleteType === 'student'
  ? `/api/admin/students/${deleteId}`
  : `/api/admin/mentors/${deleteId}`;

const res = await api.delete(path);

if (res.ok && res.data.success) {
  showToast('Deleted successfully', 'success');
  closeModal('delete-modal');
  deleteType === 'student' ? loadStudents() : loadMentors();
  loadDashboard();
}
```

---

## 2. API Routing — `api.js`

```js
// Routes /api/admin/... → http://localhost:8088
if (path.startsWith('/api/admin')) return SERVICE_URLS.admin + path;

// api.delete sends DELETE with JWT token in Authorization header
api.delete = (path, auth) => apiCall('DELETE', path, null, auth);

// JWT token is automatically added from localStorage
headers['Authorization'] = `Bearer ${token}`;
```

---

## 3. Backend — `AdminController.java` (admin-service :8088)

```java
@DeleteMapping("/students/{id}")
public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
    studentService.deleteStudent(id);   // Feign call → student-service
    return ResponseEntity.ok(Map.of("success", true, "message", "Student deleted"));
}

@DeleteMapping("/mentors/{id}")
public ResponseEntity<?> deleteMentor(@PathVariable Long id) {
    mentorService.deleteMentor(id);     // Feign call → mentor-service
    return ResponseEntity.ok(Map.of("success", true, "message", "Mentor deleted"));
}
```

---

## 4. Feign Clients — admin-service

### StudentServiceClient.java
```java
@FeignClient(name = "student-service", url = "http://localhost:8082")
public interface StudentServiceClient {
    @GetMapping("/api/students")
    List<Map<String, Object>> getAllStudents();

    @DeleteMapping("/api/students/{id}")
    void deleteStudent(@PathVariable("id") Long id);   // ✅ void return type
}
```

### MentorServiceClient.java
```java
@FeignClient(name = "mentor-service", url = "http://localhost:8084")
public interface MentorServiceClient {
    @GetMapping("/api/mentors")
    List<Map<String, Object>> getAllMentors();

    @DeleteMapping("/api/mentors/{id}")
    void deleteMentor(@PathVariable("id") Long id);    // ✅ void return type
}
```

> ⚠️ **Important:** Return type MUST be `void`. Using `Map<String, Object>` causes a Feign deserialization error and breaks delete.

---

## 5. Security Config — `SecurityConfig.java`

### mentor-service (port 8084)
```java
.requestMatchers(HttpMethod.DELETE, "/api/mentors/**").permitAll()  // ✅ No auth needed (internal call)
```

### student-service (port 8082)
```java
.requestMatchers(HttpMethod.DELETE, "/api/students/**").permitAll() // ✅ No auth needed (internal call)
```

> ⚠️ **Important:** DELETE must be `permitAll()` because the Feign client from admin-service calls it **without a JWT token**. If set to `hasRole('ADMIN')`, it will return **403 Forbidden**.

---

## 6. Checklist — If Delete Is Not Working

| # | Check | Expected |
|---|-------|----------|
| 1 | Is `admin-service` running? | Port `8088` should be UP |
| 2 | Is `student-service` running? | Port `8082` should be UP |
| 3 | Is `mentor-service` running? | Port `8084` should be UP |
| 4 | Is JWT token sent in request header? | `Authorization: Bearer <token>` must be present |
| 5 | Is DELETE permitted in `SecurityConfig.java` of student/mentor service? | Must be `permitAll()` |
| 6 | Is Feign client return type `void`? | Must NOT be `Map<String, Object>` |
| 7 | Is admin-service `SecurityConfig` permitting `/api/admin/**`? | Must allow DELETE |
| 8 | Check browser console for errors | Look for 403, 500, or network errors |
| 9 | Check service logs for stack traces | Run with `mvn spring-boot:run` to see logs |

---

## 7. Common Errors & Fixes

| Error | Cause | Fix |
|-------|-------|-----|
| `403 Forbidden` | DELETE endpoint requires role but Feign sends no token | Set `.permitAll()` in SecurityConfig of student/mentor service |
| `Feign deserialization error` | Feign return type is `Map` but response body can't be parsed | Change return type to `void` |
| `500 Internal Server Error` | student/mentor not found in DB | Verify the ID exists in the database |
| `Network Error` | Service is down | Restart the relevant service |
| Delete succeeds but table doesn't refresh | `loadStudents()` / `loadMentors()` not called after delete | Already handled in `confirmDelete()` — check browser console |

---

## Services & Ports Reference

| Service | Port |
|---------|------|
| Eureka Server | 8761 |
| API Gateway | 8080 |
| User Service | 8081 |
| Student Service | 8082 |
| Session Service | 8083 |
| Mentor Service | 8084 |
| Feedback Service | 8085 |
| Rating Service | 8086 |
| Session Notes Service | 8087 |
| Admin Service | 8088 |
