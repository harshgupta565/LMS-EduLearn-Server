# EduLearn LMS Microservices — Swagger (SpringDoc OpenAPI) Integration Guide

This guide details the integration and configuration of **Swagger (SpringDoc OpenAPI)** across all the microservices of the EduLearn LMS system. 

The integration has been designed with **production-grade best practices**, implementing a **unified Swagger UI aggregator** at the API Gateway level. This allows developers to view and interact with the endpoints of all 9 microservices from a single user interface.

---

## 🏗️ Architecture & Flow Overview

```mermaid
flowchart TD
    Client["🌐 Client Browser (Swagger UI /swagger-ui.html)"] -->|Requests UI & Docs| Gateway["🛡️ api-gateway (Port 8080)"]
    Gateway -->|Bypasses JWT for Swagger| GatewayFilter["JwtAuthFilter (Permit All Swagger Paths)"]
    
    GatewayFilter -->|Routes to Auth Swagger Docs| AuthSvc["🔑 auth-service (Port 8081)"]
    GatewayFilter -->|Routes to Course Swagger Docs| CourseSvc["📚 course-service (Port 8082)"]
    GatewayFilter -->|Routes to Lesson Swagger Docs| LessonSvc["📖 lesson-service (Port 8083)"]
    GatewayFilter -->|Routes to Enrollment Swagger Docs| EnrollSvc["✏️ enrollment-service (Port 8084)"]
    GatewayFilter -->|Routes to Assessment Swagger Docs| AssessSvc["📝 assessment-service (Port 8085)"]
    GatewayFilter -->|Routes to Payment Swagger Docs| PaySvc["💳 payment-service (Port 8086)"]
    GatewayFilter -->|Routes to Progress Swagger Docs| ProgSvc["📈 progress-service (Port 8087)"]
    GatewayFilter -->|Routes to Discussion Swagger Docs| DiscSvc["💬 discussion-service (Port 8088)"]
    GatewayFilter -->|Routes to Notification Swagger Docs| NotifSvc["🔔 notification-service (Port 8089)"]
```

---

## 🛠️ Step-by-Step Implementation Details

### 1. Maven Dependency Addition
* **Individual Microservices**: Already contain the standard springdoc UI starter webmvc dependency in their respective `pom.xml` files.
* **API Gateway**: Added the `springdoc-openapi-starter-webmvc-ui` dependency to the [api-gateway pom.xml](file:///c:/Users/Win11/Desktop/EduLearn-Backend-dev/EduLearn-Backend-dev/api-gateway/pom.xml) for Hosting the Aggregated Console:
  ```xml
  <dependency>
      <groupId>org.springdoc</groupId>
      <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
      <version>2.5.0</version>
  </dependency>
  ```

### 2. Path Configurations in `application.properties`
Each microservice is configured to expose its Swagger OpenAPI JSON specs under its custom routed API path prefix. This eliminates the need for complex rewrite/filtering rules in the API Gateway, and works out-of-the-box with the Gateway's existing route definitions:

| Microservice | Port | OpenAPI JSON Doc Spec Route |
| :--- | :--- | :--- |
| **api-gateway** | `8080` | Host Console (`/swagger-ui.html`) |
| **auth-service** | `8081` | `/api/auth/v3/api-docs` |
| **course-service** | `8082` | `/api/courses/v3/api-docs` |
| **lesson-service** | `8083` | `/api/lessons/v3/api-docs` |
| **enrollment-service** | `8084` | `/api/enrollments/v3/api-docs` |
| **assessment-service** | `8085` | `/api/quizzes/v3/api-docs` |
| **payment-service** | `8086` | `/api/payments/v3/api-docs` |
| **progress-service** | `8087` | `/api/progress/v3/api-docs` |
| **discussion-service** | `8088` | `/api/discussions/v3/api-docs` |
| **notification-service**| `8089` | `/api/notifications/v3/api-docs` |

### 3. API Gateway Aggregation Settings
The Gateway's configuration has been updated in [application.yml](file:///c:/Users/Win11/Desktop/EduLearn-Backend-dev/EduLearn-Backend-dev/api-gateway/src/main/resources/application.yml) to define all microservices' OpenAPI document URLs under the standard `springdoc.swagger-ui.urls` list:
```yaml
springdoc:
  swagger-ui:
    path: /swagger-ui.html
    urls:
      - name: 1. Auth Service
        url: /api/auth/v3/api-docs
      - name: 2. Course Service
        url: /api/courses/v3/api-docs
      - name: 3. Lesson Service
        url: /api/lessons/v3/api-docs
      - name: 4. Enrollment Service
        url: /api/enrollments/v3/api-docs
      - name: 5. Assessment Service
        url: /api/quizzes/v3/api-docs
      - name: 6. Payment Service
        url: /api/payments/v3/api-docs
      - name: 7. Progress Service
        url: /api/progress/v3/api-docs
      - name: 8. Discussion Service
        url: /api/discussions/v3/api-docs
      - name: 9. Notification Service
        url: /api/notifications/v3/api-docs
```

### 4. Bypassing JWT Security (API Gateway)
To prevent the gateway's custom token filter from rejecting Swagger requests with `401 Unauthorized`, we updated [JwtAuthFilter.java](file:///c:/Users/Win11/Desktop/EduLearn-Backend-dev/EduLearn-Backend-dev/api-gateway/src/main/java/com/edulearn/gateway/filter/JwtAuthFilter.java):
```java
private boolean isPublicPath(String path, String method) {
    // Swagger / OpenAPI endpoints are always public
    if (path.startsWith("/swagger-ui") ||
            path.startsWith("/v3/api-docs") ||
            path.contains("/v3/api-docs") ||
            path.startsWith("/swagger-resources") ||
            path.startsWith("/webjars")) {
        return true;
    }
    // ... other public rules
}
```

### 5. Bypassing Local Security (Individual Microservices)
Each service's local `SecurityConfig.java` has been verified to ensure the Spring Security Filter Chain permits access to Swagger UI resources and api-docs without authentication:
```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers(
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/error"
    ).permitAll()
    .anyRequest().authenticated()
)
```
Additionally, the local `JwtAuthFilter` in each service allows requests to continue down the filter chain if there is no `Authorization` header present, so permitted public paths pass through seamlessly.

### 6. Production OpenAPI Metadata & JWT Scheme
Each service has a dedicated `SwaggerConfig.java` class that configures the standard OpenAPI metadata (Title, Description, Version) and adds global JWT Bearer Security support. 

This enables developers to **Authorize** directly inside the Swagger UI by pasting a JWT Bearer token:
```java
@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI openAPI() {
        final String securitySchemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("EduLearn Auth Service")
                        .description("Handles user registration, login, and profile management")
                        .version("1.0.0"))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
```

---

## 🚀 How to Access & Use Swagger UI

1. Start all individual microservices and the `api-gateway`.
2. Open your browser and navigate to:
   > 🔗 **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**
3. Use the **select definition** dropdown menu in the top right-hand corner of the page to switch between services (e.g., `1. Auth Service`, `2. Course Service`, etc.).
4. To test secured endpoints:
   - Click the **Authorize** button on the right.
   - Paste a valid JWT token (without prefix `Bearer`, as the UI automatically adds it).
   - Test endpoints interactively with real backend database calls!
