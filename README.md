# DoanForces

DoanForces is a Spring Boot backend for an online judge platform. It provides problem management, user authentication, asynchronous submission judging, contest registration and standings, and real-time judge updates over WebSocket.

## What This Project Does

- User registration, OTP verification, login, refresh, logout, and Google OAuth login exchange
- Problem listing and detail pages for public problems
- Admin problem creation and multipart updates with testcase zip upload
- Practice submissions with asynchronous judging
- Contest creation, registration, problem assignment, contest submissions, and standings
- Real-time submission status events via STOMP/WebSocket

## Stack

- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- PostgreSQL
- Redis
- RabbitMQ
- WebSocket / STOMP
- MinIO client support
- Go-Judge sandbox runner

## High-Level Architecture

1. A client submits code through the REST API.
2. The application stores the submission in PostgreSQL.
3. A `JudgeTask` is published to RabbitMQ.
4. `JudgeWorker` consumes the task and executes code through Go-Judge.
5. Submission state changes are persisted and pushed to WebSocket subscribers.
6. For contests, a submission judged event is also published internally to update standings.

Problem testcase uploads use a similar async flow:

1. Admin uploads a zip file through `PUT /problems/{id}`.
2. The app stores the uploaded zip in a temp file and publishes a testcase processing job.
3. `TestCaseService` consumes the job, unzips `.in` / `.out` pairs, stores them on disk, and marks the problem public once testcase processing succeeds.

## Module Layout

- `src/main/java/com/doanforces/modules/auth`: authentication, OTP, JWT, OAuth exchange
- `src/main/java/com/doanforces/modules/user`: current user profile and roles
- `src/main/java/com/doanforces/modules/problem`: problem CRUD, tags, testcase upload and processing
- `src/main/java/com/doanforces/modules/submission`: practice submissions, persistence, WebSocket publishing
- `src/main/java/com/doanforces/modules/contest`: contests, registrations, standings, contest submissions
- `src/main/java/com/doanforces/modules/judge`: Go-Judge client, language strategies, judge worker
- `src/main/java/com/doanforces/common`: shared responses, errors, security utilities, storage helpers
- `src/main/resources/application.yaml`: local defaults

## Runtime Dependencies

The backend expects these services:

- PostgreSQL: primary relational database
- Redis: cache and auth-related temporary storage
- RabbitMQ: async queues for testcase processing and judging
- Go-Judge: isolated code execution backend
- MinIO: object storage client is configured, although the current compose file does not start a MinIO container
- SMTP server: used for OTP email delivery

## Local Development

### Prerequisites

- JDK 17
- Docker and Docker Compose
- A running MinIO instance if you exercise storage-related flows

### Current Repository Caveat

`docker-compose.yml` references a root `Dockerfile` for the Spring app, but this repository currently only includes `judge.dockerfile`. Because of that, the safest local setup is:

- run infrastructure with Docker
- run the Spring Boot app locally with Gradle

### 1. Configure Environment

Start from `.env.example`:

```bash
cp .env.example .env
```

At minimum, set:

- `POSTGRES_DB`
- `POSTGRES_USER`
- `POSTGRES_PASSWORD`
- `DDL_AUTO`
- `MAIL_USERNAME`
- `MAIL_PASSWORD`

You will usually also need to override these application properties through environment variables or an external config file:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_DATA_REDIS_HOST`
- `SPRING_DATA_REDIS_PORT`
- `SPRING_RABBITMQ_HOST`
- `SPRING_RABBITMQ_PORT`
- `SPRING_RABBITMQ_USERNAME`
- `SPRING_RABBITMQ_PASSWORD`
- `SPRING_JWT_SECRET`
- `SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_CLIENT_ID`
- `SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_CLIENT_SECRET`
- `MINIO_URL`
- `MINIO_ACCESS_KEY`
- `MINIO_SECRET_KEY`
- `MINIO_BUCKET`
- `APP_PROBLEM_TESTCASE_DIR`

### 2. Start Infrastructure

Bring up the services that are defined and usable from the current repo state:

```bash
docker compose up -d postgres redis rabbitmq judge
```

Default ports:

- App: `8080`
- PostgreSQL: `5432`
- Redis: `6379`
- RabbitMQ AMQP: `5672`
- RabbitMQ UI: `15672`
- Go-Judge: `5050`

RabbitMQ default credentials from the compose file:

- Username: `doanforces`
- Password: `12345678`

### 3. Start MinIO

`application.yaml` configures MinIO at `http://localhost:9000`. The repository does not currently include a MinIO service in `docker-compose.yml`, so start it separately if your workflow needs storage access.

### 4. Run the Application

```bash
./gradlew bootRun
```

### 5. Run Tests

```bash
./gradlew test
```

## Configuration Notes

