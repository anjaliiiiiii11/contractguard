CONTRACTGUARD
Master Software Requirements Specification (SRS), Product Requirements Document (PRD) & Technical Implementation Blueprint
Product: ContractGuard – API Compatibility Intelligence Platform
Document Version: 1.0
Status: Development Specification
Target Audience: OpenAI Codex, Software Developers, Engineering Teams
Primary Objective: Build a production-quality developer platform that detects breaking API changes, identifies affected consumers and prevents incompatible API releases.
________________________________________
1. PRODUCT OVERVIEW
1.1 Product Vision
ContractGuard is a developer-focused API compatibility and governance platform that helps software engineering teams identify potentially breaking API changes before they reach production.
The platform compares different versions of OpenAPI specifications, detects incompatible modifications, maps API dependencies, evaluates compatibility policies and integrates with GitHub pull requests to prevent unsafe API releases.
It also provides AI-assisted explanations and migration recommendations.
1.2 Problem Statement
Modern software applications frequently consist of multiple backend services, frontend applications, mobile applications and third-party API consumers.
These applications communicate through APIs.
When a backend developer modifies an API, seemingly minor changes can break dependent applications.
Examples include:
•	Removing an existing response field.
•	Renaming an API property.
•	Changing a field's data type.
•	Removing an endpoint.
•	Changing an optional request field into a required field.
•	Removing an enum value.
•	Changing authentication requirements.
•	Modifying response structures.
These changes can introduce production failures when dependent applications are not updated accordingly.
Existing development workflows do not always provide sufficient visibility into the compatibility impact of API changes.
1.3 Proposed Solution
ContractGuard provides a centralized platform for:
1.	Registering and managing APIs.
2.	Uploading and maintaining OpenAPI specifications.
3.	Managing immutable API versions.
4.	Comparing API specifications.
5.	Detecting breaking and non-breaking changes.
6.	Identifying potentially affected API consumers.
7.	Enforcing configurable compatibility policies.
8.	Integrating compatibility checks into GitHub pull requests.
9.	Generating AI-assisted explanations and migration recommendations.
10.	Maintaining compatibility reports and audit history.
1.4 Target Users
•	Backend developers.
•	Frontend developers.
•	Software architects.
•	DevOps engineers.
•	Engineering managers.
•	API platform teams.
•	Organizations maintaining multiple microservices.
1.5 Product Objectives
The initial product must:
•	Detect breaking API changes accurately.
•	Provide understandable compatibility reports.
•	Reduce manual API review efforts.
•	Integrate with existing GitHub workflows.
•	Support multiple projects and organizations.
•	Provide reliable asynchronous processing.
•	Offer useful consumer impact analysis.
•	Be deployable as a real SaaS application.
________________________________________
2. PRODUCT SCOPE
2.1 MVP Features – Mandatory
The first functional release must include:
1.	User registration and authentication.
2.	Organization and project management.
3.	API registry.
4.	OpenAPI specification upload.
5.	API version management.
6.	OpenAPI validation.
7.	Specification comparison.
8.	Breaking-change detection.
9.	Change classification.
10.	Compatibility reports.
11.	Comparison history.
12.	Consumer registration.
13.	Basic consumer impact analysis.
14.	Compatibility policies.
15.	GitHub App integration.
16.	GitHub pull request checks.
17.	Dashboard and reporting.
18.	Docker-based deployment.
19.	Automated tests.
2.2 Advanced Features
Implement after the MVP is stable:
•	AI-assisted change explanations.
•	AI migration recommendations.
•	Dependency graph visualization.
•	RabbitMQ-based asynchronous processing.
•	Redis caching.
•	Advanced compatibility policies.
•	Notifications.
•	Advanced analytics.
•	Multiple compatibility profiles.
•	Team-level collaboration.
2.3 Out of Scope for Initial Release
Do not implement these initially:
•	Full API runtime monitoring.
•	Automatic modification of customer source code.
•	Automatic merging of pull requests.
•	Kubernetes-based deployment.
•	A custom programming-language compiler.
•	Automatic reverse engineering of arbitrary APIs.
•	Support for every API description format.
•	Automatic deployment of backend applications.
Initial specification support must focus on OpenAPI 3.0 and 3.1.
________________________________________
3. TECHNOLOGY STACK
Use the following technology stack consistently throughout the project.
3.1 Frontend
Technology	Purpose
React	Frontend framework
Vite	Build tool
JavaScript or TypeScript	Frontend development; prefer TypeScript
Tailwind CSS	Styling
React Router	Navigation
TanStack Query	Server state management
Axios	HTTP requests
Recharts	Analytics visualizations
React Flow	Dependency graph visualization
Monaco Editor	OpenAPI specification viewer
React Hook Form	Form management
Zod	Client-side validation
3.2 Backend
Technology	Purpose
Java 21	Programming language
Spring Boot 3.x	Backend framework
Spring Web	REST APIs
Spring Security	Authentication and authorization
Spring Data JPA	Database operations
Hibernate	ORM
Spring Validation	Input validation
Spring WebSocket	Real-time notifications
Spring AMQP	RabbitMQ integration
Spring Data Redis	Redis integration
Spring Actuator	Application monitoring
Maven	Dependency management
Flyway	Database migrations
JUnit 5	Testing
Mockito	Mocking
Testcontainers	Integration testing
3.3 Database and Infrastructure
Technology	Purpose
MySQL 8	Primary database
Redis	Caching and idempotency
RabbitMQ	Asynchronous event processing
Docker	Containerization
Docker Compose	Local infrastructure
GitHub Actions	CI/CD
S3-compatible storage	OpenAPI specification storage
3.4 API Compatibility Engine
Use:
•	OpenAPI Parser for specification parsing and validation.
•	oasdiff as the primary compatibility comparison engine.
•	A custom Java compatibility adapter.
•	Custom rules for consumer-specific compatibility evaluation.
Do not attempt to implement a complete OpenAPI comparison engine from scratch.
Pin a tested oasdiff release and document its version.
Keep the comparison engine replaceable through an interface.
3.5 AI Integration
Use an external LLM API through a dedicated backend integration layer.
AI must be optional.
AI is responsible for explanations and migration recommendations, not deterministic compatibility classification.
________________________________________
4. SYSTEM ARCHITECTURE
4.1 Architecture Style
Use a modular monolith architecture initially.
Separate business modules logically.
Use asynchronous processing for compatibility analysis and GitHub webhook workflows.
Do not create unnecessary microservices during the MVP.
4.2 High-Level Architecture
                    USERS
                      |
                      v
             REACT + VITE FRONTEND
                      |
                      v
              SPRING BOOT BACKEND
                      |
          +-----------+------------+
          |           |            |
          v           v            v
      SECURITY     BUSINESS     GITHUB APP
                    MODULES
                      |
          +-----------+------------+
          |           |            |
          v           v            v
        MYSQL       REDIS       RABBITMQ
                                  |
                                  v
                         BACKGROUND WORKERS
                                  |
                     +------------+-----------+
                     |            |           |
                     v            v           v
                 OPENAPI       OASDIFF       IMPACT
                 PARSER        ENGINE       ANALYZER
                                  |
                                  v
                           COMPATIBILITY
                              REPORT
                                  |
                       +----------+---------+
                       |                    |
                       v                    v
                  AI ANALYSIS          GITHUB CHECK
                       |                    |
                       v                    v
                  RECOMMENDATIONS       PULL REQUEST
