# User Service

## Overview
The User Service is a microservice responsible for managing user and organization-related operations in the MDT Labs Core Platform. It provides CRUD (Create, Read, Update, Delete) operations for users and organizations, handling user management, authentication, and organization-related functionalities.

## Technologies Used
- Java 21
- Spring Boot 3.2.0
- PostgreSQL Database
- Flyway for Database Migrations
- Spring Cloud
- SpringDoc OpenAPI (Swagger)
- JUnit 5 & Mockito for Testing
- JaCoCo for Code Coverage
- Lombok
- Docker & Docker Compose

## Prerequisites
- Java 21 or higher
- Maven 3.6 or higher
- PostgreSQL 12 or higher
- Docker and Docker Compose (for containerized deployment)
- Redis (for caching)

## Project Structure
```
user-service/
├── user-service/           # Main service module
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/      # Java source files
│   │   │   └── resources/ # Configuration files
│   │   └── test/          # Test files
│   ├── pom.xml            # Maven configuration
│   └── Dockerfile         # Docker configuration
├── auth-service/          # Authentication service module
├── docker-compose.yml     # Docker Compose configuration (all 10 services)
├── build-local.sh         # Wrapper: resolves per-repo git SHAs, then runs docker compose
├── prod-docker-compose.yml # Production Docker Compose configuration
├── nginx.conf            # Nginx configuration
└── env.example           # Environment variables template
```

## Setup & Build Instructions

1. Clone the repository
2. Copy `env.example` to `.env` and configure the environment variables
3. Build the project:
   ```bash
   mvn clean install
   ```

## Running the Application

### Local Development
1. Ensure PostgreSQL is running
2. Configure environment variables in `.env`
3. Run the application:
   ```bash
   mvn spring-boot:run
   ```

### Docker Deployment (all services)

This repo's `docker-compose.yml` builds all 10 backend services from their respective source trees. Use the wrapper script instead of calling `docker compose` directly — it resolves the correct git SHA from each service's own repo before building, so every image is stamped with the right commit:

```bash
# Build all images + start everything (most common)
./build-local.sh

# Build only (no container restart)
./build-local.sh build

# Rebuild and restart a single service
./build-local.sh build spiceservice
./build-local.sh up spiceservice

# Any other docker compose subcommand passes through
./build-local.sh logs -f userservice
```

Requires all `*_PROJECT_PATH` variables set in `.env` (see `env.example`).

## Configuration

### Environment Variables
Key environment variables include:
- Database configuration (URL, username, password)
- Redis configuration
- Email settings
- AWS configuration (if using cloud services)
- Service endpoints
- Security settings

See `env.example` for a complete list of configurable parameters.

### New database

An empty database starts from `db/baseline`: the latest schema and only the rows the backend needs to run (two roles and
the open URIs), not the 229 migrations and their seed data. There are no accounts and no menus, countries or forms until
you create or load them (see First-run accounts below). A database that already has tables is migrated as before.
`FLYWAY_BASELINE_ON_EMPTY=false` builds an empty database from the migrations instead, with their seed data. Details:
`docs/FLYWAY_MIGRATIONS.md`.

### First-run accounts

A new database has no users. On start-up user-service creates the super user and the job user from these
settings, but only for a role that has no account yet; an existing account is never changed, and with no settings
it creates nothing and logs which ones to set.

| Setting | Meaning |
|---|---|
| `SUPER_USER_NAME`, `SUPER_USER_PASSWORD` | Required to create the super user. No default. |
| `SUPER_USER_FIRST_NAME`, `SUPER_USER_LAST_NAME`, `SUPER_USER_EMAIL`, `SUPER_USER_PHONE_NUMBER` | Optional. |
| `JOB_USER_NAME` (default `jobuser`), `JOB_USER_PASSWORD` | Required to create the job user. The same variables offline-service and fhir-mapper use to log in. |

The "password" settings are not the password. They are what the login sends: the HMAC-SHA512 of the password as 128 lowercase
hex characters, keyed with the web app's password hash key. A plain password is refused. To make one:

```bash
printf %s 'the-password' | openssl dgst -sha512 -hmac "$PASSWORD_HASH_KEY" -hex | awk '{print $NF}'
```

The job user's value is never typed by a person, so any random 128-character hex string works:
`openssl rand -hex 64`. The platform install script will do this for you.

## API Documentation
The service exposes REST APIs for user and organization management. API documentation is available through Swagger UI when the application is running:

```
http://localhost:8080/swagger-ui.html
```

