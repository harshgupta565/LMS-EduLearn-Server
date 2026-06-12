# EduLearn LMS — System Architecture & Diagram Specifications

This document provides a highly structured, comprehensive, and diagram-ready breakdown of the **EduLearn LMS Microservices System Architecture**. 

You can use the specifications and **Mermaid source codes** below directly inside [Mermaid Live Editor](https://mermaid.live) or import them into [Draw.io](https://draw.io).

---

## 🗺️ 1. High-Level Architecture Overview

This diagram represents the high-level request-response lifecycle of the application:
1. **Client Browser** interacts with the system via single entry-point (`api-gateway` on port `8080`).
2. **API Gateway** validates JWT signatures using a shared secret and routes requests dynamically.
3. **Microservices** run in isolation, each connected to its own dedicated **MySQL Database Schema**.

### Mermaid Code: Core Architecture Diagram
```mermaid
flowchart TB
    %% Client & Gateway
    Client["🌐 Client (React Web App)"] --->|HTTP Requests| Gateway["🛡️ API Gateway (Port 8080)"]
    
    subgraph Services ["Backend Microservices Ecosystem"]
        Gateway --->|/api/auth/**| Auth["🔑 Auth Service\n(Port 8081)"]
        Gateway --->|/api/courses/**| Course["📚 Course Service\n(Port 8082)"]
        Gateway --->|/api/lessons/**| Lesson["📖 Lesson Service\n(Port 8083)"]
        Gateway --->|/api/enrollments/**| Enroll["✏️ Enrollment Service\n(Port 8084)"]
        Gateway --->|/api/quizzes/**| Assess["📝 Assessment Service\n(Port 8085)"]
        Gateway --->|/api/payments/**| Pay["💳 Payment Service\n(Port 8086)"]
        Gateway --->|/api/progress/**| Prog["📈 Progress Service\n(Port 8087)"]
        Gateway --->|/api/discussions/**| Disc["💬 Discussion Service\n(Port 8088)"]
        Gateway --->|/api/notifications/**| Notif["🔔 Notification Service\n(Port 8089)"]
    end

    %% Sync Calls
    Lesson -.->|Sync HTTP/REST| Course
    Enroll -.->|Sync HTTP/REST| Course
    Assess -.->|Sync HTTP/REST| Course

    %% External Integrations
    Notif --->|SMTP TLS / Port 587| Email["📧 External Mail (Gmail SMTP)"]

    %% Databases
    subgraph Databases ["MySQL Database Engine (Port 3306)"]
        Auth ---> DB_Auth[("auth_db")]
        Course ---> DB_Course[("course_db")]
        Lesson ---> DB_Lesson[("lesson_db")]
        Enroll ---> DB_Enroll[("enrollment_db")]
        Assess ---> DB_Assess[("assessment_db")]
        Pay ---> DB_Pay[("payment_db")]
        Prog ---> DB_Prog[("progress_db")]
        Disc ---> DB_Disc[("disscussion_db")]
        Notif ---> DB_Notif[("notification_db")]
    end

    %% Styling
    style Client fill:#FFFFFF,stroke:#333,stroke-width:2px;
    style Gateway fill:#E63946,stroke:#fff,stroke-width:2px,color:#fff;
    style Email fill:#4A90E2,stroke:#fff,stroke-width:2px,color:#fff;
    
    classDef serviceNode fill:#1A1A1D,stroke:#E63946,stroke-width:1px,color:#fff;
    class Auth,Course,Lesson,Enroll,Assess,Pay,Prog,Disc,Notif serviceNode;
    
    classDef dbNode fill:#2E2E33,stroke:#666,stroke-width:1px,color:#fff;
    class DB_Auth,DB_Course,DB_Lesson,DB_Enroll,DB_Assess,DB_Pay,DB_Prog,DB_Disc,DB_Notif dbNode;
```

---

## 🗂️ 2. Microservice Profiles & Responsibilities

The system consists of **10 decoupled service nodes**:

| Service Name | Port | Context Path Route | Main Responsibilities |
| :--- | :--- | :--- | :--- |
| **API Gateway** | `8080` | `/` | Dynamic routing, central JWT parsing/bypassing, global CORS config, Swagger Aggregator console. |
| **Auth Service** | `8081` | `/api/auth/**` | User authentication, user registration, JWT generation, password encryption, role management. |
| **Course Service** | `8082` | `/api/courses/**` | Course creation, management, categories, filters, details, instructor assignment. |
| **Lesson Service** | `8083` | `/api/lessons/**` | Curriculum layout, modules, lessons, course-lesson mapping. |
| **Enrollment Service**| `8084` | `/api/enrollments/**`| Handles student subscriptions, enrollment statuses, active-course counters. |
| **Assessment Service**| `8085` | `/api/quizzes/**` | Quiz creations, questions, answers, grades, test assessments. |
| **Payment Service** | `8086` | `/api/payments/**` | Purchase logging, transaction history, order processing. |
| **Progress Service** | `8087` | `/api/progress/**` | Lessons completion checkouts, overall percentage calculation for student dashboards. |
| **Discussion Service**| `8088` | `/api/discussions/**`| Forum interactions, student QA, replies, comments on courses. |
| **Notification Service**| `8089`| `/api/notifications/**`| In-app alert buffers, email dispatches, registration & enrollment notification triggers. |

---

## 🛡️ 3. Authentication Flow (JWT-Based SSO)

The system leverages **State-free JWT validation**. 
1. The **Auth Service** generates a JWT containing standard claims (email, role, full-name).
2. All subsequent requests go through the **API Gateway**, which decodes and validates the signature of the token against a shared `jwt.secret`.
3. If valid, the gateway forwards the request down to the target microservice.

### Mermaid Code: Authentication Sequence Diagram
```mermaid
sequenceDiagram
    autonumber
    actor User as 🌐 Client Browser
    participant Gateway as 🛡️ API Gateway (8080)
    participant Auth as 🔑 Auth Service (8081)
    participant Course as 📚 Course Service (8082)

    User->>Gateway: POST /api/auth/register or /login
    note over Gateway: Bypasses JwtAuthFilter<br/>(Public Route)
    Gateway->>Auth: Forward to Auth Service
    Auth-->>Gateway: Return 200 OK + JWT Bearer Token
    Gateway-->>User: Set User Info & Token in Context/LocalStorage

    User->>Gateway: GET /api/courses/my-dashboard (Header: Authorization = Bearer JWT)
    note over Gateway: JwtAuthFilter intercepts & verifies JWT signature
    alt Signature is Invalid/Expired
        Gateway-->>User: Return 401 Unauthorized
    else Signature is Valid
        Gateway->>Course: Forward request to Course Service
        Course-->>Gateway: Return dashboard response object
        Gateway-->>User: Render course data to browser
    end
```

---

## 🔌 4. Inter-Service Communication Flow

The application relies primarily on **Synchronous REST-based communication** for dependency mapping.

```mermaid
flowchart LR
    %% Main Nodes
    Lesson["📖 Lesson Service"] -->|GET /api/courses/{id}| Course["📚 Course Service"]
    Enroll["✏️ Enrollment Service"] -->|GET /api/courses/{id}| Course
    Assess["📝 Assessment Service"] -->|GET /api/courses/{id}| Course

    style Course fill:#E63946,stroke:#fff,stroke-width:1px,color:#fff
    style Lesson fill:#1A1A1D,stroke:#999,stroke-width:1px,color:#fff
    style Enroll fill:#1A1A1D,stroke:#999,stroke-width:1px,color:#fff
    style Assess fill:#1A1A1D,stroke:#999,stroke-width:1px,color:#fff
```

* **Integration Strategy**: Microservices access parent entities via REST clients (e.g. `RestTemplate` or `WebClient`).
* **Example**:
  When creating a lesson, the `lesson-service` requests `/api/courses/{courseId}` from the `course-service` to confirm that the parent course exists before completing the transaction.

---

## 💾 5. Database Architecture

* **Pattern**: Database-Per-Service.
* **Database Engine**: MySQL Server (`localhost:3306`).
* **Connection Profile**:
  Each service contains a dedicated pool connecting exclusively to its respective schema, keeping database operations isolated:

```
[auth-service]        -->   [mysql:3306 / auth_db]
[course-service]      -->   [mysql:3306 / course_db]
[lesson-service]      -->   [mysql:3306 / lesson_db]
[enrollment-service]  -->   [mysql:3306 / enrollment_db]
[assessment-service]  -->   [mysql:3306 / assessment_db]
[payment-service]     -->   [mysql:3306 / payment_db]
[progress-service]    -->   [mysql:3306 / progress_db]
[discussion-service]  -->   [mysql:3306 / disscussion_db]
[notification-service]-->   [mysql:3306 / notification_db]
```

---

## 📧 6. External Integrations
* **SMTP Server Integration**:
  The **Notification Service** connects to the Google SMTP servers (`smtp.gmail.com:587`) with TLS enabled for automated mail delivery.
  * **Config Parameters**:
    * Host: `smtp.gmail.com`
    * Port: `587` (StartTLS)
    * Username: `harsh.gupta1142@gmail.com`

---

## 🏗️ 7. Recommendations for Production-Ready Architecture

To transform this system into a high-availability, fully resilient production deployment, the following standard Spring Cloud microservices patterns are highly recommended:

```mermaid
mindmap
  root((Production Upgrades))
    Service Discovery
       Eureka Server
       Dynamic Load Balancing
    Configuration
       Central Spring Cloud Config Server
       Secure Vault Secret Manager
    Resilience
       Resilience4j Circuit Breakers
       Rate Limiting on Gateway
    Monitoring
       Micrometer & Prometheus Metrics
       Jaeger / Zipkin Distributed Tracing
       ELK Stack for Centralized Logs
    Async Messaging
       Apache Kafka
       RabbitMQ
```

### 1. Service Discovery & Registry (Spring Cloud Eureka)
* **Current state**: Services connect via hardcoded static URLs in application properties (e.g., `http://localhost:8082`).
* **Upgrade**: Add an **Eureka Server** on port `8761`. Microservices register dynamically as registry clients. This makes microservices self-healing and allows automated scaling without config rewrites.

### 2. Async Event-Driven Communication (Apache Kafka or RabbitMQ)
* **Current state**: Inter-service communication is synchronous HTTP. If the `course-service` drops, lesson creation or enrollments fail instantly.
* **Upgrade**: Use an event broker (e.g., Kafka or RabbitMQ) to decouple transactional processes:
  * *Example*: When an enrollment occurs, `enrollment-service` publishes a `student.enrolled` event. The `notification-service` consumes the event asynchronously to dispatch an email without blocking the student's request thread.

### 3. Centralized Configuration Management
* **Upgrade**: Add a **Spring Cloud Config Server** backed by a private Git repository to secure passwords, connection strings, and secret keys across all 10 services in one single source of truth.