4.3 Backend Modules
Organize backend code by business domain.
backend/
└── src/main/java/com/contractguard/
    |
    ├── auth/
    ├── organization/
    ├── users/
    ├── projects/
    ├── apis/
    ├── specifications/
    ├── versions/
    ├── compatibility/
    ├── comparison/
    ├── consumers/
    ├── impact/
    ├── policies/
    ├── github/
    ├── ai/
    ├── notifications/
    ├── audit/
    |
    ├── common/
    │   ├── config/
    │   ├── exception/
    │   ├── security/
    │   ├── response/
    │   ├── validation/
    │   └── util/
    |
    └── ContractGuardApplication.java
Each business module should contain its own:
•	Controller.
•	Service.
•	Repository.
•	DTOs.
•	Entity classes.
•	Validators.
•	Mapper classes where appropriate.
Avoid putting all controllers, services and entities into generic shared packages.
Use interfaces where they provide genuine architectural value.
________________________________________
5. USER ROLES AND AUTHORIZATION
Implement organization-level role-based access control.
5.1 Roles
OWNER
•	Create and delete organizations.
•	Manage members.
•	Configure integrations.
•	Manage billing settings when introduced.
•	Manage projects.
•	Manage compatibility policies.
•	View all organization resources.
ADMIN
•	Manage projects.
•	Register APIs.
•	Manage API consumers.
•	Configure compatibility policies.
•	Manage GitHub integration.
•	View reports.
DEVELOPER
•	Register APIs.
•	Upload specifications.
•	Run comparisons.
•	View reports.
•	Register consumers.
•	Generate AI explanations.
VIEWER
•	Read-only access.
•	View APIs.
•	View versions.
•	View reports.
•	View compatibility findings.
5.2 Security Requirements
•	JWT-based authentication.
•	BCrypt password hashing.
•	Short-lived access tokens.
•	Secure refresh token management.
•	Role-based endpoint authorization.
•	Organization-level data isolation.
•	Server-side ownership validation.
•	No exposure of password hashes or integration secrets.
•	Secure logout and token revocation.
•	Rate limiting on authentication endpoints.
Every organization-scoped operation must validate the authenticated user's membership in the relevant organization.
Never trust organization IDs provided by the frontend without authorization checks.
________________________________________
6. FUNCTIONAL REQUIREMENTS
MODULE 1: AUTHENTICATION
FR-001: User Registration
Users must be able to register using:
•	Full name.
•	Email address.
•	Password.
•	Password confirmation.
Requirements:
•	Validate email format.
•	Enforce password requirements.
•	Prevent duplicate accounts.
•	Hash passwords using BCrypt.
•	Return a structured success response.
FR-002: Login
Users must be able to authenticate using email and password.
The backend must return:
•	Access token.
•	Refresh token or secure refresh session.
•	User profile.
•	Organization membership information.
FR-003: Session Management
Implement:
•	Access token expiration.
•	Refresh token rotation.
•	Logout.
•	Invalid token handling.
•	Authentication middleware.
________________________________________
MODULE 2: ORGANIZATION AND PROJECT MANAGEMENT
FR-004: Organization Creation
Users can create organizations.
An organization contains:
•	Name.
•	Description.
•	Owner.
•	Creation date.
•	Members.
FR-005: Project Management
Users can:
•	Create projects.
•	Update project details.
•	Delete projects.
•	List projects.
•	View project details.
Each project belongs to exactly one organization.
A project can contain multiple APIs and API consumers.
________________________________________
MODULE 3: API REGISTRY
FR-006: Register API
Users can register APIs using:
•	API name.
•	Description.
•	Project.
•	Base URL.
•	Environment.
•	API type.
•	Optional tags.
FR-007: API Management
Users can:
•	View registered APIs.
•	Edit API details.
•	Archive APIs.
•	View API history.
•	View associated consumers.
•	View associated compatibility reports.
FR-008: OpenAPI Upload
Support:
•	YAML specifications.
•	JSON specifications.
Requirements:
•	Validate file extension and content.
•	Enforce configurable file-size limits.
•	Validate OpenAPI 3.0 and 3.1.
•	Reject malformed specifications.
•	Reject unsupported versions with clear errors.
•	Calculate SHA-256 hash.
•	Prevent duplicate version uploads when content is unchanged.
•	Store the original specification.
•	Save file metadata in MySQL.
Never trust file extensions alone.
Validate the actual content.
Support safe internal $ref resolution and prevent external reference fetching by default.
________________________________________
MODULE 4: API VERSION MANAGEMENT
FR-009: Immutable API Versions
Each uploaded specification must create a version record.
Version information:
•	Version ID.
•	API ID.
•	Version label.
•	Specification hash.
•	File location.
•	OpenAPI version.
•	Uploaded by.
•	Upload timestamp.
Requirements:
•	Existing versions must not be overwritten.
•	Duplicate content should be detected.
•	Users must be able to view version history.
•	Users must be able to select any two compatible versions for comparison.
FR-010: Specification Retrieval
Users must be able to:
•	View specification metadata.
•	Download their original specification.
•	Preview YAML or JSON.
•	Inspect endpoints and schemas.
________________________________________
MODULE 5: COMPATIBILITY ENGINE
This is the most important module.
FR-011: Specification Comparison
The user must be able to select:
•	Baseline API version.
•	Proposed API version.
The backend must compare both specifications.
The comparison engine must identify:
1.	Added endpoints.
2.	Removed endpoints.
3.	Changed HTTP methods.
4.	Changed request parameters.
5.	Added required request parameters.
6.	Removed request parameters.
7.	Changed parameter data types.
8.	Added required request body properties.
9.	Removed response properties.
10.	Changed response property types.
11.	Removed enum values.
12.	Changed response status codes.
13.	Changed authentication requirements.
14.	Changed schema references.
15.	Changed nullability and constraints.
16.	Changed request and response structures.
FR-012: Change Classification
Every detected change must be assigned a category:
•	BREAKING.
•	POTENTIALLY_BREAKING.
•	NON_BREAKING.
•	INFORMATIONAL.
Do not treat every modification as breaking.
Classification must depend on:
•	Direction of the change.
•	Request versus response context.
•	OpenAPI semantics.
•	Compatibility profile.
•	Configured policies.
Example:
Change	Default classification
Remove an existing endpoint	BREAKING
Change an existing response property type	BREAKING
Remove a response property	BREAKING
Add a new endpoint	NON_BREAKING
Add an optional request property	NON_BREAKING
Add a required request property	BREAKING
Remove an enum value	BREAKING
Add an enum value	POTENTIALLY_BREAKING
Change optional request property to required	BREAKING
Change required request property to optional	NON_BREAKING
Change authentication requirements	BREAKING
Change descriptions only	INFORMATIONAL
These are default directional rules, not universal guarantees. Support configurable compatibility profiles.
FR-013: Structured Change Reports
Each finding must contain:
•	Change ID.
•	Comparison ID.
•	Change category.
•	Severity.
•	HTTP method.
•	Endpoint path.
•	JSON path.
•	Previous value.
•	Proposed value.
•	Explanation.
•	Rule identifier.
•	Affected consumers, when known.
FR-014: Comparison History
Users must be able to view:
•	Previous comparisons.
•	Comparison status.
•	Total changes.
•	Breaking changes.
•	Non-breaking changes.
•	Execution duration.
•	Created timestamp.
•	Final policy decision.
FR-015: Comparison Status
Use the following states:
•	QUEUED.
•	PROCESSING.
•	COMPLETED.
•	FAILED.
•	CANCELLED.
Store failure details safely.
Support retrying failed jobs.
________________________________________
MODULE 6: CONSUMER MANAGEMENT AND IMPACT ANALYSIS
FR-016: Register API Consumers
Users can register consumers such as:
•	React frontend applications.
•	Mobile applications.
•	Internal microservices.
•	External applications.
Consumer attributes:
•	Name.
•	Type.
•	Description.
•	Project.
•	Owner.
•	Environment.
FR-017: Consumer Dependencies
Allow users to map consumers to:
•	API definitions.
•	API operations.
•	Request fields.
•	Response fields.
•	Schema properties where applicable.
Example:
Consumer: Web Frontend

