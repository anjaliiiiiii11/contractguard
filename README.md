# ContractGuard

ContractGuard is an API compatibility and governance platform. This repository is being implemented incrementally against [the product SRS](CONTRACTGAURD.md).

## Current status

The repository foundation and identity/tenancy code are implemented. MySQL-backed integration verification is pending because Docker is unavailable in the current environment. See [IMPLEMENTATION_STATUS.md](IMPLEMENTATION_STATUS.md) for progress and test results.

## Planned repository layout

```text
backend/          Spring Boot modular monolith (Java 21, Maven)
frontend/         React, TypeScript, and Vite
docker-compose.yml Local Docker Compose infrastructure
docs/             Architecture, database, API, development, deployment, and security notes
```

## Local development

Requirements: Java 21, Maven 3.6.3+, Node.js 22+, npm, and Docker Compose.
Copy `.env.example` to `.env`, adjust local values if needed, then run `docker compose up --build`.
See [DEVELOPMENT.md](docs/DEVELOPMENT.md) for setup and verification instructions.

The application is not yet feature-complete. API registration, OpenAPI versioning, comparison, consumers, policies, and integrations remain pending; see `IMPLEMENTATION_STATUS.md` for details.
