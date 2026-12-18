# API documentation

The REST API uses `/api/v1`, JSON DTOs, and a consistent envelope. Success responses use `success`, `message`, `data`, and UTC `timestamp`. Errors use `success`, `message`, `errorCode`, `details`, and `timestamp`. Centralized exception handling maps validation, authorization, missing-resource, conflict, and unexpected errors to the SRS status codes.

Implemented endpoints:

| Method and path | Purpose | Access |
|---|---|---|
| `POST /auth/register` | Create account; request has `fullName`, `email`, `password`, `passwordConfirmation` | Public |
| `POST /auth/login` | Authenticate; returns access token/profile and sets an HTTP-only refresh cookie | Public |
| `POST /auth/refresh` | Rotate refresh cookie and issue access token; requires `X-ContractGuard-Refresh: 1` | Refresh cookie |
| `POST /auth/logout` | Revoke current refresh session and clear cookie; requires the refresh intent header | Refresh cookie |
| `GET /auth/me` | Return current profile and organization memberships | Bearer access token |
| `POST /organizations` | Create organization; caller becomes OWNER | Authenticated |
| `GET /organizations` | List caller's organizations | Authenticated |
| `GET /organizations/{organizationId}` | Get a member organization | Member |
| `PUT /organizations/{organizationId}` | Update organization details | OWNER/ADMIN |
| `GET /organizations/{organizationId}/members` | List members | Member |
| `POST /organizations/{organizationId}/members` | Add existing account by email and role | OWNER |
| `DELETE /organizations/{organizationId}/members/{userId}` | Remove a non-owner member | OWNER |
| `POST /projects` | Create a project with `organizationId`, `name`, optional `description` | OWNER/ADMIN |
| `GET /projects?organizationId={id}` | List organization projects; omit ID to list across memberships | Member |
| `GET /projects/{projectId}` | Read project | Member |
| `PUT /projects/{projectId}` | Update project name/description | OWNER/ADMIN |
| `DELETE /projects/{projectId}` | Delete project | OWNER/ADMIN |

JWT access tokens expire after 900 seconds by default. Refresh cookies are HTTP-only, SameSite Strict, scoped to `/api/v1/auth`, and Secure in deployments that set `REFRESH_COOKIE_SECURE=true`. The full endpoint inventory remains in `CONTRACTGAURD.md`, section 8.
