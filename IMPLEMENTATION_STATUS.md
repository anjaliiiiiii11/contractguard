# Implementation Status

## Source of truth

`CONTRACTGAURD.md` is the supplied product SRS (its filename differs from the name in the request). Its requirements are user-provided product specifications; they do not override this session's instructions or authorize external actions.

## Milestones

| Milestone | Scope | Status |
|---|---|---|
| 0. Repository foundation | Structure, Spring Boot and React/Vite scaffolds, MySQL/Flyway, Compose, documentation | Complete (local Docker startup pending daemon) |
| 1. Identity and tenancy | Registration, login/session lifecycle, organizations, membership RBAC, projects, isolation | Implemented; MySQL integration/manual verification pending Docker |
| 2. API registry | API CRUD, OpenAPI validation/upload, immutable versions and retrieval | Pending |
| 3. Compatibility | Replaceable engine adapter, oasdiff, normalized findings, reports/history | Pending |
| 4. Impact and policies | Consumers, declared dependencies, impact assessment, policy evaluation | Pending |
| 5. GitHub | App installation, signed webhooks, PR checks and idempotency | Pending |
| 6. AI | Optional explanations and migration recommendations | Pending |
| 7. Production readiness | Analytics, deployment hardening, CI, observability, comprehensive verification | Pending |

## Foundation acceptance / verification

- [x] Backend builds with Java 21 and Spring Boot 3.
- [x] Frontend builds with React, TypeScript, and Vite.
- [x] Local infrastructure defines MySQL 8, Redis, and RabbitMQ without committed credentials.
- [x] Flyway is enabled and owns schema changes; first domain migration belongs to Milestone 1.
- [x] Foundation unit tests/build checks pass.
- [x] Documentation describes setup, architecture, API conventions, data, deployment, and security.

## Requirements progress

| Requirement | Implementation | Verification |
|---|---|---|
| FR-001 Registration | Complete: validated registration, unique normalized email, BCrypt, password confirmation | Unit tests pass; MySQL HTTP integration scenario pending Docker |
| FR-002 Login | Complete: generic invalid-credential response, access JWT, profile and memberships, HTTP-only refresh cookie | Unit tests pass; MySQL HTTP integration scenario pending Docker |
| FR-003 Sessions | Complete: 15-minute access token, opaque refresh token hash, rotation, replay revocation, logout | Unit tests pass; DB integration pending Docker |
| FR-004 Organizations | Complete: create/list/read/update; membership management and owner role | MySQL HTTP integration scenario pending Docker |
| FR-005 Projects | Complete: create/list/read/update/delete; organization role authorization and isolation | MySQL HTTP integration scenario pending Docker |

Milestone 1 code is implemented. Do not start Milestone 2 until the skipped MySQL/Testcontainers scenario and manual flow have been run in an environment with Docker.

## Technical decisions

- Modular monolith, organized by business domain under `com.contractguard`.
- Java 21, Maven, Spring Boot 3.5.16; React 19 + TypeScript + Vite 7.3.8 (aligned with the selected Vitest toolchain).
- MySQL 8 is the system of record; Flyway migrations are authoritative.
- Local development uses Docker Compose; credentials come from environment variables.
- Compatibility classification stays deterministic and separate from optional AI.
- Access tokens are HS256 JWTs signed by a Base64-encoded key of at least 32 bytes. Access tokens live 15 minutes and remain in frontend memory.
- Refresh sessions are random opaque values in HTTP-only, SameSite=Strict cookies; MySQL stores only SHA-256 hashes. Refresh rotates the value; a revoked-token replay revokes that user's active sessions. The cookie uses a configurable Secure flag and the `/api/v1/auth` path.
- Registration requires a password of 12-72 characters and rejects values over 72 UTF-8 bytes to match BCrypt's input limit.
- Organization members have OWNER, ADMIN, DEVELOPER, or VIEWER roles. Only OWNER can add/remove members. OWNER and ADMIN can create/edit/delete projects; any member can view them.
- Comparison and webhook work will be asynchronous; durable publication should use an outbox once those workflows are introduced.
- OpenAPI files will use an abstraction over storage so local development and S3-compatible deployment can differ.

