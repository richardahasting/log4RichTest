# log4Rich Spring Boot Test Harness

A Spring Boot 3.2 application that serves as a comprehensive test harness for the log4Rich logging framework. It validates the full logging chain -- SLF4J to log4j2 API to log4Rich -- in a realistic application context with multiple Spring subsystems generating log output.

## What It Tests

The harness exercises the log4j2-log4Rich bridge across a wide range of scenarios:

- **Log levels**: TRACE, DEBUG, INFO, WARN, ERROR, and FATAL via both the log4j2 API and SLF4J
- **Parameterized logging**: Messages with varying numbers of parameters, complex objects, arrays, and null values
- **Exception logging**: Stack traces, nested exception chains, and exceptions combined with parameterized messages
- **MDC / ThreadContext**: log4j2 ThreadContext (put/get/clear), NDC stack operations (push/pop), and SLF4J MDC interop
- **Markers**: SQL, AUDIT, PERFORMANCE markers including nested/parent markers
- **Supplier-based lazy logging**: log4j2 lambda-style deferred evaluation
- **Message objects**: SimpleMessage and formatted message variants
- **Performance**: Configurable burst logging (up to N messages) with timing metrics
- **Spring subsystem logging**: Hibernate/JPA SQL output, Spring Security authentication, Spring Cache (Caffeine), async task execution, scheduled tasks, and AOP aspect-around advice
- **Actuator integration**: Health checks and runtime logger-level management via `/actuator/loggers`

## Prerequisites

- Java 17 or later
- Maven 3.x
- The following artifacts installed in your local Maven repository (`~/.m2/repository`):
  - `com.log4rich:log4Rich:1.0.4`
  - `com.log4rich:log4j2-log4Rich:1.0.0`

The included `runme.sh` script automates building and installing the dependencies from sibling project directories before starting the harness.

## Build and Run

Install the dependencies first (if not already in your local Maven repo):

```
cd /path/to/log4Rich && mvn clean install -DskipTests
cd /path/to/log4j2-log4Rich && mvn clean install -DskipTests
```

Then build and run the test harness:

```
mvn clean compile
mvn spring-boot:run
```

The application starts on port 8080. An in-memory H2 database is used so no external database is required.

## Test Endpoints

Once the application is running, use these endpoints to trigger logging scenarios:

| Endpoint | Description |
|---|---|
| `GET /api/log/test` | Basic logging across all levels with parameterized messages |
| `GET /api/log/levels` | Explicit test of every log level and `isEnabled` checks |
| `GET /api/log/exception` | Exception and nested exception logging |
| `GET /api/log/mdc` | MDC/ThreadContext and NDC stack operations |
| `GET /api/log/markers` | Marker-based logging (SQL, AUDIT, PERFORMANCE) |
| `GET /api/log/lazy` | Supplier-based lazy evaluation logging |
| `GET /api/log/messages` | Message object logging |
| `GET /api/log/performance?count=10000&withMdc=false` | Burst performance test |
| `GET /api/log/comprehensive` | Runs all logging scenarios in sequence |
| `GET /api/data/users` | List users (exercises JPA/Hibernate SQL logging) |
| `POST /api/data/users/generate?count=5` | Generate test users |
| `GET /api/data/users/active` | Query active users |
| `GET /api/data/users/search?pattern=test&async=false` | Search users (sync or async) |
| `GET /actuator/health` | Health check |
| `GET /actuator/loggers` | View and change logger levels at runtime |
| `/h2-console` | H2 database web console (sa / no password) |

## Project Structure

```
src/main/java/com/log4rich/test/
  Log4RichTestApplication.java        Main class; startup logging and system info
  controller/
    LoggingTestController.java         REST endpoints for all logging scenarios
    DataController.java                CRUD endpoints exercising JPA/Hibernate logging
  service/
    UserService.java                   Transactional service with caching and async methods
    ScheduledTaskService.java          Scheduled tasks (heartbeat, stats, cron)
  model/
    User.java                          JPA entity
  repository/
    UserRepository.java                Spring Data JPA repository
  config/
    AsyncConfig.java                   Async executor configuration
    CacheConfig.java                   Caffeine cache configuration
    SecurityConfig.java                Spring Security configuration
  aspect/
    LoggingAspect.java                 AOP aspect for controller/service method logging
src/main/resources/
  application.properties               Logging levels, H2, JPA, actuator configuration
```

## Logging Chain

The application replaces Spring Boot's default Logback with the following chain:

```
SLF4J API  -->  log4j-slf4j2-impl  -->  log4j2 API (provided by log4j2-log4Rich)  -->  log4Rich
```

Spring Boot's `spring-boot-starter-logging` is excluded from every starter dependency. The `log4j-slf4j2-impl` binding routes SLF4J calls to the log4j2 API, which is implemented by the log4j2-log4Rich bridge rather than the real log4j2-core.

## Related Projects

- [log4Rich](https://github.com/richardahasting/log4Rich) -- Core logging framework
- [log4j-log4Rich](https://github.com/richardahasting/log4j-log4Rich) -- log4j 1.x compatibility bridge
- [log4j2-log4Rich](https://github.com/richardahasting/log4j2-log4Rich) -- log4j2 compatibility bridge (used by this harness)
