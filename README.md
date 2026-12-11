# JavaPulse

**JavaPulse** is an extensible Java platform for defining, scheduling, executing, and monitoring background jobs and multi-step workflows.

The project is being developed incrementally, with a focus on reliable job execution, concurrency, observability, and clean backend architecture.

## Planned capabilities

- One-time and recurring job scheduling
- Priority-aware job execution
- Configurable retry and backoff policies
- Execution history and lifecycle tracking
- Workflow dependencies
- Concurrent processing with Java virtual threads
- REST API and validation
- Persistent job storage with PostgreSQL
- Redis and Kafka integration
- Authentication, authorization, metrics, and health checks

## Technology baseline

| Area | Technology |
|---|---|
| Language | Java 21 |
| Backend | Spring Boot 3.5.x |
| Build | Maven |
| API | Spring Web |
| Validation | Jakarta Bean Validation |
| Monitoring | Spring Boot Actuator |
| Testing | JUnit 5, Spring Boot Test |
| Planned storage | PostgreSQL |
| Planned messaging/cache | Apache Kafka, Redis |

> Dependency versions will be upgraded deliberately and kept compatible as each integration is introduced.

## Current status

**Milestone 1 — Project foundation**

- [x] Repository and project documentation
- [x] Maven application scaffold
- [x] Spring Boot entry point
- [x] Health endpoint
- [x] Initial application test
- [ ] Core job domain model
- [ ] In-memory execution engine
- [ ] Scheduling and retry policies
- [ ] Persistence and REST management API

## Run locally

Requirements: JDK 21+ and Maven 3.9+.

```bash
mvn spring-boot:run
```

Check application health:

```bash
curl http://localhost:8080/api/v1/health
```

Run tests:

```bash
mvn test
```

## Project structure

```text
src/
  main/
    java/com/sanjay/javapulse/
      JavaPulseApplication.java
      api/
        HealthController.java
    resources/
      application.yml
  test/
    java/com/sanjay/javapulse/
      JavaPulseApplicationTests.java
```

## Design principles

1. Keep job definitions separate from individual execution attempts.
2. Make job state transitions explicit and testable.
3. Never rely on in-memory state for durable guarantees once persistence is introduced.
4. Make retries bounded and observable.
5. Keep infrastructure adapters replaceable behind interfaces.

## License

This project is currently provided for learning and portfolio development. A license can be added when the distribution terms are decided.
