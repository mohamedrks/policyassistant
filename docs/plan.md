# Insurance Policy API Plan

## Recommendation

Start with a modular monolith with clear feature boundaries. This is simpler to operate than microservices while leaving room to separate high-volume areas later if needed.

This is a **learning demo**, not a production insurance system. The first release is a simulated private passenger motor policy API for a single broker, with one vehicle per quote/policy. Use synthetic data only. Do not present its coverage or pricing as real insurance offers or legal/underwriting guidance.

## 1. Define the domain and policy lifecycle

Agree on core entities and rules before building endpoints:

- **Client** — customer identity and contact details.
- **Quote** — proposed coverage, premium, and validity period.
- **Policy** — issued contract, coverage, dates, premium, and status.
- **Policy lifecycle** — issuing a valid quote creates an immediately `ACTIVE` policy effective today for a 1-year term. An active policy can be cancelled immediately or marked `EXPIRED` after its end date by a daily scheduled task. Renewal, backdating, future-dated policies, and `DRAFT` policies are out of scope for the first release.

## 2. Establish the foundation

- Java 21, Spring Boot, Gradle, PostgreSQL, and Flyway migrations.
- Feature-based packages: `client`, `quote`, `policy`, plus shared configuration and error handling.
- Configuration and secrets via environment variables; separate local, test, and production settings.
- Database validation at startup and migrations for all schema changes.

## 3. Design the API contract

Use `/api/v1` with plural resource names and define request/response DTOs before implementation. The first release includes:

- Clients: create, retrieve, update, and paginated list.
- Quotes: create and retrieve; create a new quote rather than revising an existing one.
- Policies: issue from a quote, retrieve, paginated list, and cancel through `POST /api/v1/policies/{id}/cancellations`.

Use page size 20 by default and cap it at 100. Validate request bodies and return consistent `ProblemDetail` errors (`400` for validation, `404` for missing resources, and `409` for conflicts). Return `201` with a `Location` header on creation. Require an `Idempotency-Key` when issuing a policy to make safe retries possible. Do not expose delete endpoints in this demo. Claims, payments, multi-vehicle/commercial products, and real insurer integrations are out of scope for the first release.

For this learning demo, quotes use a deterministic fictional rate table: `DEMO_BASIC` costs USD 100.00 and `DEMO_PLUS` costs USD 200.00. Quotes are valid for 7 days. These values are illustrative only and must not be used as real-world motor insurance prices.

## 4. Implement business logic and persistence

- Keep controllers thin: **Controller → Service → Repository**.
- Use transactions at service boundaries and read-only transactions for queries.
- Use UUIDs, optimistic locking where concurrent updates are possible, and indexes for common lookup paths.
- Store money as `BigDecimal` plus currency; avoid floating-point values.
- Keep policy and quote status changes behind explicit domain/service operations.

## 5. Build in security, privacy, and auditability

- Keep the learning demo single-broker, unauthenticated, local-only, and use synthetic data only. Do not expose it publicly or use real personal data.
- Avoid logging personal data and full policy numbers.
- Record an audit trail for important actions such as issuing or cancelling a policy.
- Before any deployment or use of real data, choose and implement authentication and roles, and review jurisdiction-specific retention, deletion, and data-protection requirements.

## 6. Test and operate it reliably

- Unit-test domain and service rules, including invalid lifecycle transitions.
- Add controller tests for success, validation, and not-found behavior.
- Use PostgreSQL integration tests (Testcontainers where available).
- Add health checks, structured logs, metrics, tracing, and alerts.
- Define CI checks for tests, build, dependency/security scanning, and database migration validation.

## Suggested delivery order

1. Confirm domain rules and API contracts.
2. Build the client foundation.
3. Implement quotes and premium calculation rules.
4. Implement policy issuance and lifecycle operations.
5. Add authorization, audit trail, and operational monitoring.
6. Review production readiness, compliance requirements, and performance before any production use.

## Early decision

For this learning demo, premium calculation is a local, deterministic fictional rate table; no external rating service is planned. Before any production use, the product line, jurisdiction, coverage wording, rating rules, regulatory obligations, security, and operational requirements would need a separate domain and compliance review.