Important defaults currently live in [src/main/resources/application.yaml](src/main/resources/application.yaml). Treat them as development placeholders only.

Notable properties:

- `spring.datasource.*`: PostgreSQL connection
- `spring.data.redis.*`: Redis connection
- `spring.rabbitmq.*`: queue broker connection
- `spring.mail.*`: SMTP for OTP delivery
- `spring.security.oauth2.client.registration.google.*`: Google OAuth client
- `spring.jwt.secret`: JWT signing secret
- `minio.*`: MinIO connection and bucket name
- `app.problem.testcase-dir`: filesystem directory for extracted testcase files, defaults to `/tmp/doanforces/problems`

If you plan to deploy this project, rotate all development secrets and move them fully out of source-controlled config.

## API Overview

Base URL: `http://localhost:8080`

Detailed request and response examples live in [docs/api-examples.md](docs/api-examples.md).

### Auth

- `POST /auth/register`
- `PUT /auth/verify?email=...&code=...`
- `POST /auth/login`
- `POST /auth/login-google/exchange?code=...`
- `POST /auth/refresh`
- `POST /auth/logout`

### Users

- `GET /users/me`
- `POST /users/me`
- `GET /users/check`

### Problems

- `GET /problems`
- `GET /problems/{id}`
- `POST /problems`
- `PUT /problems/{id}` with `multipart/form-data`
- `DELETE /problems/{id}`
- `GET /problems/jobs/{jobId}/status`

### Submissions

- `POST /submissions`
- `GET /submissions/{id}`
- `GET /submissions?problemId=...&userId=...`

### Contests

- `GET /contests`
- `POST /contests`
- `GET /contests/{id}`
- `POST /contests/{id}/problems`
- `POST /contests/{id}/register`
- `POST /contests/{id}/problem/{displayId}`
- `GET /contests/{id}/standing`
- `GET /contests/{id}/standing/me`
- `GET /contests/me/registrations`
- `GET /contests/{id}/problems/{displayId}/status`

## Authentication Model

- Public GET access is allowed for problem lists, problem details, contest lists, contest details, standings, and submission read endpoints.
- Most write operations require authentication.
- Some routes additionally require `ADMIN`.
- JWT authentication is handled by a custom filter.
- Refresh tokens are also stored in an HTTP-only cookie.

Security rules are defined in [src/main/java/com/doanforces/config/SecurityConfig.java](src/main/java/com/doanforces/config/SecurityConfig.java).

## WebSocket / Real-Time Judge Updates

WebSocket is enabled at:

- Endpoint: `/ws-judge`

Broker destinations:

- Topic per submission: `/topic/submission/{submissionId}`
- User-specific queue destination: `/user/topic/submissions`

Events are published from [src/main/java/com/doanforces/modules/submission/websocket/SubmissionPublisher.java](src/main/java/com/doanforces/modules/submission/websocket/SubmissionPublisher.java) and include:

- queueing
- judging status changes
- finalization with status, runtime, memory, error message, and progress

## Testcase Zip Format

Problem testcase updates expect a zip containing matching `.in` and `.out` files.

Examples:

- `1.in` and `1.out`
- `2.in` and `2.out`
- `sample1.in` and `sample1.out`

Rules enforced by the current implementation:

- every input file must have a matching output file
- every output file must have a matching input file
- extracted files are flattened and stored as `1.in`, `1.out`, `2.in`, `2.out`, ...
- the first two testcase pairs are treated as samples
- a problem becomes public only after testcase processing succeeds

Implementation lives in [src/main/java/com/doanforces/modules/problem/service/TestCaseService.java](src/main/java/com/doanforces/modules/problem/service/TestCaseService.java).

## Judge Flow Details

The judge worker currently:

- switches the submission to `JUDGING`
- compiles if the selected language requires it
- runs the program against each testcase
- compares output line-by-line while ignoring trailing blank lines
- records max time and memory across testcases
- finalizes status as one of the submission statuses such as `ACCEPTED`, `WRONG_ANSWER`, `TIME_LIMIT_EXCEEDED`, `MEMORY_LIMIT_EXCEEDED`, `RUNTIME_ERROR`, `COMPILATION_ERROR`, or `SYSTEM_ERROR`

Main implementation: [src/main/java/com/doanforces/modules/judge/worker/JudgeWorker.java](src/main/java/com/doanforces/modules/judge/worker/JudgeWorker.java)

## Known Gaps In The Current Repo

- `docker-compose.yml` does not define a MinIO service even though the application config expects one.
- OAuth success redirect defaults to localhost and should be overridden with `APP_OAUTH2_SUCCESS_REDIRECT_URL` outside local development.

## Suggested Next Documentation Improvements

- add request and response examples for each major endpoint
- add a frontend integration guide for auth cookies and WebSocket subscriptions
- document contest scoring rules in more detail
- add production deployment docs after the container story is completed
