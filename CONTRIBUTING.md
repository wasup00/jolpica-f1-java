# Contributing to jolpica-f1-java

## Development Setup

### Prerequisites

- Java 21+
- Maven 3.9+ (or use the included Maven Wrapper `./mvnw`)

### Build

```bash
./mvnw compile
```

### Run Tests

```bash
./mvnw test
```

To include slow tests (retry/backoff tests):

```bash
./mvnw test -Dgroups=slow
```

### Full Verification

```bash
./mvnw verify
```

## Project Structure

```
src/main/java/com/jolpicaf1/
  JolpicaF1Client.java          # Main entry point
  JolpicaF1ClientBuilder.java   # Client builder
  JolpicaConfig.java            # Constants
  client/
    RequestExecutor.java        # HTTP execution with retry
    UrlBuilder.java             # URL construction
    PaginationHandler.java      # Multi-page fetching
  request/                      # Fluent request builders (one per endpoint)
  model/                        # Jackson-annotated records
    tables/                     # Table wrapper records
  response/                     # Typed response wrappers
  ratelimit/                    # Bucket4j rate limiter
  exception/                    # Sealed exception hierarchy
```

## Adding a New Endpoint

1. Add the model record(s) in `model/`
2. Add the table wrapper in `model/tables/` if needed
3. Update `MRData` to include the new table field
4. Create a response wrapper in `response/`
5. Create the request builder in `request/`
6. Add the entry point method in `JolpicaF1Client`
7. Add test fixtures and tests
8. Update the README

## Code Style

- Use Java records for immutable data
- `@JsonIgnoreProperties(ignoreUnknown = true)` on all records
- Fluent builder pattern for request construction
- All public API should have Javadoc
