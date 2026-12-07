# Insurance Policy API Implementation Tasks

This checklist breaks down the high-level plan in [plan.md](./plan.md) into reviewable steps. All tasks start as **Not started**.

## Working agreement

- Work on one task at a time, in order unless we agree otherwise.
- Before each task, explain its goal, why it is needed, the expected files/scope, and how it will be verified. Wait for explicit approval before editing code.
- Keep each change focused on that task. If the task needs to grow or affect additional areas, stop and get approval first.
- After implementation, run the relevant tests/build, explain what changed and why, and wait before starting another task.
- Mark a task complete only after verification and a review with the user.
- Do not edit `docs/NOTES.md`; it is reserved for the user's manual notes.

## Phase 0: Agree on requirements

- [x] **0.1 Confirm project identity and conventions.** Confirm the intended Java package, project name, and framework version before changing setup.
- [x] **0.2 Define the insurance product scope.** Learning demo only: simulated private passenger motor policies, one vehicle per quote/policy, with client management, indicative quotes, policy issuance, retrieval/listing, and cancellation. Exclude renewal, claims, payments, multi-vehicle/commercial products, and real insurer integrations from the first release. Pricing is demo-only; do not imply real-world rating or legal compliance.
- [x] **0.3 Define core data and ownership.** For the learning demo, use Client (UUID, name, email, optional phone), Vehicle (registration, make, model, model year), Quote (client/vehicle, selected coverages, indicative premium/currency, expiry, status), and Policy (client/vehicle, coverage and premium snapshot, policy number, start/end dates, status). Treat the demo as single-broker; defer broker ownership fields. Do not collect real driver's-license, date-of-birth, or address data.
- [x] **0.4 Define quote and premium rules.** Use a local deterministic demo-only rate table: `DEMO_BASIC` is USD 100.00 and `DEMO_PLUS` is USD 200.00. Quotes are valid for 7 days. These fictional values are not real-world insurance rates.
- [x] **0.5 Define policy lifecycle rules.** Issuing a valid quote creates an immediately `ACTIVE` policy effective today for a 1-year term. Cancellation is immediate and allowed only while active. A daily scheduled task marks policies `EXPIRED` after the end date. No renewal, backdating, future-dated policies, or `DRAFT` status in the MVP.
- [x] **0.6 Define access and privacy requirements.** The learning MVP has no authentication and must stay local-only with synthetic data. Before any deployment or use of real data, authentication, roles, and production data-protection requirements must be decided. Do not log personal data or full policy numbers; audit issue/cancel actions without personal details; demo data is resettable.
- [x] **0.7 Agree on API conventions.** Use `/api/v1` plural resources. Clients support create/retrieve/update and paginated list; quotes support create/retrieve only; policies support issue/retrieve/paginated list/cancel via `POST /api/v1/policies/{id}/cancellations`. Use page size 20 by default, maximum 100; `ProblemDetail` errors (`400`/`404`/`409`); `201` plus `Location` on creation; no deletes. Require `Idempotency-Key` for policy issuance.
- [x] **0.8 Resolve the policy-status instruction mismatch.** With explicit user approval, update `.github/copilot-instructions.md` to match the agreed MVP lifecycle and omit `DRAFT`.

## Phase 1: Prepare the foundation

- [x] **1.0 Align existing Java packages.** Moved the application and test classes to `com.example.policyassistant`; project identity was subsequently renamed in task 1.1.
- [x] **1.1 Rename project root and identifiers.** Renamed the project folder and Gradle/application names to `policyassistant`, renamed the application/test launcher classes, and removed only the empty old Java package folders.
- [x] **1.2 Create the feature and requirements register.** Created and reviewed `docs/features.md` with the agreed scope and acceptance criteria; maintain it as features are added or removed.
- [x] **1.3 Configure persistence settings.** PostgreSQL connection settings come from environment variables; Hibernate schema validation is enabled and Open Session in View is disabled.
- [x] **1.4 Verify database migration setup.** Flyway starts against Testcontainers PostgreSQL 18; the migration directory is currently empty. Local test prerequisites and command are documented in `docs/features.md`.
- [x] **1.5 Add the shared API error format.** Added safe `ProblemDetail` responses for validation failures and malformed request bodies. Add domain-specific not-found/conflict handlers alongside the features that introduce those exceptions.
- [x] **1.6 Decide on API documentation tooling.** Initially deferred until endpoint contracts were defined. Resolved after task 2.7: with user approval, added `springdoc-openapi-starter-webmvc-ui` 3.2.1, documented the Client endpoints, generate the spec through `OpenApiSpecTests`, and updated the Copilot instruction to the real command.

