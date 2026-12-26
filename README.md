# Hackathon Platform

Admin application for managing and evaluating hackathons, built with Vaadin Flow and Spring Boot. Design and decisions
are in [`docs/`](docs); start with [`CLAUDE.md`](CLAUDE.md).

## Requirements

- Java 21 (on `JAVA_HOME`)
- Docker, running

## Run

```bash
./mvnw spring-boot:run
```

Spring Boot starts PostgreSQL from `compose.yaml` and the app serves on http://localhost:8080.

To apply edits to a running app without restarting it, use the Vaadin Dev Loop instead (one launcher at a time, both use
port 8080):

```bash
.vaadin/vaadin-dev start
.vaadin/vaadin-dev apply
```

## Test

```bash
./mvnw test
```

Tests start their own throwaway PostgreSQL with Testcontainers.

## Build and deploy

```bash
docker build -t hackathon-platform .
```

`compose.yaml` is for local development only, so a deployed container needs its database configured:

```bash
docker run -p 8080:8080 -m 2g \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:5432/<database> \
  -e SPRING_DATASOURCE_USERNAME=<user> \
  -e SPRING_DATASOURCE_PASSWORD=<password> \
  hackathon-platform
```

**There is no login yet.** Do not expose the app to a network you don't trust.
