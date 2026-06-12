# EduLearn Database Entities Documentation

This document provides a detailed description of the database entities across all microservices in the EduLearn LMS project.

---

## 1. Auth Service (`auth_db`)

### `users` table
Stores user accounts and profile information.

| Field | Type | Description |
| :--- | :--- | :--- |
| `userId` | `Long` (PK) | Auto-incremented primary key. |
| `fullName` | `String` | User's full name. |
| `email` | `String` (Unique) | User's email address (used for login). |
| `passwordHash` | `String` | Bcrypt hashed password. |
| `role` | `String` | User role (`STUDENT`, `INSTRUCTOR`, `ADMIN`). |
| `provider` | `String` | Authentication provider (`local`, `google`, `github`). |
| `mobile` | `Long` | User's mobile number. |
| `bio` | `String` | Short biography or profile description. |
| `profilePicUrl` | `String` | URL to the user's profile picture. |
| `createdAt` | `LocalDateTime` | Timestamp when the user was created. |

---

## 2. Course Service (`course_db`)

### `courses` table
Stores information about the courses offered on the platform.

| Field | Type | Description |
| :--- | :--- | :--- |
| `courseId` | `Long` (PK) | Auto-incremented primary key. |
| `title` | `String` | Title of the course. |
| `description` | `String` (2000) | Detailed description of the course. |
| `category` | `String` | Category/Subject of the course. |
| `level` | `String` | Difficulty level (`Beginner`, `Intermediate`, `Advanced`). |
| `price` | `Double` | Price of the course. |
| `instructorId` | `Long` | ID of the instructor (Foreign link to `auth_db.users`). |
| `instructorEmail` | `String` | Email of the instructor (authoritative ownership). |
| `thumbnailUrl` | `String` | URL to the course thumbnail image. |
| `totalDuration` | `Integer` | Total duration of the course in minutes. |
| `isPublished` | `Boolean` | Flag indicating if the course is public. |
| `language` | `String` | Primary language of instruction. |
| `createdAt` | `LocalDate` | Date when the course was created. |

---

## 3. Lesson Service (`lesson_db`)

### `lessons` table
Stores individual lessons within a course.

| Field | Type | Description |
| :--- | :--- | :--- |
| `lessonId` | `Long` (PK) | Auto-incremented primary key. |
| `courseId` | `Long` | ID of the course this lesson belongs to. |
| `title` | `String` | Title of the lesson. |
| `contentType` | `String` | Type of content (`video`, `article`, `pdf`). |
| `contentUrl` | `String` | URL to the actual content (e.g., video URL). |
| `durationMinutes` | `Integer` | Duration of the lesson in minutes. |
| `orderIndex` | `Integer` | Sequence of the lesson within the course. |
| `description` | `String` | Brief description of the lesson content. |
| `isPreview` | `Boolean` | Whether the lesson is available for free preview. |
| `instructorEmail` | `String` | Email of the instructor for ownership verification. |

### `resources` table
Stores downloadable resources (PDFs, slides, code) attached to a lesson.

| Field | Type | Description |
| :--- | :--- | :--- |
| `resourceId` | `Long` (PK) | Auto-incremented primary key. |
| `lessonId` | `Long` | ID of the lesson this resource belongs to. |
| `name` | `String` | Display name of the resource. |
| `fileUrl` | `String` | URL to download the file. |
| `fileType` | `String` | Format of the file (`pdf`, `slides`, `code`). |
| `sizeKb` | `Long` | Size of the file in Kilobytes. |

---

## 4. Enrollment Service (`enrollment_db`)

### `enrollments` table
Tracks student enrollments in courses.

| Field | Type | Description |
| :--- | :--- | :--- |
| `enrollmentId` | `Long` (PK) | Auto-incremented primary key. |
| `studentId` | `Long` | ID of the enrolled student. |
| `courseId` | `Long` | ID of the course enrolled in. |
| `studentEmail` | `String` | Email of the student for ownership verification. |
| `enrolledAt` | `LocalDate` | Date of enrollment. |
| `completedAt` | `LocalDate` | Date when the student completed the course. |
| `status` | `String` | Current status (`Active`, `Completed`, `Cancelled`). |
| `progressPercent` | `Integer` | Completion percentage (0-100). |
| `certificateIssued` | `Boolean` | Whether a certificate has been generated. |

