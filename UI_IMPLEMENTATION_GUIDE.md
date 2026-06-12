# EduLearn UI Implementation Blueprint & Integration Guide

This document is the **strict source of truth** for building the EduLearn Frontend. Any agent or developer building the UI must adhere to these specifications to ensure compatibility with the existing microservices backend.

---

## 1. Core Architectural Constraints
- **Base URL:** `http://localhost:8080` (API Gateway). All requests must go through the gateway.
- **Authentication:** 
    - Type: Bearer Token (JWT).
    - Storage: Secure LocalStorage or HttpOnly Cookies.
    - Header: `Authorization: Bearer <token>`
- **Content-Type:** `application/json` for all POST/PUT requests.
- **Date Format:** `YYYY-MM-DD` or `ISO-8601`.

---

## 2. API & Data Model Mappings

### A. Authentication (Auth-Service)
| Purpose | Endpoint | Method | Request Payload | Response Key Fields |
| :--- | :--- | :--- | :--- | :--- |
| Registration | `/api/auth/register` | POST | `fullName`, `email`, `password`, `role` (Student/Instructor) | `token`, `userId`, `role` |
| Login | `/api/auth/login` | POST | `email`, `password` | `token`, `userId`, `role`, `fullName` |
| Get Profile | `/api/auth/profile` | GET | N/A (JWT required) | `userId`, `fullName`, `bio`, `profilePicUrl` |

**Security Note:** On login success, store `userId` and `role` in the global state (e.g., Redux/Zustand) for ownership checks and UI conditional rendering.

### B. Course Management (Course-Service)
| Purpose | Endpoint | Method | Request Payload | Notes |
| :--- | :--- | :--- | :--- | :--- |
| Create Course | `/api/courses` | POST | `title`, `description`, `category`, `price`, `instructorId` | Instructor role only. |
| Search | `/api/courses/search` | GET | Query Param: `?keyword=...` | Partial match supported. |
| Details | `/api/courses/{id}` | GET | N/A | Returns full `Course` object. |
| Publish | `/api/courses/{id}/publish`| PUT | N/A | Only if caller matches `instructorEmail`. |

### C. Content & Lessons (Lesson-Service)
- **Hierarchy:** Course -> Lesson -> Resources.
- **Lesson Model:** `lessonId`, `courseId`, `title`, `contentType` (video, article, pdf), `contentUrl`, `orderIndex`, `isPreview`.
- **Resource Model:** `resourceId`, `lessonId`, `name`, `fileUrl`, `fileType`.
- **Note:** `isPreview` lessons should be accessible without enrollment. All others require enrollment check.

### D. Progress & Enrollment (Enrollment-Service)
- **Enroll:** `POST /api/enrollments` with `{ "courseId": 123 }`.
- **Status Check:** `GET /api/enrollments/check?courseId=123` returns boolean. **Check this before showing lesson content.**
- **Update Progress:** `PUT /api/enrollments/{id}/progress?progressPercent=50`. Trigger this when a video finishes or a lesson is read.

---

## 3. Strict UI/UX Implementation Rules

### Error Handling
The backend returns a standard error object. The UI **must** handle these gracefully:
```json
{
  "status": 403,
  "error": "You can only update your own profile"
}
```
- **401 Unauthorized:** Redirect to `/login` and clear token.
- **403 Forbidden:** Show "Access Denied" toast/modal. Do not attempt to retry.
- **400 Validation:** Map errors to form fields (e.g., "Email is required").

### State Management & Guards
1. **Protected Routes:** `/dashboard`, `/instructor/*`, and `/settings` must check for JWT presence.
2. **Role-Based Access Control (RBAC):**
    - **Instructors:** Show "Create Course" button and "My Courses" dashboard.
    - **Students:** Show "My Learning" and "Browse Catalog".
3. **Optimistic UI:** When marking a lesson complete, update the local progress bar immediately while the API request is in flight.

### Anti-Bug Precautions
- **ID Casting:** Backend uses `Long` (Numbers). Ensure UI does not send IDs as strings in JSON bodies.
- **Ownership Verification:** Even if the UI shows an "Edit" button, the backend will verify ownership via JWT email. Always fetch fresh data after a successful PUT/POST.
- **Media Handling:** `contentUrl` for lessons might be an external URL (YouTube/S3). The UI must handle multiple player types based on `contentType`.
- **Empty States:** Handle scenarios where `List<Course>` or `List<Lesson>` is empty with friendly illustrations/messages.

---

## 4. Key View Requirements
1. **Course Detail Page:** Must fetch `courseId` from URL, then parallelly fetch `Lessons` and `Enrollment Status`.
2. **Course Player:** 
    - Left/Right Sidebar for Lesson List.
    - Main Area: Video Player or Article Viewer.
    - "Mark as Complete" button that triggers `EnrollmentService`.
3. **Instructor Dashboard:** List courses with `isPublished` toggle.

---
**Agent Instruction:** Use this blueprint to generate the frontend directory structure, API service layer, and component hierarchy. Focus on high visual polish using modern CSS while maintaining strict type safety with the provided DTO schemas.
