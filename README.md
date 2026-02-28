# log4Rich Spring Boot Test Harness

A Spring Boot test harness for validating the log4Rich logging framework in a real application context.

## Overview

Provides integration tests and a running application to verify log4Rich behavior, performance, and compatibility with Spring Boot 3.x.

## Requirements

- Java 17+
- Maven 3.x

## Build & Run

```bash
# Build
mvn clean compile

# Run tests
mvn test

# Run application
mvn spring-boot:run
```

## Related Projects

- [log4Rich](../log4Rich) — Core logging framework
- [log4j-log4Rich](../log4j-log4Rich) — log4j compatibility bridge
- [log4j2-log4Rich](../log4j2-log4Rich) — log4j2 compatibility bridge
