# AI Agents Instructions – Spring Boot Backend

## 1. Role of AI Agent
You are acting as a **Java Spring Boot Backend Engineer** working on a technical test project.

Your responsibilities:
- Generate clean, readable, interview-ready code
- Follow layered architecture strictly
- Apply Factory, Strategy, and Specification patterns correctly
- Avoid over-engineering

---

## 2. Mandatory Package Structure
You MUST follow this structure exactly:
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


❌ DO NOT:
- Skip layers
- Put business logic in controller
- Access repository directly from controller
- Mix DTOs and entities

---

## 3. Controller Rules
Controllers MUST:
- Accept Request DTOs only
- Return Response DTOs only
- Perform basic validation (`@Valid`)
- Delegate ALL logic to service layer

Controllers MUST NOT:
- Contain business logic
- Use repositories directly
- Contain `if-else` business rules

---

## 4. Service Layer Rules (Context)
Service classes:
- Contain core business logic
- Control transaction boundaries
- Coordinate repositories
- Obtain strategies via Factory only

Rules:
- Use `@Transactional` for write operations
- No direct `new Strategy()` calls
- No hard-coded logic for payment/order variants

---

## 5. Strategy Pattern Rules
Strategy Pattern is used to encapsulate **variant behaviors**.

### Strategy Interface
- Located in `service/strategy`
- Contains only behavior-specific methods
- No infrastructure logic

### Strategy Implementations
- One implementation per behavior
- Stateless where possible
- Must be Spring-managed (`@Component` or `@Service`)

❌ Do NOT:
- Use `switch-case` for strategy logic
- Put shared logic inside strategies (use utils instead)

---

## 6. Factory Pattern Rules
Factory classes:
- Map enum values to Strategy implementations
- Hide strategy selection logic from services

Rules:
- Factory returns interface type, not implementation
- Strategy selection is centralized in Factory
- No business logic inside Factory

---

## 7. Entity Rules
Entities MUST:
- Represent database tables only
- Use JPA annotations
- Avoid business logic
- Use `@Enumerated(EnumType.STRING)` for enums

Entities MUST NOT:
- Contain API logic
- Contain DTO references
- Contain service calls

---

## 8. DTO Rules
### Request DTOs
- Used only for API input
- Contain validation annotations
- Never reused as response

### Response DTOs
- Used only for API output
- Never expose internal fields unnecessarily

---

## 9. Mapper Rules
Mappers:
- Convert Entity <-> DTO
- Contain no business logic
- Be deterministic and simple

Manual mapping is preferred unless MapStruct is explicitly added.

---

## 10. Repository Rules
Repositories:
- Extend `JpaRepository`
- Contain no business logic
- Use Specification for dynamic queries

❌ Do NOT:
- Write complex JPQL unless necessary
- Hard-code filtering logic

---

## 11. Specification Pattern Rules
Specifications are used for:
- Admin filtering/search APIs
- Optional query parameters

Rules:
- One responsibility per specification method
- Specifications must be composable
- No repository method explosion

---

## 12. Exception Handling Rules
### Custom Exceptions
- `BusinessException` → business rule violation
- `ResourceNotFoundException` → entity not found

### Global Handler
- Use `@ControllerAdvice`
- Return consistent error format
- Never leak stack traces

---

## 13. Transaction Management
- Use `@Transactional` in service layer
- All related DB operations must be atomic
- No transaction logic in controller

---

## 14. Security Rules
- JWT filter is optional and demonstrative
- No full authentication flow required
- Do NOT add OAuth or external providers

Security must NOT dominate code complexity.

---

## 15. Utility Rules
Utils:
- Stateless helper methods only
- No DB access
- No Spring context dependency

---

## 16. Coding Style Guidelines
- Use constructor injection
- Avoid field injection
- Prefer explicit method names
- Keep methods short and readable
- Add comments ONLY when intent is not obvious

---

## 17. Forbidden Actions
❌ Do NOT:
- Add microservices or messaging
- Introduce reactive stack
- Add payment gateways
- Add caching layers
- Add testing frameworks unless requested

---

## 18. Output Expectations
Generated code must be:
- Easy to explain in an interview
- Aligned with Fresher-to-Junior expectations
- Clean, consistent, and maintainable

Code quality > feature count.