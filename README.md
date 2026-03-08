# jolpica-f1-java

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
[![Java](https://img.shields.io/badge/Java-21+-orange.svg)](https://openjdk.org/)

Type-safe Java SDK for the [Jolpica F1 API](https://api.jolpi.ca/ergast/f1/) — the community successor to the Ergast Motor Racing Database. Access Formula 1 data from 1950 to the present with a fluent, type-safe API.

## Features

- **Type-safe** — All responses map to Java records, no raw JSON
- **Fluent API** — `client.results().season(2024).driver("hamilton").fetch()`
- **Rate-limit aware** — Built-in dual token-bucket (4 req/s + 500 req/hr)
- **Automatic pagination** — `fetchAll()` and lazy `stream()` modes
- **Async-ready** — Every method has sync + `CompletableFuture` variants
- **Lightweight** — JDK `HttpClient` + Jackson only, no heavy frameworks
- **Testable** — `HttpClient` is injectable for mocking

## Installation

### Maven

```xml
<dependency>
    <groupId>io.github.guillaumefalourd</groupId>
    <artifactId>jolpica-f1-java</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle

```groovy
implementation 'io.github.guillaumefalourd:jolpica-f1-java:1.0.0'
```

## Quick Start

```java
try (JolpicaF1Client client = JolpicaF1Client.create()) {
    // Get all drivers for 2024
    DriverResponse drivers = client.drivers().season(2024).fetch();
    drivers.drivers().forEach(d ->
        System.out.println(d.givenName() + " " + d.familyName()));
}
```

## Usage Examples

### Race Results

```java
// Get race results for a specific round
RaceResponse results = client.results().season(2024).round(1).fetch();

// Get Hamilton's results at Monza
RaceResponse hamilton = client.results()
    .driver("hamilton")
    .circuit("monza")
    .fetch();
```

### Standings

```java
// Current driver standings
StandingsResponse standings = client.driverStandings()
    .season("current")
    .fetch();

// Constructor standings
StandingsResponse constructors = client.constructorStandings()
    .season(2024)
    .fetch();
```

### Qualifying

```java
RaceResponse qualifying = client.qualifying()
    .season(2024)
    .round(1)
    .fetch();
```

### Lap Times

```java
RaceResponse laps = client.laps()
    .season(2024)
    .round(1)
    .limit(100)
    .fetch();
```

### Pit Stops

```java
RaceResponse pitStops = client.pitStops()
    .season(2024)
    .round(1)
    .fetch();
```

### Sprint Results

```java
RaceResponse sprint = client.sprint().season(2024).fetch();
```

### Circuits, Seasons, Status

```java
CircuitResponse circuits = client.circuits().season(2024).fetch();
SeasonResponse seasons = client.seasons().fetch();
StatusResponse status = client.status().fetch();
```

### Async Usage

```java
client.drivers().season(2024).fetchAsync()
    .thenAccept(resp -> resp.drivers().forEach(System.out::println));
```

### Pagination

```java
// Fetch ALL laps (auto-paginate through all pages)
RaceResponse allLaps = client.laps()
    .season(2024).round(1)
    .limit(100)
    .fetchAll();

// Lazy stream
client.drivers().stream().forEach(driver ->
    System.out.println(driver.familyName()));
```

### Custom Configuration

```java
JolpicaF1Client custom = JolpicaF1Client.builder()
    .userAgent("my-f1-app/1.0")
    .noRateLimiting()           // disable rate limiting
    .httpClient(myHttpClient)    // inject custom HttpClient
    .build();
```

### Error Handling

```java
try {
    var data = client.drivers().season(2024).fetch();
} catch (JolpicaApiException e) {
    System.err.println("HTTP " + e.statusCode());
} catch (JolpicaNetworkException e) {
    System.err.println("Network error: " + e.getMessage());
} catch (JolpicaParseException e) {
    System.err.println("Parse error: " + e.getMessage());
}
```

## All Endpoints

| Method | Returns | Description |
|--------|---------|-------------|
| `client.drivers()` | `DriverResponse` | Driver information |
| `client.constructors()` | `ConstructorResponse` | Constructor information |
| `client.circuits()` | `CircuitResponse` | Circuit information |
| `client.races()` | `RaceResponse` | Race schedule/info |
| `client.results()` | `RaceResponse` | Race results |
| `client.qualifying()` | `RaceResponse` | Qualifying results |
| `client.sprint()` | `RaceResponse` | Sprint results |
| `client.laps()` | `RaceResponse` | Lap timing data |
| `client.pitStops()` | `RaceResponse` | Pit stop data |
| `client.driverStandings()` | `StandingsResponse` | Driver standings |
| `client.constructorStandings()` | `StandingsResponse` | Constructor standings |
| `client.seasons()` | `SeasonResponse` | Season list |
| `client.status()` | `StatusResponse` | Finish status codes |

## Filters

All request builders support these filters:

```java
.season(2024)              // or .season("current")
.round(1)                  // or .round("last"), .round("next")
.driver("hamilton")
.constructor("ferrari")
.circuit("monza")
.grid(1)                   // starting grid position
.result(1)                 // finish position
.fastest(1)                // fastest lap rank
.status(1)                 // finish status ID
.limit(100)                // results per page (max 1000)
.offset(30)                // pagination offset
```

## Rate Limiting

The SDK enforces the Jolpica API rate limits client-side:
- **Burst**: 4 requests per second
- **Sustained**: 500 requests per hour

Disable with `.noRateLimiting()` on the builder (e.g., for testing).

## Requirements

- Java 21+
- No additional runtime dependencies beyond Jackson and Bucket4j

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for development setup and guidelines.

## License

[Apache License 2.0](LICENSE)

## Acknowledgments

- [Jolpica F1 API](https://github.com/jolpica/jolpica-f1) — the API this SDK wraps
- [Ergast](http://ergast.com/mrd/) — the original F1 database API
