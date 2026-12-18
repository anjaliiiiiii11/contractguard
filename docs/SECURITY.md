# Security

Implemented in the identity milestone:

- Passwords are BCrypt-hashed. Registration requires at least 12 characters and limits BCrypt input to 72 UTF-8 bytes.
- Access tokens are 15-minute HS256 JWTs. `JWT_SECRET` must be Base64 for at least 32 random bytes and is never stored in source.
- Refresh tokens are cryptographically random opaque values. Only SHA-256 hashes are stored. Refresh rotates the token; replay of a revoked token revokes active sessions for that account.
- Refresh token is sent only in an HTTP-only, SameSite=Strict cookie scoped to `/api/v1/auth`; deployments must set `REFRESH_COOKIE_SECURE=true` behind HTTPS.
- Refresh and logout requests require a custom intent header to prevent cross-site form submission.
- Organization membership is checked in backend services for every organization/project request. Project changes require OWNER or ADMIN; the API does not trust frontend organization IDs.
- API errors do not include persistence details or password hashes.

Still pending: authentication rate limiting (including trusted proxy IP handling), automated MySQL-backed integration execution, and broader security review. Upload validation, external `$ref` protections, webhook signature checks, and integration-secret encryption belong to later milestones.