API: User Management API

Operation: GET /users/{id}

Consumed response fields:
- userId
- name
- email
Support operation-level dependencies as the minimum viable implementation.
Field-level dependencies should be explicitly recorded when users provide them. Do not claim to know which fields a consumer uses unless the dependency is registered or discovered from reliable source analysis.
FR-018: Impact Analysis
When a change is detected:
1.	Identify affected API operations.
2.	Find registered consumers of those operations.
3.	Match changes against declared field dependencies where available.
4.	Assign impact levels.
5.	Generate an impact report.
Impact levels:
•	HIGH.
•	MEDIUM.
•	LOW.
•	UNKNOWN.
Example:
A response property named name is removed.
Consumers explicitly declaring usage of name should be marked HIGH.
Consumers using the affected operation without field-level information should be marked as potentially affected.
Unrelated consumers should not be marked affected.
________________________________________
MODULE 7: COMPATIBILITY POLICIES
FR-019: Policy Creation
Users can configure project-level policies.
Example:
{
  "name": "Production API Safety",
  "blockBreakingChanges": true,
  "requireApproval": true,
  "allowNonBreakingChanges": true,
  "requireAiExplanation": false
}
FR-020: Policy Evaluation
The policy engine must produce:
•	PASS.
•	WARNING.
•	BLOCKED.
•	APPROVAL_REQUIRED.
Example:
If a project blocks breaking changes and the comparison contains two breaking changes, the decision must be BLOCKED.
AI output must never determine the final policy decision.
FR-021: Policy Configuration
Support:
•	Blocking breaking changes.
•	Warning on potentially breaking changes.
•	Allowing non-breaking changes.
•	Requiring approval.
•	Requiring migration notes.
•	Environment-specific policies.
________________________________________
MODULE 8: GITHUB INTEGRATION
FR-022: GitHub App
Implement a GitHub App-based integration.
Users must be able to install the application on repositories they control.
Use minimum necessary repository permissions.
FR-023: Webhook Handling
Support relevant GitHub webhook events, including:
•	pull_request.
•	installation.
•	installation_repositories.
Requirements:
•	Verify webhook signatures.
•	Validate event type.
•	Validate installation and repository association.
•	Store webhook delivery IDs.
•	Prevent duplicate processing.
•	Acknowledge webhooks quickly.
•	Process analysis asynchronously.
FR-024: Pull Request Analysis
When a pull request is opened or updated:
1.	Receive webhook.
2.	Verify signature.
3.	Resolve repository and installation.
4.	Identify baseline and proposed commits.
5.	Locate the configured OpenAPI specification.
6.	Fetch both specification versions.
7.	Validate specifications.
8.	Start compatibility comparison.
9.	Save results.
10.	Publish GitHub check results.
11.	Add or update a pull request comment.
FR-025: GitHub Check Results
Publish:
•	SUCCESS for policy-compliant changes.
•	FAILURE for blocked changes.
•	NEUTRAL or WARNING for non-blocking findings.
Do not confuse the platform's own processing failures with compatibility failures.
Publish an appropriate infrastructure error state when analysis cannot complete.
FR-026: GitHub Pull Request Comment
The comment must contain:
•	Comparison summary.
•	Number of breaking changes.
•	Number of non-breaking changes.
•	Affected consumers.
•	Policy result.
•	Link to the ContractGuard report.
Avoid posting duplicate comments.
Update an existing bot comment when possible.
FR-027: Repository Configuration
Allow project administrators to configure:
•	GitHub repository.
•	OpenAPI specification path.
•	Baseline branch.
•	Target branches.
•	Compatibility policy.
•	Whether AI explanations are enabled.
________________________________________
MODULE 9: AI MIGRATION ASSISTANT
FR-028: AI Explanation
AI must explain compatibility findings in simple language.
Input:
•	Structured change information.
•	Baseline value.
•	Proposed value.
•	API operation.
•	Compatibility classification.
•	Relevant consumer information.
Output:
•	What changed.
•	Why it matters.
•	Potential impact.
•	Recommended action.
•	Migration example.
•	Suggested rollout plan.
FR-029: Migration Recommendations
AI can suggest:
•	Backward-compatible changes.
•	Deprecation strategies.
•	Alternative API designs.
•	Migration examples.
•	Consumer update steps.
FR-030: AI Reliability
Requirements:
•	AI is optional.
•	AI failure must not block deterministic analysis.
•	Store AI output separately from compatibility findings.
•	Validate structured responses.
•	Apply request timeouts.
•	Retry transient errors with bounded backoff.
•	Limit input size.
•	Do not expose secrets.
•	Treat uploaded specifications as untrusted input.
•	Do not execute generated code.
•	Never allow AI output to override compatibility classifications.
________________________________________
MODULE 10: DASHBOARD AND ANALYTICS
FR-031: Overview Dashboard
Display:
•	Total projects.
•	Total registered APIs.
•	Total API versions.
•	Total comparisons.
•	Breaking changes detected.
•	Affected consumers.
•	Recent activity.
•	GitHub integration status.
FR-032: API Dashboard
Display:
•	API name.
•	Project.
•	Current version.
•	Environment.
•	Last comparison.
•	Breaking changes.
•	Associated consumers.
FR-033: Comparison Dashboard
Display:
•	Baseline version.
•	Proposed version.
•	Comparison status.
•	Summary metrics.
•	Change classifications.
•	Affected consumers.
•	Policy decision.
FR-034: Dependency Visualization
Use React Flow to visualize:
API -> API operations -> registered consumers.
Highlight affected dependencies when a compatibility report is selected.
FR-035: Analytics
Display:
•	Breaking changes over time.
•	API evolution history.
•	Most frequently modified APIs.
•	Most affected consumers.
•	Policy failures.
•	Compatibility trends.
________________________________________
7. DATABASE DESIGN
Use MySQL 8.
All primary tables should use consistent ID types, timestamps and naming conventions.
Use UTC timestamps.
Use Flyway migrations.
7.1 Required Tables
organizations
•	id: BIGINT PRIMARY KEY
•	name: VARCHAR(150)
•	created_at: DATETIME
•	updated_at: DATETIME
users
•	id: BIGINT PRIMARY KEY
•	full_name: VARCHAR(150)
•	email: VARCHAR(255) UNIQUE
•	password_hash: VARCHAR(255)
•	enabled: BOOLEAN
•	created_at: DATETIME
•	updated_at: DATETIME
organization_members
•	id: BIGINT PRIMARY KEY
•	organization_id: BIGINT
•	user_id: BIGINT
•	role: VARCHAR(30)
•	created_at: DATETIME
Unique constraint: organization_id + user_id.
projects
•	id: BIGINT PRIMARY KEY
•	organization_id: BIGINT
•	name: VARCHAR(150)
•	description: TEXT
•	created_at: DATETIME
•	updated_at: DATETIME
api_definitions
•	id: BIGINT PRIMARY KEY
•	project_id: BIGINT
•	name: VARCHAR(200)
•	description: TEXT
•	base_url: VARCHAR(500)
•	environment: VARCHAR(50)
•	current_version_id: BIGINT NULL
•	archived: BOOLEAN
•	created_at: DATETIME
api_versions
•	id: BIGINT PRIMARY KEY
•	api_id: BIGINT
•	version_label: VARCHAR(100)
•	openapi_version: VARCHAR(30)
•	specification_hash: CHAR(64)
•	storage_location: VARCHAR(1000)
•	uploaded_by: BIGINT
•	created_at: DATETIME
Unique constraint: api_id + version_label.
api_consumers
•	id: BIGINT PRIMARY KEY
•	project_id: BIGINT
•	name: VARCHAR(200)
•	consumer_type: VARCHAR(50)
•	description: TEXT
•	owner: VARCHAR(200)
•	environment: VARCHAR(50)
•	created_at: DATETIME
consumer_dependencies
•	id: BIGINT PRIMARY KEY
•	consumer_id: BIGINT
•	api_id: BIGINT
•	operation_id: VARCHAR(255)
•	http_method: VARCHAR(10)
•	endpoint_path: VARCHAR(500)
•	created_at: DATETIME
consumer_field_dependencies
•	id: BIGINT PRIMARY KEY
•	dependency_id: BIGINT
•	schema_path: VARCHAR(1000)
•	direction: VARCHAR(20)
•	created_at: DATETIME
compatibility_jobs
•	id: BIGINT PRIMARY KEY
•	api_id: BIGINT
•	base_version_id: BIGINT
•	proposed_version_id: BIGINT
•	status: VARCHAR(30)
•	job_type: VARCHAR(30)
•	idempotency_key: VARCHAR(255)
•	error_message: TEXT
•	started_at: DATETIME
•	completed_at: DATETIME
•	created_at: DATETIME
detected_changes
•	id: BIGINT PRIMARY KEY
•	job_id: BIGINT
•	rule_id: VARCHAR(100)
•	change_type: VARCHAR(50)
•	severity: VARCHAR(30)
•	operation_id: VARCHAR(255)
•	http_method: VARCHAR(10)
•	endpoint_path: VARCHAR(500)
•	json_path: VARCHAR(1000)
•	old_value: JSON
•	new_value: JSON
•	description: TEXT
•	created_at: DATETIME
impact_assessments
•	id: BIGINT PRIMARY KEY
•	change_id: BIGINT
•	consumer_id: BIGINT
•	impact_level: VARCHAR(30)
•	explanation: TEXT
•	evidence: JSON
•	created_at: DATETIME
compatibility_reports
•	id: BIGINT PRIMARY KEY
•	job_id: BIGINT UNIQUE
•	total_changes: INT
•	breaking_changes: INT
•	potentially_breaking_changes: INT
•	non_breaking_changes: INT
•	informational_changes: INT
•	affected_consumers: INT
•	policy_decision: VARCHAR(30)
•	created_at: DATETIME
compatibility_policies
•	id: BIGINT PRIMARY KEY
•	project_id: BIGINT
•	name: VARCHAR(200)
•	configuration: JSON
•	enabled: BOOLEAN
•	created_at: DATETIME
•	updated_at: DATETIME
github_installations
•	id: BIGINT PRIMARY KEY
•	organization_id: BIGINT
•	installation_id: BIGINT UNIQUE
•	encrypted_access_metadata: TEXT
•	created_at: DATETIME
github_repositories
•	id: BIGINT PRIMARY KEY
•	installation_id: BIGINT
•	repository_id: BIGINT
•	repository_name: VARCHAR(255)
•	default_branch: VARCHAR(255)
•	openapi_file_path: VARCHAR(1000)
•	created_at: DATETIME
Unique constraint: installation_id + repository_id.
pull_request_checks
•	id: BIGINT PRIMARY KEY
•	job_id: BIGINT
•	repository_id: BIGINT
•	pull_request_number: BIGINT
•	head_sha: VARCHAR(100)
•	check_run_id: BIGINT
•	status: VARCHAR(30)
•	created_at: DATETIME
ai_explanations
•	id: BIGINT PRIMARY KEY
•	change_id: BIGINT
•	explanation: TEXT
•	consumer_impact: TEXT
•	recommendations: JSON
•	migration_example: TEXT
•	model_name: VARCHAR(150)
•	created_at: DATETIME
audit_logs
•	id: BIGINT PRIMARY KEY
•	organization_id: BIGINT
•	user_id: BIGINT
•	action: VARCHAR(150)
•	entity_type: VARCHAR(100)
•	entity_id: BIGINT
•	metadata: JSON
•	created_at: DATETIME
7.2 Database Requirements
•	Use foreign keys.
•	Add appropriate indexes.
•	Avoid unnecessary cascading deletes.
•	Use transactions for multi-table business operations.
•	Use optimistic locking for concurrently updated mutable records.
•	Keep API version records immutable.
•	Avoid storing large OpenAPI files directly in MySQL.
•	Use JSON columns for structured findings and policy configurations.
•	Use pagination for large datasets.
•	Enforce organization-level access through backend authorization.
________________________________________
8. REST API SPECIFICATION
Use the base path:
/api/v1
All APIs must use consistent JSON response structures.
8.1 Authentication
POST /auth/register
POST /auth/login
POST /auth/refresh
POST /auth/logout
GET /auth/me
8.2 Organizations
POST /organizations
GET /organizations
GET /organizations/{organizationId}
PUT /organizations/{organizationId}
GET /organizations/{organizationId}/members
POST /organizations/{organizationId}/members
DELETE /organizations/{organizationId}/members/{userId}
8.3 Projects
POST /projects
GET /projects
GET /projects/{projectId}
PUT /projects/{projectId}
DELETE /projects/{projectId}
8.4 API Registry
POST /projects/{projectId}/apis
GET /projects/{projectId}/apis
GET /apis/{apiId}
PUT /apis/{apiId}
DELETE /apis/{apiId}
8.5 API Versions
POST /apis/{apiId}/versions
GET /apis/{apiId}/versions
GET /versions/{versionId}
GET /versions/{versionId}/download
8.6 Comparisons
POST /apis/{apiId}/comparisons
GET /comparisons/{comparisonId}
GET /comparisons/{comparisonId}/changes
GET /comparisons/{comparisonId}/report
GET /comparisons/{comparisonId}/impact
POST /comparisons/{comparisonId}/retry
8.7 Consumers
POST /projects/{projectId}/consumers
GET /projects/{projectId}/consumers
GET /consumers/{consumerId}
PUT /consumers/{consumerId}
DELETE /consumers/{consumerId}
POST /consumers/{consumerId}/dependencies
GET /apis/{apiId}/consumers
8.8 Policies
POST /projects/{projectId}/policies
GET /projects/{projectId}/policies
GET /policies/{policyId}
PUT /policies/{policyId}
DELETE /policies/{policyId}
8.9 GitHub
POST /integrations/github/installations
GET /integrations/github/status
GET /integrations/github/repositories
POST /integrations/github/repositories/configure
POST /webhooks/github
8.10 AI
POST /comparisons/{comparisonId}/explain
GET /comparisons/{comparisonId}/explanations
POST /changes/{changeId}/migration-plan
8.11 Analytics
GET /analytics/overview
GET /analytics/compatibility-trends
GET /analytics/breaking-changes
GET /analytics/consumer-impact
________________________________________
9. API RESPONSE STANDARDS
Success response:
{
  "success": true,
  "message": "Operation completed successfully",
  "data": {},
  "timestamp": "2026-12-18T12:00:00Z"
}
Error response:
{
  "success": false,
  "message": "Invalid OpenAPI specification",
  "errorCode": "INVALID_OPENAPI_SPEC",
  "details": [],
  "timestamp": "2026-12-18T12:00:00Z"
}
Use appropriate HTTP status codes:
•	200: Successful request.
•	201: Resource created.
•	202: Asynchronous job accepted.
•	204: Successful deletion without response body.
•	400: Invalid request.
•	401: Unauthenticated.
•	403: Unauthorized.
•	404: Resource not found.
•	409: Conflict.
•	413: Payload too large.
•	422: Semantically invalid specification.
•	429: Rate limit exceeded.
•	500: Internal server error.
Implement centralized exception handling using Spring's @RestControllerAdvice.
________________________________________
10. ASYNCHRONOUS PROCESSING
Use RabbitMQ for compatibility analysis jobs and GitHub webhook workflows.
Processing workflow
1.	Receive comparison request.
2.	Validate the user and API permissions.
3.	Validate selected API versions.
4.	Create a compatibility job.
5.	Publish job event to RabbitMQ.
6.	Return HTTP 202 with job ID.
7.	Worker receives the message.
8.	Load the baseline and proposed specifications.
9.	Parse and validate specifications.
10.	Run oasdiff.
11.	Normalize findings.
12.	Perform consumer impact analysis.
13.	Evaluate compatibility policies.
14.	Save findings and reports.
15.	Trigger optional AI analysis.
16.	Update job status.
17.	Notify frontend.
Reliability requirements
Implement:
•	Persistent RabbitMQ messages.
•	Durable queues.
•	Acknowledgement after successful processing.
•	Retry handling.
•	Dead-letter queues.
•	Idempotency.
•	Duplicate webhook protection.
•	Job timeout handling.
•	Failure recovery.
•	Structured logging.
Use a transactional outbox pattern when publishing important business events to RabbitMQ to avoid database/message consistency problems.
Do not publish a message before its associated database transaction is safely committed.
________________________________________
11. FRONTEND REQUIREMENTS
11.1 Design Direction
Build a premium developer-focused SaaS application.
Visual style:
•	Dark theme by default.
•	Minimalist design.
•	Professional typography.
•	Consistent spacing.
•	Clear information hierarchy.
•	Responsive layouts.
•	Subtle borders.
•	Rounded cards.
•	Consistent iconography.
•	High-contrast severity indicators.
Avoid excessive gradients and unnecessary animations.
11.2 Main Navigation
Sidebar:
•	Overview.
•	Projects.
•	APIs.
•	Comparisons.
•	Consumers.
•	Compatibility Policies.
•	GitHub Integrations.
•	Analytics.
•	Settings.
Top navigation:
•	Organization selector.
•	Project selector.
•	Search.
•	Notifications.
•	User profile.
11.3 Required Pages
Page 1: Login
•	Email input.
•	Password input.
•	Login button.
•	Registration link.
•	Validation messages.
Page 2: Registration
•	Full name.
•	Email.
•	Password.
•	Confirm password.
Page 3: Dashboard
Metric cards:
•	Total APIs.
•	Total versions.
•	Total comparisons.
•	Breaking changes.
•	Affected consumers.
Charts:
•	Compatibility trends.
•	Breaking changes over time.
•	Recent comparison activity.
Page 4: Projects
•	Project list.
•	Create project.
•	Edit project.
•	Project details.
Page 5: API Registry
•	API list.
•	Search and filters.
•	Create API.
•	Upload specification.
•	API version history.
Page 6: API Details
Tabs:
•	Overview.
•	Specification.
•	Versions.
•	Consumers.
•	Comparisons.
Page 7: Comparison
•	Select baseline version.
•	Select proposed version.
•	Run comparison.
•	Show job status.
•	Show compatibility summary.
Page 8: Change Viewer
•	Breaking changes.
•	Potentially breaking changes.
•	Non-breaking changes.
•	Informational changes.
•	JSON path.
•	Previous and proposed values.
•	Change explanation.
Page 9: Consumer Impact
•	Consumer dependency graph.
•	Affected consumer list.
•	Impact levels.
•	Dependency details.
Page 10: GitHub Integration
•	Connect GitHub.
•	Display installations.
•	Repository list.
•	Configure OpenAPI file path.
•	Configure target branches.
•	View webhook status.
Page 11: AI Assistant
•	Explain changes.
•	Generate migration suggestions.
•	View AI-generated reports.
•	Copy migration examples.
Page 12: Policies
•	List policies.
•	Create policies.
•	Edit policies.
•	Enable or disable policies.
Page 13: Settings
•	Profile.
•	Organization.
•	Team members.
•	Security.
•	Integrations.
11.4 UI State Requirements
Every data-driven page must support:
•	Loading state.
•	Empty state.
•	Error state.
•	Success state.
•	Pagination where appropriate.
•	Search and filters where appropriate.
•	Responsive layout.
Do not use hardcoded sample values in production dashboard components.
Use backend API data.
Seeded demonstration data must be explicitly distinguishable from real user data.
________________________________________
12. NON-FUNCTIONAL REQUIREMENTS
NFR-001: Performance
•	Normal dashboard API responses should target less than 500 ms at the 95th percentile under the documented test workload.
•	Comparison processing must be asynchronous.
•	Use pagination for large datasets.
•	Use database indexes.
•	Avoid loading complete OpenAPI documents unnecessarily.
•	Cache frequently accessed metadata where useful.
NFR-002: Scalability
•	Support multiple organizations.
•	Support multiple projects per organization.
•	Support multiple APIs per project.
•	Support concurrent comparison jobs.
•	Allow independent scaling of background workers.
NFR-003: Reliability
•	Avoid duplicate comparison processing.
•	Implement retry handling.
•	Maintain job state.
•	Handle temporary infrastructure failures.
•	Preserve completed comparison reports.
•	Ensure AI failure does not invalidate compatibility results.
NFR-004: Security
•	Encrypt credentials and integration tokens.
•	Hash passwords.
•	Validate GitHub webhook signatures.
•	Restrict uploaded file sizes.
•	Prevent path traversal.
•	Prevent SSRF through external specification references.
•	Prevent cross-tenant data access.
•	Apply least-privilege GitHub permissions.
•	Redact sensitive values from logs.
•	Never commit API keys or passwords.
NFR-005: Maintainability
•	Follow SOLID principles.
•	Use DTOs rather than exposing JPA entities.
•	Use centralized error handling.
•	Keep business logic out of controllers.
•	Use meaningful class and method names.
•	Write automated tests.
•	Document non-obvious architectural decisions.
NFR-006: Observability
Implement:
•	Structured logs.
•	Correlation IDs.
•	Request tracing.
•	Job processing metrics.
•	Error metrics.
•	Health endpoints.
•	Database health monitoring.
•	RabbitMQ health monitoring.
________________________________________
13. TESTING REQUIREMENTS
Testing is mandatory.
13.1 Backend Unit Tests
Test:
•	Authentication services.
•	API registry services.
•	Specification validation.
•	Version management.
•	Compatibility classification.
•	Consumer impact calculations.
•	Policy evaluation.
•	AI response validation.
13.2 Compatibility Engine Tests
Create sample OpenAPI specifications containing:
1.	Removed endpoint.
2.	Removed response property.
3.	Changed property type.
4.	Added required request field.
5.	Removed enum value.
6.	Added optional response field.
7.	Added endpoint.
8.	Changed authentication requirements.
9.	Changed request parameter type.
10.	Changed descriptions only.
Write expected classification tests for every scenario.
Also test both directions of comparison.
13.3 Integration Tests
Use Testcontainers for:
•	MySQL.
•	RabbitMQ.
•	Redis where applicable.
Test:
•	User registration.
•	Authentication.
•	API upload.
•	Version creation.
•	Comparison job processing.
•	Report persistence.
•	Policy evaluation.
•	Webhook idempotency.
•	Organization isolation.
13.4 Frontend Tests
Use:
•	Vitest.
•	React Testing Library.
Test:
•	Login.
•	Registration.
•	API creation.
•	File upload.
•	Version selection.
•	Comparison display.
•	Error handling.
•	Navigation.
13.5 End-to-End Tests
Use Playwright.
Test this complete scenario:
1.	Register a user.
2.	Create an organization.
3.	Create a project.
4.	Register an API.
5.	Upload a baseline OpenAPI specification.
6.	Upload a proposed specification.
7.	Start comparison.
8.	View detected breaking changes.
9.	Register a consumer.
10.	View consumer impact.
11.	Configure a policy.
12.	Verify the policy decision.
________________________________________
14. SAMPLE DATA AND DEMONSTRATION SCENARIO
Create a demonstration API called User Management API.
Baseline specification:
openapi: 3.0.3
info:
  title: User Management API
  version: 1.0.0