## Phase 2: Implement Client operations

- [x] **2.1 Define the Client API contract.** Require nonblank `name` and valid `email`; `phone` is optional. Use POST create, GET by UUID, PUT full update, and paginated GET list. Do not enforce email uniqueness; no delete endpoint.
- [x] **2.2 Add the Client database schema.** Added the `clients` table migration with UUID key, required nonblank name/email, optional phone, and approved field limits.
- [x] **2.3 Add the Client persistence model.** Added the Client entity and repository with UUID identity and a PostgreSQL persistence test.
- [x] **2.4 Implement Client creation.** Added a validated request DTO and transactional service operation, with unit tests for persistence success and repository failure propagation.
- [x] **2.5 Expose Client creation.** Added the create endpoint, response DTO mapping, `201` and `Location` behavior, and MVC tests for success and invalid input.
- [x] **2.6 Implement Client retrieval.** Added UUID-based service lookup, `GET /api/v1/clients/{id}`, a safe `404 ProblemDetail`, and tests for found/not-found behavior.
- [x] **2.7 Implement Client updates.** Added `PUT /api/v1/clients/{id}` with a separate `UpdateClientRequest`, optimistic locking (`V2` migration, `@Version`, `409 ProblemDetail`), and service/MVC/repository tests. Access rules are deferred to task 5.1.
- [ ] **2.8 Implement paginated Client listing.** Add the list service and endpoint with the agreed default/maximum page sizes and controller/service tests.

## Phase 3: Implement Quote operations

- [ ] **3.1 Define the Quote API contract.** Specify quote inputs, coverage representation, premium/currency output, expiry, and validation rules.
- [ ] **3.2 Add the Quote database schema and persistence model.** Add a Flyway migration, entity, and repository for the agreed fields; test persistence.
- [ ] **3.3 Implement premium calculation.** Implement only the agreed rating rules in a service with unit tests for normal and boundary cases.
- [ ] **3.4 Implement Quote creation.** Add the service and endpoint to create a quote, with validation and controller tests.
- [ ] **3.5 Implement Quote retrieval.** Add quote retrieval and tests, including not-found and expired-quote behavior.

## Phase 4: Implement Policy operations

- [ ] **4.1 Define the Policy API contract.** Specify policy response fields and issue, retrieve, list, and cancellation behavior; confirm renewal stays out of scope.
- [ ] **4.2 Add the Policy database schema and persistence model.** Add a Flyway migration, entity, status enum, and repository; test persistence.
- [ ] **4.3 Implement policy status rules.** Add explicit transition checks and unit tests for allowed and rejected transitions.
- [ ] **4.4 Implement policy issuance.** Issue a policy from a valid quote in a service transaction; test invalid, expired, and already-used quote cases.
- [ ] **4.5 Expose policy issuance.** Add the endpoint, response DTO, `201` and `Location` behavior, required `Idempotency-Key`, and controller tests.
- [ ] **4.6 Implement Policy retrieval and listing.** Add single-policy retrieval and a paginated list with not-found, access, and pagination tests.
- [ ] **4.7 Implement cancellation.** Add the cancellation operation and endpoint with transition, authorization, and error tests.
- [ ] **4.8 Protect concurrent updates and retries.** Add optimistic locking and verify idempotent policy-issuance retries, with tests for duplicate requests and conflicting updates.

## Phase 5: Secure and prepare for operation

- [ ] **5.1 Pre-deployment authentication gate.** Before any deployment or use of real data, choose and implement authentication, roles, and resource access checks, including access rules for Client updates (deferred from task 2.7). Do not add authentication to the local learning MVP; ask before adding dependencies.
- [ ] **5.2 Add audit records.** Record the agreed important actions without storing unnecessary personal data; test audit behavior.
- [ ] **5.3 Review privacy-safe logging.** Ensure personal data and full policy numbers are not logged; add or adjust focused tests where practical.
- [ ] **5.4 Add operational visibility.** Configure and verify health checks, structured logs, metrics, and tracing appropriate to the deployment.
- [ ] **5.5 Add full-stack integration coverage.** Use the configured PostgreSQL test approach to verify migrations and representative API-to-database flows.
- [ ] **5.6 Add delivery checks.** Configure or verify CI checks for build, tests, migration validation, and dependency/security scanning.
- [ ] **5.7 Review production readiness.** Check authorization boundaries, query performance/N+1 behavior, indexes, data retention, and deployment configuration.

