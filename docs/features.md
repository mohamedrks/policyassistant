# Features and Requirements

This document tracks the agreed scope and acceptance criteria for the insurance policy API learning demo. Keep it aligned with [plan.md](./plan.md) and [implementation-tasks.md](./implementation-tasks.md) as requirements change.

## Scope and guardrails

- Simulated private passenger motor policies for a single broker; one vehicle per quote and policy.
- Learning demo only. Keep the application local-only and use synthetic data. Do not expose it publicly or use it for real policies or personal data.
- Coverage labels and prices are fictional examples, not real insurance products, rates, or legal/underwriting guidance.

## Functional requirements

| Status | Feature | Acceptance criteria |
| --- | --- | --- |
| In progress | Client management | `POST /api/v1/clients` creates a client with required nonblank `name` (maximum 120 characters) and valid `email` (maximum 254 characters), plus optional `phone` (maximum 32 characters); `GET /api/v1/clients/{id}` retrieves one; `PUT /api/v1/clients/{id}` replaces editable fields (same validation as create; an omitted or `null` `phone` clears it) and returns `409` if the client was modified concurrently; `GET /api/v1/clients?page=0&size=20` lists clients. Use UUID identifiers. Do not enforce email uniqueness. No delete endpoint. Implemented: create, retrieve, update. Remaining: paginated listing. |
| Planned | Quote creation | Create a quote for a client and one vehicle using a selected demo coverage option. Store the quoted premium and currency, and make the quote valid for 7 days. |
| Planned | Demo rating | `DEMO_BASIC` has a fictional fixed price of USD 100.00; `DEMO_PLUS` has a fictional fixed price of USD 200.00. Do not use real-world risk factors or describe these as real offers. |
| Planned | Quote retrieval | Retrieve a quote by UUID. To change a quote, create a new quote rather than revising the existing one. |
| Planned | Policy issuance | Issue a policy from a valid quote. Require an `Idempotency-Key` so a retried request does not create duplicate policies. |
| Planned | Policy retrieval and listing | Retrieve one policy by UUID and list policies with pagination. |
| Planned | Policy cancellation | Cancel an active policy through `POST /api/v1/policies/{id}/cancellations`; cancellation takes effect immediately. |
| Planned | Policy expiry | Issued policies start as `ACTIVE` today and have a 1-year term. A daily scheduled task marks policies `EXPIRED` after the end date. |

## API requirements

- Base path `/api/v1`; use plural resource names.
- Paginated list endpoints use a default page size of 20 and a maximum of 100.
- Validate request bodies and return consistent `ProblemDetail` responses: `400` for validation errors, `404` for missing resources, and `409` for conflicts.
- Creation returns `201 Created` with a `Location` header.
- Do not add delete endpoints in this demo.
- Document every endpoint with OpenAPI annotations. The spec is served at `/v3/api-docs` and Swagger UI at `/swagger-ui.html` while the app runs; these are acceptable for the local-only demo but must be reviewed (disabled or protected) before any deployment.

## Data, privacy, and operations

- Use optimistic locking (`version` column) on entities that can be updated concurrently; a stale update returns `409`.
- Use UUID identifiers, `BigDecimal` with scale 2 for amounts, and an explicit ISO currency code.
- Use `LocalDate` for policy start/end dates and `Instant` for timestamps.
- Use synthetic client data only. Do not collect driver's-license numbers, dates of birth, or addresses.
- Do not log personal data or full policy numbers. Audit policy issue/cancellation actions without storing unnecessary personal details.
- Authentication is excluded from the local learning MVP. Authentication, roles, and production data-protection requirements must be decided before any deployment or use of real data.
- Use Flyway for schema changes; do not edit an existing migration.

## Local verification

- Use Java 21 and have Docker Desktop or another Docker-compatible engine running.
- From the project root, run `./gradlew test`. Tests start PostgreSQL 18 with Testcontainers, so a separate local database is not required for the test suite.
- Generate the OpenAPI spec with `./gradlew test --tests 'com.example.policyassistant.OpenApiSpecTests'`; it is written to `build/openapi/openapi.json`.
- Flyway runs against the test database during application startup and applies the migrations in `src/main/resources/db/migration` (currently `V1__create_clients.sql` and `V2__add_client_version.sql`). Add a new migration for each schema change.

## Out of scope for the first release

- Renewal, claims, payments, multi-vehicle or commercial products, and real insurer integrations.
- Public deployment, real customer/policy data, real insurance rating, or claims of regulatory compliance.
- Policy drafts, backdating, and future-dated policies.

## Open details to confirm before implementation

- Exact coverage descriptions and validation rules for the two demo coverage labels.
- Exact end-of-term boundary and timezone behavior for expiry.
- Whether quote reuse is always forbidden or only duplicate issuance retries are blocked.

A feature moves from **Planned** to **In progress** when its first part is implemented, and to **Done** once it is fully implemented, tested, and reviewed with the user.