paths:
  /users/{id}:
    get:
      operationId: getUserById
      parameters:
        - name: id
          in: path
          required: true
          schema:
            type: integer
      responses:
        "200":
          description: User details
          content:
            application/json:
              schema:
                $ref: "#/components/schemas/User"

components:
  schemas:
    User:
      type: object
      properties:
        userId:
          type: integer
        name:
          type: string
        age:
          type: integer
        email:
          type: string
Proposed specification:
openapi: 3.0.3
info:
  title: User Management API
  version: 2.0.0

paths:
  /users/{id}:
    get:
      operationId: getUserById
      parameters:
        - name: id
          in: path
          required: true
          schema:
            type: string
      responses:
        "200":
          description: User details
          content:
            application/json:
              schema:
                $ref: "#/components/schemas/User"

components:
  schemas:
    User:
      type: object
      properties:
        userId:
          type: integer
        fullName:
          type: string
        age:
          type: string
        email:
          type: string
Expected findings include:
•	Path parameter type changed from integer to string.
•	Response property name removed.
•	Response property name added.
•	Response property type changed.
The compatibility engine must identify the relevant changes and explain their impact.
Use this fixture as an automated integration test.
Do not hardcode the expected results into the production comparison engine.
________________________________________
15. DEPLOYMENT REQUIREMENTS
15.1 Local Development
Provide Docker Compose for:
•	MySQL.
•	Redis.
•	RabbitMQ.
•	Backend.
•	Frontend.
•	Background worker.
•	Optional object storage emulator.
15.2 Environment Variables
Create .env.example.
Include:
APP_ENV=development