## Task completion notes

For each completed task, record the date, files changed, verification command and outcome, and any follow-up task here. Keep entries concise; do not record personal or secret data.

- **2026-12-06 — Task 0.1:** Initially agreed on Java package `com.example.policyassistant`, project/application name `demo_lab_1`, and Spring Boot `4.2.0`. The project/application name was later changed to `policyassistant` in task 1.1.
- **2026-12-06 — Task 0.2:** Agreed on a simulated private passenger motor policy learning demo and the listed first-release exclusions. Planning record updated in this file; no source/code files changed. Verification: scope confirmed by the user. Follow-up: task 0.3 to agree on core data and ownership.
- **2026-12-06 — Task 0.3:** Agreed on the suggested minimal demo data model and single-broker scope, with no real driver's-license, date-of-birth, or address data. Planning record updated in this file; no source/code files changed. Verification: choices confirmed by the user. Follow-up: task 0.4 to agree on demo quote and premium rules.
- **2026-12-06 — Task 0.4:** Agreed on fictional USD 100.00/200.00 fixed demo rates and a 7-day quote validity. Updated `docs/plan.md` and this task list; no source/code files changed. Verification: values confirmed by the user. Follow-up: task 0.5 to agree on policy lifecycle rules.
- **2026-12-06 — Task 0.5:** Agreed on immediate activation for a 1-year policy issued from a valid quote, immediate cancellation while active, and expiry via a daily scheduled task; renewal, backdating, future dates, and `DRAFT` are excluded. Updated `docs/plan.md` and this task list; no source/code files changed. Verification: rules confirmed by the user. Follow-up: task 0.8 requires explicit approval before reconciling the Copilot instructions' `DRAFT` requirement.
- **2026-12-06 — Task 0.6:** Agreed on no authentication in the local-only learning MVP; use synthetic data, keep it non-public, avoid personal data in logs, audit issue/cancel actions without personal details, and make demo data resettable. Updated `docs/plan.md` and this task list; no source/code files changed. Verification: requirements confirmed by the user. Follow-up: decide and implement authentication/roles before any deployment or real data.
- **2026-12-06 — Task 0.7:** Agreed on `/api/v1` endpoints, pagination/error conventions, no delete operations, and idempotent policy issuance. Updated `docs/plan.md` and this task list; no source/code files changed. Verification: conventions confirmed by the user. Follow-up: task 1.0 and remaining implementation tasks require separate approval before code changes.
- **2026-12-06 — Task 0.8:** With user approval, updated `.github/copilot-instructions.md` to match the agreed policy lifecycle and omit `DRAFT`; updated this task list. Verification: reviewed the edited instruction and task entries. No application code changed.
- **2026-12-06 — Task 1.0:** Changed files: application and test classes under `src/main/java/com/example/policyassistant/` and `src/test/java/com/example/policyassistant/`. Updated package declarations and required Javadocs; dependencies unchanged. Verification: `./gradlew test` passed with Java 21 after Docker became available. Follow-up: task 1.1, rename the project root and identifiers.
- **2026-12-06 — Task 1.1:** Renamed project root `demo_lab_1/` to `policyassistant/`; changed `settings.gradle`, `src/main/resources/application.properties`, application/test launcher class names, `.github/copilot-instructions.md`, and this task list. Removed only the empty old Java package directories; moved `docs/NOTES.md` intact without editing it. Verification: `./gradlew test` passed with Java 21 and Docker from the renamed project root.
- **2026-12-06 — Task 1.2:** Created and reviewed `docs/features.md` with the user. Verification: content approved; documentation-only change, no tests required.
- **2026-12-06 — Task 1.3:** Changed `src/main/resources/application.properties` to read PostgreSQL connection settings from `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD`, enable Hibernate schema validation, and disable Open Session in View. Verification: `./gradlew test` passed with Java 21 and Testcontainers PostgreSQL.
- **2026-12-06 — Task 1.4:** Changed the Testcontainers image to `postgres:18-alpine` and documented local testing in `docs/features.md`. Verification: `./gradlew test` passed; Flyway connected to PostgreSQL 18.7 and validated 0 migrations. The empty-migrations warning is expected before schema tasks.
- **2026-12-06 — Task 1.5:** Added `common/error/ApiExceptionHandler.java` and MVC tests for validation failures and malformed JSON. Verification: targeted `ApiExceptionHandlerTests` and full `./gradlew test` passed with Java 21 and Docker.
- **2026-12-06 — Task 1.6:** Decided to defer OpenAPI tooling until endpoint contracts are defined; no dependency was added. The user declined changing `.github/copilot-instructions.md`, so it remains unchanged and must be revisited before implementation.
- **2026-12-06 — Task 2.1:** Agreed on the Client fields, endpoints, validation, UUID identity, and no email uniqueness. Updated `docs/features.md` and this task list; no code changed. Follow-up: task 2.2, Client schema.
- **2026-12-06 — Task 2.2:** Added `src/main/resources/db/migration/V1__create_clients.sql` with the approved `clients` schema. Verification: `./gradlew test` passed; Flyway validated and applied migration V1 against PostgreSQL 18.7.
- **2026-12-06 — Task 2.3:** Added `client/domain/Client.java`, `client/repository/ClientRepository.java`, and `ClientRepositoryTests.java`. Verification: targeted repository test and full `./gradlew test` passed with Java 21 and Testcontainers PostgreSQL.
- **2026-12-07 — Task 2.4:** Added `client/dto/CreateClientRequest.java`, `client/service/ClientService.java`, and `client/service/ClientServiceTests.java`; updated the Client field limits in `docs/features.md`. Verification: targeted `ClientServiceTests` and full `./gradlew test` passed with Java 21. Reviewed and approved by the user. Follow-up: task 2.5, expose Client creation through the API.
- **2026-12-07 — Task 2.5:** Added `client/controller/ClientController.java`, `client/dto/ClientResponse.java`, and `ClientControllerTests.java`. Verification: targeted `ClientControllerTests` and full `./gradlew test` passed with Java 21. Reviewed and approved by the user. Follow-up: task 2.6, implement Client retrieval.
- **2026-12-07 — Task 2.6:** Added `client/service/ClientNotFoundException.java`; extended the Client service/controller and `common/error/ApiExceptionHandler.java`; added service and MVC tests for found/not-found behavior. Verification: targeted Client service/controller and API exception tests, plus full `./gradlew test`, passed with Java 21. Reviewed and approved by the user. Follow-up: task 2.7, implement Client updates.
- **2026-12-07 — Repository setup:** Initialised a git repository (`main`) with a baseline commit of tasks 0.1–2.6.
- **2026-12-07 — Task 2.7:** Added `client/dto/UpdateClientRequest.java` and `db/migration/V2__add_client_version.sql`; added `update(...)` and a `@Version` field to `Client`; added `ClientService.updateClient`, `PUT /api/v1/clients/{id}`, and a `409` optimistic-locking handler in `ApiExceptionHandler`. Added service, MVC, and repository (version increment and stale-update) tests; switched MVC tests from field to constructor injection of `MockMvc`. Updated `docs/features.md` (Client status, optimistic locking, migration notes). With user approval, access rules were deferred to task 5.1. Verification: full `./gradlew test` passed (21 tests) with Java 21; Flyway applied V1 and V2 on PostgreSQL. Reviewed and approved by the user. Follow-up: task 2.8, paginated Client listing.
- **2026-12-07 — Task 1.6 (resolved):** With user approval, added `org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.1` (built against Spring Boot 4.2.0) to `build.gradle`; added `common/openapi/OpenApiConfiguration.java` (API title/description) and OpenAPI annotations on `ClientController`; added `OpenApiSpecTests`, which checks the Client paths and writes `build/openapi/openapi.json`. Chose not to use the springdoc Gradle plugin because it needs a running database to start the app. Updated `.github/copilot-instructions.md` (replaced the non-existent `openApiGenerate` command) and `docs/features.md`. Verification: full `./gradlew test` passed (22 tests) and the targeted `OpenApiSpecTests` command produced the spec. Reviewed and approved by the user.
