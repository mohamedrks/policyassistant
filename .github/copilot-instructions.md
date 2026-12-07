# Copilot instructions: policyassistant

## Project
- Insurance policy management REST API used by brokers. Main domain objects: Client, Policy, Quote.
- Java 21, Spring Boot 4, Gradle (Groovy DSL). Base package: `com.example.policyassistant`.
- Build with `./gradlew build`. Run tests with `./gradlew test`.
- After every change, run the tests and fix any failures before saying the task is done.

## Architecture
- Package by feature: `policy/`, `client/`, `quote/`. Each feature has its own controller, service, repository, dto and domain classes.
- Layers: Controller -> Service -> Repository. Controllers contain no business logic. Repositories are only called from services.
- Constructor injection only, with `final` fields. Never use field injection (`@Autowired` on fields).
- No Lombok. Use Java records for DTOs and value objects.

## REST API
- Base path `/api/v1`. Use plural nouns, e.g. `/api/v1/policies/{id}`.
- Status codes: 201 with a `Location` header on create, 204 on delete, 400 for validation errors, 404 when not found, 409 for conflicts (e.g. invalid status change).
- Never return JPA entities from controllers. Map them to response records.
- Validate request bodies with `@Valid` and Bean Validation annotations.
- Handle errors in one `@RestControllerAdvice` that returns `ProblemDetail`. Never expose stack traces or internal exception messages.
- List endpoints are paginated with `Pageable`: default size 20, maximum 100.

## Persistence
- Spring Data JPA.
- All schema changes go through Flyway migrations in `src/main/resources/db/migration`, named `V{n}__description.sql`. Never edit a migration that already exists; add a new one.
- Set `spring.jpa.hibernate.ddl-auto=validate` and `spring.jpa.open-in-view=false`.
- Primary keys are UUIDs. Entities that can be updated concurrently have a `@Version` field.
- Avoid N+1 queries: use fetch joins or `@EntityGraph` when loading relations.
- Put `@Transactional` on service methods; use `readOnly = true` for queries. Never call external services inside a transaction.

## Domain rules
- Money: `BigDecimal` with scale 2 plus a currency code. Never use `double` or `float` for money.
- Dates: `LocalDate` for policy start and end dates, `Instant` (UTC) for timestamps.
- For the learning MVP, policy statuses are ACTIVE, CANCELLED, and EXPIRED. Issuing a valid quote creates an ACTIVE policy effective today for a 1-year term; cancellation is allowed only while active, and a daily scheduled task marks policies EXPIRED after the end date. Status changes only happen through service methods that check the transition is allowed. DRAFT policies, renewals, backdating, and future-dated policies are out of scope.

## Security and data protection
- Never log personal data (names, emails, phone numbers, addresses) or full policy numbers. Mask them if they must appear.
- No secrets, passwords or API keys in code or config files. Read them from environment variables.
- Only use parameterised queries. Never build SQL by concatenating strings.

## Testing
- JUnit 5, AssertJ and Mockito.
- Every service method has unit tests, including failure cases.
- Every endpoint has a `@WebMvcTest` slice test covering success, validation error and not found.
- Repository and integration tests use Testcontainers PostgreSQL (or H2 if Docker is not available).
- Test names describe behaviour, e.g. `cancelPolicy_whenAlreadyCancelled_returnsConflict`.
- Unit tests should not depend on the database. Use mocks for repositories and external services.
- Integration tests should use a real database and test the full stack, including the REST API, service layer and repository layer.

## Code style
- Small, focused methods with clear names. No commented-out code.
- `Optional` only as a return type, never as a field or parameter.
- Log with SLF4J. Never use `System.out.println`.

## How to work
- For changes touching more than one file, propose a short plan first and wait for my approval.
- Do not add new dependencies without asking.
- Keep changes focused on the task. Do not refactor unrelated code.
- If a requirement is unclear, ask instead of guessing.

## Documentation
- Each public class and method has a Javadoc comment describing its purpose. Use `@param`, `@return` and `@throws` tags where appropriate.
- Use OpenAPI annotations (springdoc-openapi) to document every REST endpoint: `@Tag` on controllers, `@Operation` and an `@ApiResponse` for each status code it can return, with `ProblemDetail` as the error schema.
- Generate the OpenAPI spec with `./gradlew test --tests 'com.example.policyassistant.OpenApiSpecTests'`; it is written to `build/openapi/openapi.json`. While the app runs, the spec is served at `/v3/api-docs` and Swagger UI at `/swagger-ui.html`. Extend `OpenApiSpecTests` with checks for each new endpoint.
- Each Flyway migration has a comment at the top describing what it does.
- Use `README.md` files in feature packages to explain the purpose of the package and any important details.
- Use `CHANGELOG.md` to document changes that affect users of the API.
- Use `SECURITY.md` to describe how to report security issues.
- Use `CODE_OF_CONDUCT.md` to describe expected behaviour in the community.
- Use `LICENSE` to describe the license of the project.
- Use `NOTICE` to describe any third-party dependencies and their licenses.
- Maintain a document to track the features and requirements of the project and it has to be updated and maintained if something is added or removed. Use `docs/features.md` to track features and requirements.