SERVER_PORT=8080

DB_HOST=localhost
DB_PORT=3306
DB_NAME=contractguard
DB_USERNAME=contractguard
DB_PASSWORD=CHANGE_ME

REDIS_HOST=localhost
REDIS_PORT=6379

RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=contractguard
RABBITMQ_PASSWORD=CHANGE_ME

JWT_SECRET=CHANGE_ME
JWT_ACCESS_EXPIRY=900

GITHUB_APP_ID=
GITHUB_CLIENT_ID=
GITHUB_CLIENT_SECRET=
GITHUB_WEBHOOK_SECRET=
GITHUB_PRIVATE_KEY=

AI_PROVIDER=
AI_API_KEY=
AI_MODEL=

OBJECT_STORAGE_ENDPOINT=
OBJECT_STORAGE_BUCKET=
OBJECT_STORAGE_ACCESS_KEY=
OBJECT_STORAGE_SECRET_KEY=
Never commit actual secrets.
15.3 Deployment
Deploy:
•	Frontend separately.
•	Spring Boot backend.
•	Background worker.
•	MySQL.
•	Redis.
•	RabbitMQ.
•	Object storage.
Configure:
•	HTTPS.
•	CORS.
•	Production database credentials.
•	Health checks.
•	Database migrations.
•	CI/CD.
•	Logging.
•	Backups.
________________________________________
16. DEVELOPMENT PHASES AND DELIVERABLES
Implement the project incrementally.
PHASE 1: Foundation
Deliverables:
•	Backend project.
•	Frontend project.
•	Database.
•	Docker Compose.
•	Authentication.
•	Organization management.
•	Project management.
Acceptance criteria:
•	Users can register and log in.
•	Users can create organizations.
•	Users can create projects.
•	Organization data is isolated.
PHASE 2: API Registry
Deliverables:
•	API registration.
•	OpenAPI upload.
•	Specification validation.
•	Immutable versions.
•	Version history.
•	Specification preview.
Acceptance criteria:
•	Users can upload valid OpenAPI files.
•	Invalid files are rejected.
•	Versions are persisted.
•	Original files can be retrieved.
•	Duplicate specification content is detected.
PHASE 3: Compatibility Engine
Deliverables:
•	oasdiff integration.
•	Compatibility engine interface.
•	Change normalization.
•	Classification.
•	Comparison history.
•	Structured reports.
Acceptance criteria:
•	Two versions can be compared.
•	Breaking changes are detected.
•	Non-breaking changes are distinguished.
•	Reports are persisted.
•	Automated tests pass.
PHASE 4: Consumer Impact and Policies
Deliverables:
•	Consumer registration.
•	Dependency management.
•	Impact analysis.
•	Compatibility policies.
•	Policy evaluation.
•	Dependency visualization.
Acceptance criteria:
•	Consumers can be registered.
•	Dependencies can be declared.
•	Affected consumers are identified accurately based on declared dependencies.
•	Policies generate correct decisions.
PHASE 5: GitHub Integration
Deliverables:
•	GitHub App.
•	Repository installation.
•	Webhook processing.
•	Pull request analysis.
•	GitHub comments.
•	GitHub Checks.
Acceptance criteria:
•	Repository can be connected.
•	Pull request events are verified.
•	Specifications are retrieved.
•	Comparisons run automatically.
•	Results appear in pull requests.
•	Duplicate webhook deliveries do not create duplicate processing.
PHASE 6: AI Integration
Deliverables:
•	AI provider integration.
•	Structured explanations.
•	Migration recommendations.
•	AI report storage.
•	AI failure handling.
Acceptance criteria:
•	AI explains actual detected changes.
•	AI does not invent findings.
•	Output is schema-validated.
•	AI failure does not affect compatibility results.
•	AI can be disabled.
PHASE 7: Production Readiness
Deliverables:
•	Comprehensive tests.
•	Docker deployment.
•	CI/CD.
•	Monitoring.
•	Logging.
•	Documentation.
•	Public demo.
Acceptance criteria:
•	Application can be started using documented instructions.
•	Automated tests pass.
•	Production environment does not depend on local development configurations.
•	No hardcoded credentials.
•	No unresolved critical security issues.
________________________________________
17. DEFINITION OF DONE
A feature is considered complete only when:
1.	Backend implementation is finished.
2.	Database migration is included.
3.	Validation is implemented.
4.	Authorization is implemented.
5.	Error handling is implemented.
6.	Frontend integration works.
7.	Loading and error states are implemented.
8.	Unit tests are written.
9.	Integration tests are written where applicable.
10.	API documentation is updated.
11.	Existing features continue to work.
12.	The feature is manually verified.
Do not mark a feature complete merely because code has been generated.
________________________________________
18. CODEX IMPLEMENTATION INSTRUCTIONS
The following instructions are mandatory for AI-assisted development.
18.1 General Development Rules
1.	Follow this specification as the primary source of truth.
2.	Do not attempt to generate the entire application in one response.
3.	Work in small, logically independent implementation phases.
4.	Inspect the existing repository before creating or modifying files.
5.	Do not overwrite working code unnecessarily.
6.	Do not introduce unnecessary technologies.
7.	Follow the specified technology stack.
8.	Use Java 21 and Spring Boot 3.x.
9.	Use TypeScript for React development.
10.	Use MySQL 8.
11.	Use Flyway migrations.
12.	Use DTOs for request and response objects.
13.	Keep controllers thin.
14.	Keep business logic in services and domain modules.
15.	Use dependency injection.
16.	Use meaningful naming conventions.
17.	Write tests for every important business rule.
18.	Run tests after each implementation phase.
19.	Fix compilation errors before continuing.
20.	Never fabricate successful test results.
21.	Do not hardcode API data in production components.
22.	Do not commit secrets.
23.	Document architectural decisions.
24.	Maintain backward compatibility of existing APIs unless explicitly approved.
18.2 Repository Inspection
Before writing code:
•	Inspect the repository structure.
•	Identify existing frontend and backend projects.
•	Inspect existing dependencies.
•	Check installed Java and Node versions.
•	Check existing database configuration.
•	Identify existing Docker files.
•	Identify existing tests.
If the repository is empty, initialize the project structure according to this specification.
If code already exists, preserve useful implementations and integrate them instead of replacing everything.
18.3 Implementation Workflow
For every phase:
1.	Explain the implementation plan.
2.	Identify files to create or modify.
3.	Implement backend code.
4.	Implement database migrations.
5.	Implement frontend code where applicable.
6.	Write tests.
7.	Run relevant tests.
8.	Fix errors.
9.	Update documentation.
10.	Summarize completed work.
11.	Identify remaining tasks.
Do not proceed to the next phase if critical tests are failing.
18.4 Engineering Quality
Use:
•	SOLID principles.
•	Clean code practices.
•	Modular architecture.
•	Consistent REST API conventions.
•	Proper database normalization.
•	Transactions.
•	Centralized exception handling.
•	Structured logging.
•	Input validation.
•	Secure authentication.
•	Automated tests.
Avoid:
•	Massive service classes.
•	Business logic inside controllers.
•	Direct entity exposure.
•	Hardcoded secrets.
•	Unnecessary microservices.
•	Duplicate business logic.
•	Unbounded retries.
•	Blocking HTTP requests for long-running comparisons.
•	AI-generated compatibility decisions.
•	Fake dashboard metrics.
18.5 Dependency Management
Use stable, mutually compatible dependency versions.
Do not invent dependency versions.
Verify dependency compatibility before adding libraries.
Pin versions for external compatibility-engine binaries.
Document the reason for significant dependencies.
18.6 Documentation
Maintain:
•	README.md
•	ARCHITECTURE.md
•	DATABASE.md
•	API_DOCUMENTATION.md
•	DEVELOPMENT.md
•	DEPLOYMENT.md
•	SECURITY.md
Document any deviation from this specification.
________________________________________
19. INITIAL IMPLEMENTATION ORDER
Codex must follow this exact implementation sequence.
Order	Task	Priority
1	Inspect repository and establish project structure	Critical
2	Initialize Spring Boot backend	Critical
3	Initialize React frontend	Critical
4	Configure MySQL and Flyway	Critical
5	Configure Docker Compose	Critical
6	Implement authentication	Critical
7	Implement organizations and projects	Critical
8	Implement API registry	Critical
9	Implement OpenAPI upload and validation	Critical
10	Implement API version management	Critical
11	Integrate compatibility engine	Critical
12	Build comparison reports	Critical
13	Implement consumer impact analysis	High
14	Implement compatibility policies	High
15	Integrate GitHub App	High
16	Implement AI assistant	Medium
17	Add advanced analytics	Medium
18	Complete deployment and documentation	Critical
________________________________________
20. FINAL PRODUCT ACCEPTANCE CRITERIA
ContractGuard MVP is considered successful when a real developer can:
1.	Create an account.
2.	Create an organization.
3.	Create a project.
4.	Register an API.
5.	Upload an OpenAPI specification.
6.	Upload a second API version.
7.	Compare both versions.
8.	View accurate breaking-change findings.
9.	View non-breaking changes separately.
10.	Register API consumers.
11.	View potential consumer impact.
12.	Configure compatibility policies.
13.	Connect a GitHub repository.
14.	Open a pull request containing an API specification change.
15.	Receive an automated compatibility report.
16.	See the appropriate GitHub check result.
17.	View AI-generated explanations when enabled.
18.	Access previous compatibility reports.
The application must work end-to-end with real backend data and a deployed environment.
________________________________________
21. PROJECT SUCCESS METRICS
Track the following metrics after launch:
•	Number of registered developers.
•	Number of organizations.
•	Number of registered APIs.
•	Number of specifications analyzed.
•	Number of breaking changes detected.
•	Number of affected consumers identified.
•	Number of GitHub pull requests analyzed.
•	Number of incompatible changes blocked.
•	Average comparison processing time.
•	Failed comparison percentage.
•	Weekly active users.
•	User retention.
Do not claim that ContractGuard prevents production incidents unless you have evidence from actual deployments.
________________________________________
22. FINAL PRODUCT DEFINITION
ContractGuard is an API compatibility intelligence platform that helps engineering teams understand the impact of API changes before deployment.
Its core workflow is:
Register API → Upload Specification → Manage Versions → Compare Changes → Detect Breaking Changes → Analyze Consumer Impact → Evaluate Policies → Generate Reports → Protect GitHub Pull Requests.
The product must prioritize correctness, developer experience, reliability, security and maintainability.
AI is an enhancement to the deterministic compatibility engine, not a replacement for it.
The first objective is to deliver a reliable, working MVP that developers can install, use and provide feedback on.
Build a real developer product, not a demonstration-only application.

