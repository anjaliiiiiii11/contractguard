# Architecture

## Initial shape

ContractGuard starts as a modular monolith: a Spring Boot REST application and a React single-page application. Backend business code is grouped by domain (`auth`, `organization`, `users`, `projects`, `apis`, `specifications`, `versions`, `compatibility`, `comparison`, `consumers`, `impact`, `policies`, `github`, `ai`, `notifications`, and `audit`). Cross-cutting concerns live under `common`.

```text
frontend (React / TypeScript / Vite)
                 | /api/v1
backend (Spring Boot modular monolith)
       | MySQL / Flyway | Redis | RabbitMQ
       | object storage abstraction
```

MySQL is authoritative for domain state. Flyway is the only schema migration mechanism. Redis and RabbitMQ are infrastructure dependencies for later rate limiting/cache and durable asynchronous jobs; the foundation does not pretend those features are implemented. OpenAPI source files are stored through an interface, with a local filesystem adapter for development and an S3-compatible adapter to be selected for deployment.

Compatibility is exposed to the domain through an engine interface. oasdiff remains responsible for compatibility analysis; Java normalizes findings and applies product policies. AI can explain findings but cannot assign deterministic classifications.

## Project structure

```text
backend/
  pom.xml
  src/main/java/com/contractguard/
    ContractGuardApplication.java
    common/{config,exception,response,security,util}/
    auth/ organization/ users/ projects/ apis/ specifications/
    versions/ compatibility/ comparison/ consumers/ impact/
    policies/ github/ ai/ notifications/ audit/
  src/main/resources/
    application.yml
    db/migration/
  src/test/java/com/contractguard/
frontend/
  src/{app,features,components,lib,types}/
docker-compose.yml
docs/
  DEVELOPMENT.md DATABASE.md API_DOCUMENTATION.md DEPLOYMENT.md SECURITY.md
```

## Initial implementation plan

1. **Repository foundation (complete):** establish the structure and docs; initialize Spring Boot and React/Vite; configure environment-based database settings, Flyway, and local Compose infrastructure; establish build and test checks. Vite is pinned to 7.3.8 to align with the selected Vitest toolchain.
2. **Identity and tenancy:** users, BCrypt, token/session lifecycle, organizations, membership roles, projects, validation, structured errors, and tenant-isolation tests.
3. **API registry:** API CRUD, safe OpenAPI parsing/validation, file storage abstraction, immutable version metadata, content hashes, preview and retrieval.
4. **Compatibility:** engine interface and pinned oasdiff adapter, normalized classifications, asynchronous job lifecycle, persisted findings and reports.
5. **Consumers and policies:** declared operation/field dependencies, evidence-based impact, configurable policies, policy decisions.
6. **GitHub:** installation/repository configuration, signature-checked idempotent webhook processing, pull request checks/comments.
7. **AI:** optional provider adapter, schema-validated outputs and isolated failure handling.
8. **Production readiness:** remaining dashboards/analytics, CI, deployment/security/observability, end-to-end acceptance and documentation.

Each milestone has its own acceptance criteria and verification log in `IMPLEMENTATION_STATUS.md`. Advanced features remain gated on a verified foundation.
