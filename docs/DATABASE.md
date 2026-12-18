# Database

MySQL 8 is the primary relational database. Schema changes are versioned under `backend/src/main/resources/db/migration` and applied by Flyway; Hibernate must not create or alter production schema. Store timestamps in UTC. Use foreign keys, tenant-aware indexes, transactions, and immutable API-version rows. Large OpenAPI documents belong in object storage rather than MySQL.

Flyway migration `V1__identity_and_tenancy.sql` creates `users`, `organizations`, `organization_members`, `projects`, and `refresh_sessions`. Email is case-insensitive/unique, organization membership is unique per organization/user pair, and project names are unique within an organization. Foreign keys do not cascade deletes. Refresh session values are never stored directly; only their SHA-256 hashes are persisted. JPA schema generation is set to `validate`.
