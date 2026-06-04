# flashcards-mcp

## Rules

- Never add Co-Authored-By lines to git commit messages

## Code conventions

### Java

#### Package structure

- Colocate related files (entity, repository, service, DTO, resource) in one package

#### Code style

- Initialize fields in constructors, not inline
- `final var` for local variables, `final` for method arguments and class fields
- Repository classes must be package-private (no `public` modifier)
- Parameterized logging: `log.info("Message: {}", value)`
- Prefer Java Stream API over `for`/`while` loops for collection iteration and transformation

#### Annotations

- `@AllArgsConstructor` + `private final` fields for constructor injection (Lombok). No `@Inject` on fields
- `@Slf4j` for logging (Lombok)
- `@ApplicationScoped` on services and repositories (Jakarta)
- `@Transactional` on service classes that write data (Jakarta)
- `@ConfigMapping(prefix = "...")` for typed configuration interfaces (Quarkus)

#### Error handling

- Throw exceptions from `exception` package: `NotFoundException`, `BadRequestException`, `ConflictException`,
  `ForbiddenException`, `UnauthorizedException`
- Throw from service layer, not repositories
- Message format: `"Entity not found: " + id`

#### Logging levels

- `debug` — detailed diagnostics
- `info` — significant events (auth, state changes)
- `warn` — recoverable issues (invalid input, failed ops)
- `error` — unexpected failures, exceptions

#### Enum IDs

- Enums with database-stored values use sequential integer IDs: `PENDING(1), ACTIVE(2)`
- Provide `@Converter(autoApply = true)` for JPA and `fromId(int)` static method

#### Projections

- Use Panache `.project(Type.class)` for typed query projections
- Projection is a `record` with `@ProjectedFieldName` per field, colocated with the repository
- `@ProjectedFieldName` accepts HQL expressions, including aggregates like `SUM(weight)` — handy for `GROUP BY` queries

### SQL

- Lowercase everything (tables, columns, keywords)
- `create table if not exists`
- Primary keys: `bigint generated always as identity`
- Prefer `not null`
- Foreign keys: `on delete cascade on update restrict`, defined as table constraints
- Timestamps: `timestamp with time zone`
- Opening `(` on the same line as `create table`
- Table names prefixed with `flashcards_`

### Flyway migrations

- Location: `src/main/resources/db/migration/`
- Naming: `V<major>.<minor>.<patch>.<seq>__<description>.sql` (e.g., `V0.1.0.1__create_deck_and_card_tables.sql`)

### Configuration

- Custom properties under `flashcards:` namespace in `application.yaml`
- Kebab-case keys
- Use `@ConfigMapping` interfaces, not `@ConfigProperty`

### Commit messages

- Format: `<Action> <what changed> (#<PR>)`
- Actions: `Add`, `Remove`, `Rename`, `Extract`, `Split`, `Fix`
