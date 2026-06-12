# EduLearn Platform - Technical API Report

This document provides a detailed technical overview of the microservices architecture, including API endpoints, request/response structures, and security implementation for the EduLearn-Backend platform.

## 🏗 System Architecture
The platform is built on a **Java Spring Boot** microservices architecture, routed through a central **Spring Cloud Gateway** (Port `8080`).

- **Gateway URL:** `http://localhost:8080`
- **Authentication:** JWT Bearer Token required for all `/api/**` routes (except login/register).
- **Database:** MySQL (Individual databases per service).

---

## 🔐 1. Auth Service
**Base Path:** `/api/auth`  
**Description:** Manages user identity, authentication, and profiles.

### Endpoints
| Action | Method | Path | Request Body | Response |
| :--- | :--- | :--- | :--- | :--- |
| **Register** | `POST` | `/register` | `RegisterRequest` | `AuthResponse` |
| **Login** | `POST` | `/login` | `LoginRequest` | `AuthResponse` |
| **Get Profile** | `GET` | `/profile` | (None) | `UserProfileResponse` |
| **Update Profile** | `PUT` | `/profile/{userId}` | `User` object | `UserProfileResponse` |
| **Change Password** | `PUT` | `/password/{userId}` | `ChangePasswordRequest` | `String` |
| **Delete Account** | `DELETE` | `/delete/{userId}` | (None) | `String` |

**Data Structures:**
- **RegisterRequest**: `{ fullName, email, password, role }`
- **LoginRequest**: `{ email, password }`
- **ChangePassword**: `{ currentPassword, newPassword }`

---

## 📚 2. Course Service
**Base Path:** `/api/courses`  
**Description:** Handles course creation, discovery, and instructor management.

### Endpoints
| Action | Method | Path | Request Body / Params | Response |
| :--- | :--- | :--- | :--- | :--- |
| **Create Course** | `POST` | `/` | `CourseRequest` | `Course` |
| **Get All** | `GET` | `/` | (None) | `List<Course>` |
| **Get By ID** | `GET` | `/{courseId}` | (None) | `Course` |
| **Search** | `GET` | `/search` | `?keyword=...` | `List<Course>` |
| **Filter Category**| `GET` | `/category/{cat}` | (None) | `List<Course>` |
| **Publish** | `PUT` | `/{courseId}/publish`| (None) | `String` |

---

## 📖 3. Lesson Service
**Base Path:** `/api/lessons`  
**Description:** Manages instructional content and downloadable resources.

### Endpoints
| Action | Method | Path | Request Body | Response |
| :--- | :--- | :--- | :--- | :--- |
| **Add Lesson** | `POST` | `/` | `LessonRequest` | `Lesson` |
| **Get By Course** | `GET` | `/course/{id}` | (None) | `List<Lesson>` |
| **Add Resource** | `POST` | `/resources` | `ResourceRequest` | `Resource` |
| **Get Resources** | `GET` | `/{id}/resources`| (None) | `List<Resource>` |

---

## 🎓 4. Enrollment Service
**Base Path:** `/api/enrollments`  
**Description:** Manages student registrations and overall course progress.

### Endpoints
| Action | Method | Path | Request Body / Params | Response |
| :--- | :--- | :--- | :--- | :--- |
| **Enroll** | `POST` | `/` | `EnrollmentRequest` | `Enrollment` |
| **Unenroll** | `PUT` | `/{id}/unenroll` | (None) | `String` |
| **My Enrollments** | `GET` | `/student/{id}` | (None) | `List<Enrollment>` |
| **Check Status** | `GET` | `/check` | `?courseId=...` | `Boolean` |

---

## 📝 5. Assessment Service
**Base Path:** `/api/quizzes` & `/api/attempts`  
**Description:** Handles quizzes, questions, and attempt tracking.

### Endpoints
| Action | Method | Path | Request Body / Params | Response |
| :--- | :--- | :--- | :--- | :--- |
| **Create Quiz** | `POST` | `/api/quizzes` | `QuizRequest` | `Quiz` |
| **Add Question** | `POST` | `/api/quizzes/q` | `QuestionRequest` | `Question` |
| **Start Attempt** | `POST` | `/api/attempts/s`| `?quizId=...` | `Attempt` |
| **Submit Attempt** | `POST` | `/api/attempts/sub`| `AttemptRequest` | `Attempt` |

---

## 📈 6. Progress Service
**Base Path:** `/api/progress`  
**Description:** Tracks specific lesson completion and issues certificates.

### Endpoints
| Action | Method | Path | Request Body / Params | Response |
| :--- | :--- | :--- | :--- | :--- |
| **Track Progress** | `POST` | `/track` | `ProgressRequest` | `Progress` |
| **Mark Complete** | `PUT` | `/complete` | `?lessonId=...` | `Progress` |
| **Issue Cert** | `POST` | `/certificates/i`| `courseId`, `courseName` | `Certificate` |
| **Verify Cert** | `GET` | `/verify/{code}`| (None) | `Certificate` |

---

## 💳 7. Payment Service
**Base Path:** `/api/payments`  
**Description:** Handles course purchases and subscription plans.

### Endpoints
| Action | Method | Path | Request Body | Response |
| :--- | :--- | :--- | :--- | :--- |
| **Process Payment**| `POST` | `/process` | `PaymentRequest` | `Payment` |
| **Subscribe** | `POST` | `/subscribe` | `SubscriptionRequest` | `Subscription` |
| **Get Revenue** | `GET` | `/revenue` | (None) [Admin] | `Double` |

---

## 💬 8. Discussion Service
**Base Path:** `/api/discussions`  
**Description:** Community threads and replies for collaborative learning.

### Endpoints
| Action | Method | Path | Request Body | Response |
| :--- | :--- | :--- | :--- | :--- |
| **Create Thread** | `POST` | `/threads` | `ThreadRequest` | `DiscussionThread` |
| **Post Reply** | `POST` | `/replies` | `ReplyRequest` | `Reply` |
| **Upvote Reply** | `PUT` | `/replies/{id}/up`| (None) | `String` |

---

## 🔔 9. Notification Service
**Base Path:** `/api/notifications`  
**Description:** Alerts and messaging for user events.

### Endpoints
| Action | Method | Path | Request Body | Response |
| :--- | :--- | :--- | :--- | :--- |
| **Send Alert** | `POST` | `/send` | `NotificationRequest` | `Notification` |
| **Get Unread** | `GET` | `/user/{id}/u` | (None) | `List<Notification>` |
| **Mark Read** | `PUT` | `/{id}/read` | (None) | `String` |

---

## 🛠 Security & Headers
Every request (except `/api/auth/login` and `/api/auth/register`) must include:

**Header:**
```http
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

**Role-Based Access Control (RBAC):**
- **STUDENT:** Can enroll, view content, attempt quizzes, post in discussions.
- **INSTRUCTOR:** Can create courses/lessons/quizzes, view revenue, manage own students.
- **ADMIN:** Full system access, bulk notifications, global revenue reports.
