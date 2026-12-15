# KnowledgeBlindspot Architecture

## Current implementation

- Spring Boot 4 application using Java 21.
- Maven wrapper is included.
- Dependencies include Spring Web MVC, Spring Data JPA, Spring Security, Bean Validation, and MySQL.
- JWT authentication uses signed Bearer tokens and BCrypt password hashing.
- Flyway manages production schema migrations; H2 is used for tests.
- The application exposes `GET /api/health`, subject and concept APIs, and JWT authentication APIs.
- Assessment APIs cover assessment retrieval, attempt start, answer submission, score calculation and history.
- The intelligence engine records mismatch, repeated-error, transfer-failure and inconsistent-understanding evidence.
- Blindspot diagnosis uses configurable/evidence scoring: multiple evidence sources are aggregated, capped at 1.0, and classified only when enough evidence types and observations meet the 0.60 threshold.
- Diagnosis is heuristic and not a definitive psychological or mastery assessment.
- Spring Security permits the health endpoint while requiring authentication for other routes.
- Tests use an embedded H2 database so application context tests do not require MySQL.

## Planned structure

- `com.knowledgeblindspot` - application entry point.
- `com.knowledgeblindspot.domain` - domain entities and value objects.
- `com.knowledgeblindspot.repository` - JPA repository interfaces.
- `com.knowledgeblindspot.service` - application and domain services.
- `com.knowledgeblindspot.controller` - REST API controllers.
- `com.knowledgeblindspot.dto` - API request and response models.

## Runtime configuration

- Production datasource configuration is intentionally not committed without environment-specific values.
- Test configuration uses H2 in-memory storage.

## Assessment intelligence flow

1. A learner starts an assessment attempt.
2. Each answer stores the selected option, correctness, confidence and timestamp.
3. Submission calculates correctness count and percentage.
4. The intelligence service retrieves concept mappings and learner history.
5. Repeated wrong answers, confidence mismatches, scenario transfer failures and inconsistent evidence are stored.
6. A potential blindspot requires multiple evidence observations and a score threshold; one incorrect answer is insufficient.
7. Diagnostic questions examine the suspected concept and transitive prerequisites without repeating previously asked questions.
