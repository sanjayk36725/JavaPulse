# JavaPulse

**JavaPulse** is a full-stack Java application for defining, scheduling, executing, and monitoring background jobs and multi-step workflows. It is designed as one integrated portfolio project that demonstrates frontend development, core Java, enterprise Java, backend engineering, databases, testing, and deployment.

The project will grow incrementally. Features listed as planned are not claimed to be implemented yet.

## Product scope

JavaPulse will provide a web dashboard where users can create jobs, configure schedules and priorities, start or cancel executions, inspect execution history, and monitor workflow status. The browser UI will communicate with the Java backend through REST APIs.

## Technology roadmap

| Layer | Technologies | Purpose |
|---|---|---|
| Frontend fundamentals | HTML5, CSS3, JavaScript (ES6+) | Semantic pages, responsive layouts, browser-side interaction |
| Frontend integration | Fetch API, JSON, form validation | Communicate with backend REST endpoints |
| Optional advanced UI | React.js | Component-based dashboard after the vanilla frontend is established |
| Core Java | OOP, classes/records, interfaces, Collections, Generics, Streams, Optional, exceptions, date/time API, file I/O | Strong Java fundamentals |
| Modern Java | Java 21, virtual threads, concurrency utilities, executor services | Concurrent job execution |
| Enterprise Java concepts | JDBC, connection pooling, transactions, servlet/HTTP concepts | Understand database and web application foundations |
| Backend framework | Spring Boot, Spring MVC, Spring Validation | Application configuration and REST services |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL, Flyway, SQL | Durable job definitions and execution state with schema migrations |
| Security | Spring Security, authentication, authorization, password hashing | Protect dashboard and APIs |
| Integration | REST, HTTP, JSON, Redis, Apache Kafka | External communication, caching, and event-driven processing |
| Testing | JUnit 5, Mockito, Spring Boot Test | Unit, integration, and API tests |
| Build and delivery | Maven, Git, GitHub, Docker, CI workflows | Repeatable builds and deployment |
| Operations | Spring Boot Actuator, structured logging, metrics, health checks | Diagnose and monitor the application |

Technologies will be introduced when a real project feature needs them. We will avoid adding dependencies that the application does not use.

## Planned application architecture

```text
Browser
  |
  | HTML + CSS + JavaScript (React may be added later)
  | HTTP / JSON
  v
Spring Boot REST API
  |
  +--> Security and validation
  |
  +--> Job and workflow services
  |       |
  |       +--> Priority queue and Java concurrency
  |       +--> Retry and scheduling policies
  |
  +--> Persistence layer (Spring Data JPA / Hibernate)
  |       |
  |       +--> PostgreSQL
  |
  +--> Optional infrastructure integrations
          +--> Redis
          +--> Apache Kafka
```

The initial architecture is a modular monolith. This keeps development and local setup manageable while allowing clear boundaries between API, domain, application services, and infrastructure.

## Planned capabilities

- Create, validate, schedule, start, cancel, and manually retry failed jobs
- One-time and recurring schedules
- Priority-aware job execution
- Configurable retry limits and backoff
- Execution history and lifecycle tracking
- Multi-step workflows and dependencies
- Concurrent execution using Java 21 virtual threads
- Dashboard with job status, filters, and execution details
- Persistent storage with PostgreSQL and restart recovery
- Authentication and role-based authorization
- Redis caching and Kafka event integration
- Metrics, logs, health checks, and containerized deployment

## Repository layout target

```text
JavaPulse/
  frontend/
    index.html
    css/
    js/
  src/
    main/
      java/com/sanjay/javapulse/
        api/
        application/
        domain/
        infrastructure/
        security/
      resources/
        application.yml
    test/
      java/com/sanjay/javapulse/
  pom.xml
  Dockerfile
  docker-compose.yml
  README.md
```

The layout will be expanded as each layer is implemented. The frontend may initially be served as static files and later be separated into a React application if that improves the design.

## Current implementation status

**Completed — project foundation, domain model, first execution engine, REST API, and web dashboard**

- [x] Repository and project documentation
- [x] Maven project using Java 21 and Spring Boot
- [x] Spring Boot application entry point
- [x] Initial health endpoint
- [x] Initial Spring context test source
- [x] Job status and priority domain types
- [x] Job definition and execution records

**Planned — not yet implemented**

- [x] HTML/CSS/JavaScript dashboard (initial job operations screen)
- [x] Job submission and in-memory execution engine
- [x] Priority queue, Java 21 virtual-thread execution, and bounded exponential retry
- [x] REST endpoints for job management
- [x] PostgreSQL persistence with Spring Data JPA and Flyway migrations
- [ ] Authentication and authorization
- [ ] Redis and Kafka integrations
- [x] Initial REST API integration tests (execution engine coverage to expand)
- [x] Dockerfile and GitHub Actions Maven CI workflow

## API quick start

Create a job:

```bash
curl -X POST http://localhost:8080/api/v1/jobs \
  -H "Content-Type: application/json" \
  -d '{"name":"Welcome task","handler":"echo","payload":{"message":"Hello from JavaPulse"},"priority":"HIGH","maxAttempts":3}'
```

List jobs:

```bash
curl http://localhost:8080/api/v1/jobs
```

Read one job using its returned UUID:

```bash
curl http://localhost:8080/api/v1/jobs/<job-id>
```

Cancel a queued or retry-waiting job:

```bash
curl -X POST http://localhost:8080/api/v1/jobs/<job-id>/cancel
```

Manually retry a failed job:

```bash
curl -X POST http://localhost:8080/api/v1/jobs/<job-id>/retry
```

Manual retry resets the attempt counter and starts a new execution cycle for the same job ID.

Available demonstration handlers are `echo`, `uppercase`, and `simulate-failure`. The failure handler intentionally throws an exception so the retry policy can be observed.

## Run locally

Requirements: Docker with Compose (recommended), or JDK 21+, Maven 3.9+, and a local PostgreSQL 17+ instance.

Start PostgreSQL and the application together:

```bash
docker compose up --build
```

Open `http://localhost:8080` in your browser. The dashboard is served by Spring Boot.

For local development with an already-running PostgreSQL database:

```bash
mvn spring-boot:run
```

Check application health:

```bash
curl http://localhost:8080/api/v1/health
```

Run tests (the test profile uses an isolated in-memory H2 database):

```bash
mvn clean verify
```

The default local Compose credentials are for development only. Set `POSTGRES_PASSWORD` to a strong value before using the stack outside a local machine.

## Development principles

1. Build complete features in small, reviewable milestones.
2. Keep domain logic independent from web and infrastructure code.
3. Validate all external input at the API boundary.
4. Make job state transitions explicit and testable.
5. Bound retries and make failures observable.
6. Protect secrets and never commit credentials.
7. Add tests for behavior; do not mark tests as passing unless they have actually been run.
8. Keep documentation aligned with the code that exists.

## Project status

JavaPulse is under active development for learning and portfolio demonstration. The roadmap describes intended scope, not a claim that every listed technology or feature is already implemented.
