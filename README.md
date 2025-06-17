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
├── docker-compose.yml     # Docker Compose configuration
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

### Docker Deployment
1. Build and run using Docker Compose:
   ```bash
   docker-compose up --build
   ```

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

## API Documentation
The service exposes REST APIs for user and organization management. API documentation is available through Swagger UI when the application is running:

```
http://localhost:8080/swagger-ui.html
```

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
- Spring Boot Actuator endpoints for monitoring
- Health check endpoints
- Metrics collection

## License
[Specify License]

## Contributing
1. Follow the existing code style
2. Write unit tests for new features
3. Update documentation as needed
4. Submit pull requests with clear descriptions

## Support
For support, contact [Support Email]