### Remote resync (UHIS-3301)
Support staff can make a user's devices delete part of their synced data and download it again, and can freeze a user while their data is corrected. Every endpoint is limited to **SUPER_ADMIN** and **SUPER_USER**. The role is checked in `api_role_permission` and again in code.

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/user/resync` | Start a reset (new token and scope), or start it frozen with `freeze: true`. |
| `PUT` | `/user/resync` | Freeze or release the users' current reset in place, and optionally change its scope. |
| `POST` | `/user/resync/list` | List resync requests, newest first (support view). |

**`POST /user/resync`**
```json
{ "userIds": [123, 456], "scope": "MEMBERS", "freeze": false, "revokeSession": true, "clearPreSyncFiles": true }
```
- `scope` is required: `HOUSEHOLDS`, `MEMBERS` or `ASSESSMENT_HISTORY`.
- It replaces each user's current reset with a new one and returns the new token for each user id.

**`PUT /user/resync`** (this was `PUT /user/resync/freeze`)
```json
{ "userIds": [123], "freeze": false, "scope": "MEMBERS", "clearPreSyncFiles": true }
```
- `freeze`: `true` freezes the users' current reset, `false` releases it. The token never changes. It is the same field name as on POST; if it's left out, it defaults to `false` (a release).
- `scope` is **optional**:
  - If you send it, it replaces the current reset's scope.
  - If it's missing or blank, the scope stays as it is.
  - An unknown value is rejected with error `3016` before anything is called or saved.
- If any user has no current reset, the whole request is rejected (`3018`).
- On release, the users' pre-generated first-sync data is cleared first, unless `clearPreSyncFiles` is `false`.
- Users are always logged out.

The permission rows for these endpoints come from the Flyway migrations `V2026_11_03_002__ADD_REMOTE_RESYNC_API_PERMISSIONS.sql` and `V2026_11_03_003__ADD_RESYNC_LIST_API_PERMISSION.sql`. For the full design (login `resyncDetails`, the freeze → fix → release runbook, offline-service behaviour), see `docs/remote_resync_backend_implementation.md` in the workspace root.

#### Curl examples
- **Local ports:** auth-service is on `8089` and user-service is on `8085`.
- **Behind nginx:** use `https://<host>/auth-service` and `https://<host>/user-service` as the base URLs instead.
- **Headers:** every call needs `client: web`. Calls after login also need `Authorization: <token>` from a SUPER_ADMIN or SUPER_USER login.

```bash
AUTH=http://localhost:8089
USER_SVC=http://localhost:8085

# 0. Log in as SUPER_ADMIN / SUPER_USER; copy the Authorization header from the response
curl -i -X POST "$AUTH/session" -H 'client: web' \
  -F 'username=<admin-username>' -F 'password=<password>'
TOKEN='<value of the Authorization response header>'

# 1. Trigger a reset
curl -X POST "$USER_SVC/user/resync" -H "Authorization: $TOKEN" -H 'client: web' -H 'Content-Type: application/json' \
  -d '{"userIds":[123],"scope":"MEMBERS","freeze":false,"revokeSession":true,"clearPreSyncFiles":true}'

# 2. Start a reset frozen
curl -X POST "$USER_SVC/user/resync" -H "Authorization: $TOKEN" -H 'client: web' -H 'Content-Type: application/json' \
  -d '{"userIds":[123],"scope":"HOUSEHOLDS","freeze":true}'

# 3. Freeze the current reset (scope kept)
curl -X PUT "$USER_SVC/user/resync" -H "Authorization: $TOKEN" -H 'client: web' -H 'Content-Type: application/json' \
  -d '{"userIds":[123],"freeze":true}'

# 4. Release and change the scope
curl -X PUT "$USER_SVC/user/resync" -H "Authorization: $TOKEN" -H 'client: web' -H 'Content-Type: application/json' \
  -d '{"userIds":[123],"freeze":false,"scope":"ASSESSMENT_HISTORY","clearPreSyncFiles":true}'

# 5. Release, keeping the scope
curl -X PUT "$USER_SVC/user/resync" -H "Authorization: $TOKEN" -H 'client: web' -H 'Content-Type: application/json' \
  -d '{"userIds":[123],"freeze":false}'

# 6. Unknown scope -> 400 with code 3016, nothing is changed
curl -X PUT "$USER_SVC/user/resync" -H "Authorization: $TOKEN" -H 'client: web' -H 'Content-Type: application/json' \
  -d '{"userIds":[123],"freeze":false,"scope":"HOUSHOLDS"}'

# 7. List resync requests (including history)
curl -X POST "$USER_SVC/user/resync/list" -H "Authorization: $TOKEN" -H 'client: web' -H 'Content-Type: application/json' \
  -d '{"userIds":[123],"activeOnly":false,"frozen":null,"skip":0,"limit":10}'
```

To check the scope change: after step 4, run step 7. The active row should show `resyncScope: "ASSESSMENT_HISTORY"`, `frozen: false`, and the same `resyncToken` as before.

## Testing

### Running Tests
```bash
# Run all tests
mvn test

# Run tests with coverage report
mvn verify
```

### Test Coverage
JaCoCo is configured to generate code coverage reports. Reports can be found in:
```
target/site/jacoco/
```

## Integration with Other Services
The User Service integrates with:
- Common Service (shared utilities and components)
- Auth Service (authentication and authorization)
- Notification Service (user notifications)
- FHIR Service (healthcare data)

## Security
- JWT-based authentication
- Role-based access control
- Secure password handling
- Environment-specific security configurations

## Monitoring and Management

Every service exposes two unauthenticated actuator endpoints through nginx — no token needed:

| Endpoint | Purpose |
|---|---|
| `GET /<service>/actuator/info` | Returns the git commit SHA the image was built from |
| `GET /<service>/actuator/health` | Liveness/readiness state |

Example (via nginx on port 80):
```bash
curl http://localhost/user-service/actuator/info
# {"git":{"commit":"37f27761340047b83f067e4638d1a4a462244c88"}}

curl http://localhost/spice-service/actuator/info
# {"git":{"commit":"3ee320dc1631c853565b80ed9ba2ae1df2854457"}}
```

The SHA matches the `dev-<sha>` / `qa-<sha>` image tag in the container registry, providing a direct link from a running service back to its source commit. The same endpoint works in all environments (dev, qa, training, staging, prod) through the respective nginx or load balancer.

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

## Contributing

Contributions are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) first; commits are signed off under the DCO.
1. Follow the existing code style
2. Write unit tests for new features
3. Update documentation as needed
4. Submit pull requests with clear descriptions

## Support
For support, contact [Support Email]