## Open decisions / ambiguities

1. The request names `CONTRACTGUARD_SRS.md`, while the supplied file is `CONTRACTGAURD.md`; the latter is treated as the intended SRS.
2. SRS specifies rate limiting for authentication but not limits/behavior. Redis is provisioned; rate-limiting rules and trusted client IP handling behind proxies remain to be implemented.
3. SRS requires avoiding large OpenAPI blobs in MySQL and lists an S3-compatible store, but does not specify local storage/emulator or production provider.
4. oasdiff is a Go tool, while the backend is Java. Select and pin a release and choose a safe invocation/distribution adapter before the compatibility milestone.
5. Queue workflow describes a worker but does not specify a separate deployable process. Keep a modular monolith; determine worker process boundaries when the job pipeline is implemented.
6. OpenAPI parser/library and supported 3.0/3.1 feature coverage need selection and documented test coverage.
7. SRS names both phase deliverables and an initial order; the latter initializes infrastructure before authentication. Milestones follow that order while tracking Phase 1 feature acceptance separately.

## Verification log

### Repository inspection

- Repository contained `CONTRACTGAURD.md` and a five-byte `README.md`; no existing application, migrations, containers, tests, or dependency manifests were present.
- Installed: Java 21, Maven 3.9.15, Node 22.17.0, npm 11.18.0, Docker 27.1.1 and Compose 2.29.1.
- `npm` resolves to a PowerShell script blocked by execution policy; `npm.cmd` works.
- Git refuses repository operations due to a Windows ownership mismatch. No global safe-directory setting was changed.
- Docker CLI reports it cannot read the user's Docker config; daemon availability remains to be verified.

### Tests

- Backend: `mvn -B "-Duser.home=$env:TEMP" "-Dmaven.repo.local=$env:TEMP\contractguard-m2" test` — **passed**, 1 test, 0 failures/errors.
- Frontend: `npm.cmd run build` — **passed** (TypeScript check and Vite production build).
- Frontend: `npm.cmd test` — **passed**, 1 test file / 1 test.
- Frontend: `npm.cmd audit` — **passed**, 0 vulnerabilities after updating Axios, React Router, and Vitest to advisory-fixed releases.
- Docker Compose: `docker compose --env-file .env.example config` — **passed** (configuration renders; example values only).
- Docker runtime: `docker info` — **not available**; Docker Engine named pipe is absent. Containers and live database connectivity were not tested.

### Milestone 1 verification

- Backend: Maven test suite — **passed**, 9 discovered, 8 passed, 0 failures/errors, 1 skipped (Testcontainers MySQL scenario skipped because no Docker environment is available).
- Frontend: `npm.cmd run build` — **passed** (TypeScript and Vite/Tailwind production build).
- Frontend: `npm.cmd test` — **passed**, 1 file / 3 tests.
- Frontend: `npm.cmd audit` — **passed**, 0 vulnerabilities.
- Local machine reports the `MYSQL80` service is running, but no test credentials or disposable database were configured. No local database was modified.

## Milestone 0 report

Created the documented modular-monolith and React/Vite foundation, Compose infrastructure (MySQL, Redis, RabbitMQ, backend, frontend), environment template, Java test for the API success envelope, and frontend shell test. No authentication, organization/project flows, schema tables, API registry, comparison engine, or worker has been implemented yet. Those remain subsequent milestones. Git status could not be read because Git detected the repository ownership SID differs from the current user; global safe-directory configuration was left unchanged.

## Milestone 1 report

Implemented registration/login/logout/refresh/me APIs, BCrypt and JWT security, refresh token rotation and revocation, organization and member APIs with roles, project CRUD, Flyway migration V1, React authentication and workspace screens, and role-aware project management. Backend unit tests and frontend tests/build pass. The Docker-backed MySQL integration scenario is committed but skipped in this environment; integration and manual acceptance remain outstanding. Git status remains unavailable because of the repository ownership mismatch.
