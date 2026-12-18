# Development

## Prerequisites

- Java 21 and Maven 3.6.3 or newer.
- Node.js 22 or newer and npm (use `npm.cmd` in PowerShell if script execution blocks `npm.ps1`).
- Docker Desktop with Compose v2.

## Start local infrastructure

Copy `.env.example` to `.env`, replace the example database/RabbitMQ passwords and JWT key with locally generated values, then run `docker compose up --build`. To create a signing key in PowerShell, run `[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))`. Services and health endpoints will be documented as they become available. Never use example values outside local development.

Backend commands (from `backend/`):

```powershell
mvn.cmd "-Duser.home=$env:TEMP" "-Dmaven.repo.local=$env:TEMP\contractguard-m2" test
mvn.cmd "-Duser.home=$env:TEMP" "-Dmaven.repo.local=$env:TEMP\contractguard-m2" spring-boot:run
```

The Maven commands above use a writable temporary local repository because this Windows environment reports `C:\` as Java's user home. On a normal development machine, `mvn test` and `mvn spring-boot:run` are sufficient.

Frontend commands (from `frontend/`):

```powershell
npm.cmd ci
npm.cmd run dev
npm.cmd run build
```

The Vite dev server proxies `/api` to `http://localhost:8080`. In Docker, Nginx proxies the same API path to the backend, so the refresh cookie stays same-origin. The application uses an in-memory access token; page reload restores the session through the refresh cookie.

## Project workflow

Work one milestone at a time. Before moving on, run the milestone's requested unit/integration/build checks, fix failures, update `IMPLEMENTATION_STATUS.md`, and document any deviation from `CONTRACTGAURD.md`.