---

## 5. Assessment Service (`assessment_db`)

### `quizzes` table
Stores quizzes associated with courses.

| Field | Type | Description |
| :--- | :--- | :--- |
| `quizId` | `Long` (PK) | Auto-incremented primary key. |
| `courseId` | `Long` | ID of the course this quiz belongs to. |
| `title` | `String` | Title of the quiz. |
| `description` | `String` | Brief description/instructions for the quiz. |
| `timeLimitMinutes` | `Integer` | Time limit to complete the quiz. |
| `passingScore` | `Integer` | Minimum score required to pass. |
| `maxAttempts` | `Integer` | Maximum number of attempts allowed. |
| `isPublished` | `Boolean` | Flag indicating if the quiz is live. |
| `instructorEmail` | `String` | Email of the instructor for ownership. |

### `questions` table
Stores questions belonging to a specific quiz.

| Field | Type | Description |
| :--- | :--- | :--- |
| `questionId` | `Long` (PK) | Auto-incremented primary key. |
| `quizId` | `Long` | ID of the quiz this question belongs to. |
| `text` | `String` | The question text. |
| `type` | `String` | Question type (`MCQ`, `TrueFalse`). |
| `correctAnswer` | `String` | The correct answer string. |
| `marks` | `Integer` | Points awarded for a correct answer. |
| `orderIndex` | `Integer` | Sequence of the question in the quiz. |

#### `question_options` (Join Table)
Stores multiple choice options for questions.
- `question_id`: Foreign key to `questions`.
- `option_value`: String value of the option.

### `attempts` table
Stores student attempts for a quiz.

| Field | Type | Description |
| :--- | :--- | :--- |
| `attemptId` | `Long` (PK) | Auto-incremented primary key. |
| `quizId` | `Long` | ID of the quiz attempted. |
| `studentId` | `Long` | ID of the student. |
| `studentEmail` | `String` | Email of the student. |
| `score` | `Integer` | Total score achieved. |
| `passed` | `Boolean` | Whether the student passed the attempt. |
| `startedAt` | `LocalDateTime` | Timestamp when the attempt started. |
| `submittedAt` | `LocalDateTime` | Timestamp when the attempt was submitted. |

#### `attempt_answers` (Join Table)
Stores the answers provided during an attempt.
- `attempt_id`: Foreign key to `attempts`.
- `question_id`: Map key (the question being answered).
- `answer`: The student's response.

---

## 6. Progress Service (`progress_db`)

### `progress` table
Tracks individual student progress through course lessons.

| Field | Type | Description |
| :--- | :--- | :--- |
| `progressId` | `Long` (PK) | Auto-incremented primary key. |
| `studentId` | `Long` | ID of the student. |
| `studentEmail` | `String` | Email of the student. |
| `courseId` | `Long` | ID of the course. |
| `lessonId` | `Long` | ID of the lesson. |
| `watchedSeconds` | `Integer` | Time spent on the lesson content. |
| `isCompleted` | `Boolean` | Flag indicating if the lesson is completed. |
| `lastAccessedAt` | `LocalDateTime` | Timestamp of last access. |
| `completedAt` | `LocalDateTime` | Timestamp of completion. |

### `certificates` table
Stores issued course completion certificates.

| Field | Type | Description |
| :--- | :--- | :--- |
| `certificateId` | `Long` (PK) | Auto-incremented primary key. |
| `studentId` | `Long` | ID of the student. |
| `studentEmail` | `String` | Email of the student. |
| `courseId` | `Long` | ID of the course completed. |
| `issuedAt` | `LocalDate` | Date of issue. |
| `certificateUrl` | `String` | URL to the certificate PDF/Image. |
| `verificationCode` | `String` (Unique) | Unique UUID for certificate verification. |
| `instructorName` | `String` | Name of the instructor (at time of issue). |
| `courseName` | `String` | Title of the course (at time of issue). |
| `studentName` | `String` | Name of the student (at time of issue). |

