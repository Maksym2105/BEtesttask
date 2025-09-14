# Mini Test: Two Spring Boot Apps with Postgres and Docker

This project consists of two Spring Boot microservices that communicate with each other through a shared internal token, with authentication handled by JWT tokens.

## Architecture

- **Service A (auth-api)**: Spring Boot application with Web + Security + JPA
  - Handles user registration and login with JWT authentication
  - Exposes protected `/api/process` endpoint
  - Calls Service B for text transformation
  - Stores processing logs in PostgreSQL

- **Service B (data-api)**: Spring Boot application with Web
  - Exposes `/api/transform` endpoint
  - Validates internal token from Service A
  - Performs simple text transformation (reverse + uppercase)

- **PostgreSQL**: Database for storing users and processing logs

## Prerequisites

- Java 21
- Maven
- Docker and Docker Compose

## Quick Start

### 1. Build the applications

```bash
# Build auth-api
mvn -f auth-api/pom.xml clean package -DskipTests

# Build data-api
mvn -f data-api/pom.xml clean package -DskipTests
```

### 2. Start all services with Docker Compose

```bash
docker compose up -d --build
```

This will start:
- PostgreSQL on port 5432
- auth-api on port 8080
- data-api on port 8081

### 3. Test the application

#### Register a new user
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"password123"}'
```

#### Login and get JWT token
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"password123"}'
```

Save the token from the response for the next step.

#### Process text (requires authentication)
```bash
curl -X POST http://localhost:8080/api/process \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -d '{"text":"hello world"}'
```

Expected response:
```json
{
  "result": "DLROW OLLEH"
}
```

## API Endpoints

### Auth API (Port 8080)

- `POST /api/auth/register` - Register a new user
- `POST /api/auth/login` - Login and get JWT token
- `POST /api/process` - Process text (requires JWT authentication)

### Data API (Port 8081)

- `POST /api/transform` - Transform text (requires internal token)

## Database Schema

### Users Table
- `id` (UUID) - Primary key
- `email` (VARCHAR, unique) - User email
- `password_hash` (VARCHAR) - Hashed password
- `created_at` (TIMESTAMP) - Creation timestamp

### Processing Log Table
- `id` (UUID) - Primary key
- `user_id` (UUID) - Foreign key to users table
- `input_text` (VARCHAR) - Original input text
- `output_text` (VARCHAR) - Transformed output text
- `created_at` (TIMESTAMP) - Processing timestamp

## Environment Variables

### Auth API
- `POSTGRES_URL` - PostgreSQL connection URL
- `POSTGRES_USER` - PostgreSQL username
- `POSTGRES_PASSWORD` - PostgreSQL password
- `JWT_SECRET` - Secret key for JWT token signing
- `INTERNAL_TOKEN` - Token for internal service communication
- `DATA_API_URL` - URL of the data-api service

### Data API
- `INTERNAL_TOKEN` - Token for internal service communication

## Security Features

- Passwords are hashed using BCrypt
- JWT tokens for authentication
- Internal token validation for service-to-service communication
- No sensitive data logged

## Development

### Running locally without Docker

1. Start PostgreSQL locally
2. Update `application.properties` with local database connection
3. Run `AuthApiApplication.java` for auth-api
4. Run `DataApiApplication.java` for data-api

### Stopping the services

```bash
docker compose down
```

To also remove volumes (including database data):
```bash
docker compose down -v
```

## Troubleshooting

- Ensure all ports (8080, 8081, 5432) are available
- Check Docker logs: `docker compose logs [service-name]`
- Verify database connection in auth-api logs
- Ensure internal token matches between services
