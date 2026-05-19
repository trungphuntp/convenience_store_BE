# Project Context – Convenience Store Backend (Spring Boot)

## 1. Project Overview
This is a **Java Spring Boot backend application** for a **Convenience Store Ordering System**, built as part of a technical test.

The system supports:
- Admin product management (CRUD)
- User product browsing
- Order creation
- Admin order viewing

The backend exposes REST APIs consumed by a Next.js + Tailwind frontend.
Database: MySQL.

---

## 2. Tech Stack
- Java 17+
- Spring Boot
- Spring Web
- Spring Data JPA
- MySQL
- Lombok
- Swagger OpenAPI
- (Optional) Spring Security with JWT filter

---

## 3. Architecture Principles
This project follows:
- Layered architecture
- SOLID principles
- Separation of concerns
- DTO-based API design (no entity exposure)

Key patterns used:
- **Strategy Pattern**
- **Factory Pattern**
- **Specification Pattern**
- **Mapper Pattern**
- **Global Exception Handling**

---

## 4. Package Structure (STRICT)
com.project.payment
├─ config/                         # Cấu hình hệ thống
│  ├─ SecurityConfig.java
│  ├─ WebConfig.java
│  └─ SwaggerConfig.java
│
├─ controller/                     # REST Controllers
│  └─ PaymentController.java
│
├─ request/                        # Request DTO (input)
│  └─ PaymentRequest.java
│
├─ dto/                            # Response DTO (output)
│  └─ PaymentResponse.java
│
├─ entity/                         # JPA Entities
│  └─ Payment.java
│
├─ repository/                     # JPA Repository
│  └─ PaymentRepository.java
│
├─ service/                        # Business logic (Context)
│  ├─ PaymentService.java
│  └─ strategy/                    # Strategy Pattern
│     ├─ PaymentStrategy.java
│     ├─ PaypalPaymentStrategy.java
│     └─ MomoPaymentStrategy.java
│
├─ factory/                        # Factory Pattern
│  └─ PaymentStrategyFactory.java
│
├─ enums/                          # Domain enums
│  └─ PaymentMethod.java
│
├─ mapper/                         # Map Entity <-> DTO
│  └─ PaymentMapper.java
│
├─ specification/                  # Dynamic query (JPA Specification)
│  └─ PaymentSpecification.java
│
├─ exception/                      # Custom exceptions & handler
│  ├─ BusinessException.java
│  ├─ ResourceNotFoundException.java
│  └─ GlobalExceptionHandler.java
│
├─ filter/                         # Custom filters (JWT, logging…)
│  └─ JwtAuthenticationFilter.java
│
├─ utils/                          # Reusable helper methods
│  ├─ DateUtils.java
│  └─ SecurityUtils.java
│
└─ PaymentApplication.java


⚠️ AI MUST respect this structure.
Do NOT collapse layers or move responsibilities across packages.

---

## 5. Layer Responsibilities

### Controller
- Handle HTTP request/response
- Validate request body
- Delegate business logic to service
- Never contain business logic

### Service (Context)
- Core business logic
- Transaction management
- Select appropriate Strategy via Factory
- Coordinate repository calls

### Strategy Pattern
Used to encapsulate **variant business behaviors**.

Example usage:
- Different payment methods (MOMO, PAYPAL)
- (Future) Different order pricing strategies

Rules:
- `PaymentStrategy` is an interface
- Each implementation handles ONE behavior
- No `if-else` in service for strategy logic

---

## 6. Factory Pattern
`PaymentStrategyFactory` is responsible for:
- Mapping `PaymentMethod` enum to correct `PaymentStrategy`
- Centralizing strategy creation logic

Service layer MUST obtain strategy ONLY via Factory.

---

## 7. Domain Design Rules

### Entity Rules
- Use JPA annotations only
- No business logic inside entities
- Relationships must be explicit (`@ManyToOne`, `@OneToMany`)
- Use `@Enumerated(EnumType.STRING)` for enums

### DTO Rules
- Request DTOs represent client input only
- Response DTOs represent API output only
- Never reuse entity as response

---

## 8. Mapper Rules
- Mapper converts between Entity and DTO
- Mapper contains NO business logic
- Manual mapping is acceptable (MapStruct optional)

---

## 9. Specification Pattern
Used for:
- Dynamic filtering
- Admin search APIs
- Optional query parameters

Rules:
- Specifications must be composable
- No query logic inside repository interfaces

---

## 10. Exception Handling

### Custom Exceptions
- `BusinessException` → domain/business rule violation
- `ResourceNotFoundException` → entity not found

### Global Exception Handler
- Use `@ControllerAdvice`
- Return consistent error response
- Never expose stack trace to client

---

## 11. Transaction Rules
- Service methods modifying data must use `@Transactional`
- Order creation must be atomic
- Stock update and order creation happen in one transaction

---

## 12. Security Scope
- JWT filter exists for demonstration
- No full authentication flow required
- Admin/user separation may be role-based or route-based
- Security is NOT the main focus of this test

---

## 13. Coding Rules for AI Assistance

When generating code:
- Follow package structure exactly
- Prefer readability over cleverness
- Avoid premature optimization
- Use meaningful method and variable names
- Do not introduce unnecessary frameworks or libraries
- Write code that is easy to explain in an interview

---

## 14. Non-goals
- Payment gateway integration
- External services
- Event-driven architecture
- Microservices
- Performance tuning

---

## 15. Interview Readiness
All code must be explainable:
- Why Strategy Pattern?
- Why Factory Pattern?
- Why DTO instead of Entity?
- Why Specification instead of custom queries?

Code clarity > feature quantity.