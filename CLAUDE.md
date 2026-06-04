# Flashcards MCP

## Code conventions

### Java

#### Package structure

- Colocate related files (entity, repository, service, DTO, resource) in one package

#### Code style

- Repository classes must be package-private (no `public` modifier)

#### Annotations

- `@Transactional` on service classes that write data (Jakarta)

#### Error handling

- Throw exceptions from `exception` package: `NotFoundException`, `BadRequestException`, `ConflictException`,
  `ForbiddenException`, `UnauthorizedException`
- Throw from service layer, not repositories
- Message format: `"Entity not found: " + id`

#### Enum IDs

- Enums with database-stored values use sequential integer IDs: `PENDING(1), ACTIVE(2)`
- Provide `@Converter(autoApply = true)` for JPA and `fromId(int)` static method

#### Projections

- Use Panache `.project(Type.class)` for typed query projections
- Projection is a `record` with `@ProjectedFieldName` per field, colocated with the repository
- `@ProjectedFieldName` accepts HQL expressions, including aggregates like `SUM(weight)` — handy for `GROUP BY` queries

### SQL

- Foreign keys: `on delete cascade on update restrict`, defined as table constraints
- Table names prefixed with `flashcards_`

### Flyway migrations

- Location: `src/main/resources/db/migration/`
- Naming: `V<major>.<minor>.<patch>.<seq>__<description>.sql` (e.g., `V0.1.0.1__create_deck_and_card_tables.sql`)

### Configuration

- Custom properties under `flashcards:` namespace in `application.yaml`
- Kebab-case keys

### Commit messages

- Format: `<Action> <what changed> (#<PR>)`
- Actions: `Add`, `Remove`, `Rename`, `Extract`, `Split`, `Fix`