---

## 7. Discussion Service (`disscussion_db`)

### `discussion_threads` table
Stores forum threads for courses or specific lessons.

| Field | Type | Description |
| :--- | :--- | :--- |
| `threadId` | `Long` (PK) | Auto-incremented primary key. |
| `courseId` | `Long` | ID of the associated course. |
| `lessonId` | `Long` | ID of the associated lesson (optional). |
| `authorId` | `Long` | ID of the user who started the thread. |
| `authorEmail` | `String` | Email of the author. |
| `title` | `String` | Title of the discussion thread. |
| `body` | `String` (2000) | Content of the first post. |
| `isPinned` | `Boolean` | Whether the thread is pinned to top. |
| `isClosed` | `Boolean` | Whether the thread is locked for new replies. |
| `createdAt` | `LocalDateTime` | Timestamp of creation. |
| `updatedAt` | `LocalDateTime` | Timestamp of last activity/update. |

### `replies` table
Stores replies to discussion threads.

| Field | Type | Description |
| :--- | :--- | :--- |
| `replyId` | `Long` (PK) | Auto-incremented primary key. |
| `threadId` | `Long` | ID of the parent thread. |
| `authorId` | `Long` | ID of the user replying. |
| `authorEmail` | `String` | Email of the replier. |
| `body` | `String` (2000) | Content of the reply. |
| `isAccepted` | `Boolean` | Flag for the "Correct Answer" (accepted by author). |
| `upvotes` | `Integer` | Count of community upvotes. |
| `createdAt` | `LocalDateTime` | Timestamp of creation. |

---

## 8. Notification Service (`notification_db`)

### `notifications` table
Stores in-app notifications for users.

| Field | Type | Description |
| :--- | :--- | :--- |
| `notificationId` | `Long` (PK) | Auto-incremented primary key. |
| `userId` | `Long` | ID of the recipient. |
| `type` | `String` | Event type (`ENROLLMENT`, `PAYMENT`, `QUIZ_RESULT`, etc.). |
| `title` | `String` | Short title of the notification. |
| `message` | `String` (1000) | Detailed message content. |
| `isRead` | `Boolean` | Status of notification. |
| `createdAt` | `LocalDateTime` | Timestamp of creation. |
| `relatedEntityId` | `Long` | ID of the entity that triggered the event. |
| `relatedEntityType` | `String` | Type of the related entity (`course`, `quiz`, etc.). |

---

## 9. Payment Service (`payment_db`)

### `payments` table
Records financial transactions for course purchases.

| Field | Type | Description |
| :--- | :--- | :--- |
| `paymentId` | `Long` (PK) | Auto-incremented primary key. |
| `studentId` | `Long` | ID of the student making the payment. |
| `studentEmail` | `String` | Email of the student. |
| `courseId` | `Long` | ID of the course purchased. |
| `amount` | `Double` | Amount paid. |
| `status` | `String` | Status (`Success`, `Failed`, `Refunded`). |
| `mode` | `String` | Payment method (`card`, `wallet`, `UPI`). |
| `transactionId` | `String` | External payment gateway transaction ID. |
| `paidAt` | `LocalDateTime` | Timestamp of payment. |
| `currency` | `String` | Currency code (Default: `INR`). |

### `subscriptions` table
Tracks student subscription plans (for recurring access).

| Field | Type | Description |
| :--- | :--- | :--- |
| `subscriptionId` | `Long` (PK) | Auto-incremented primary key. |
| `studentId` | `Long` | ID of the student. |
| `studentEmail` | `String` | Email of the student. |
| `plan` | `String` | Subscription level (`Free`, `Monthly`, `Annual`). |
| `startDate` | `LocalDate` | Start date of the current cycle. |
| `endDate` | `LocalDate` | Expiry date of the subscription. |
| `status` | `String` | Current state (`Active`, `Cancelled`, `Expired`). |
| `amountPaid` | `Double` | Last subscription payment amount. |
| `autoRenew` | `Boolean` | Flag for automatic billing. |
