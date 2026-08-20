# Car Market API

A Spring Boot REST API for Car Market. The backend handles authentication, car listings, image management, administration, and weather data.

## Features

- User registration and login with JWT authentication
- Role-based access control for `USER` and `ADMIN`
- Create, update, remove, and retrieve car listings
- Search and filter listings by brand, model, price, year, and fuel type
- Manage listings created by the authenticated user
- Upload, retrieve, delete, and reorder listing images
- Administrative management of users and listings
- Current weather and forecasts through the OpenWeather API

## Technology Stack

### Application

- Java 21
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- Spring Security
- Bean Validation
- Lombok
- Maven

### Data and Storage

- MySQL
- H2 for testing
- Local file storage for listing images

### Security

- JWT authentication
- BCrypt password hashing
- Role-based authorization
- CORS configuration through environment variables
- Request validation

### Testing

- JUnit
- Unit tests for service and security logic
- Controller slice tests
- Repository tests using H2
- Integration tests

### Containerization

- Docker multi-stage build
- Docker Compose for local orchestration

## Project Structure

```
backend/
├── src/
│   ├── main/java/.../carmarket/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── exception/
│   │   ├── model/
│   │   ├── repository/
│   │   ├── security/
│   │   ├── service/
│   │   └── weather/
│   ├── main/resources/
│   └── test/java/.../carmarket/
│       ├── integration/
│       ├── model/
│       ├── repository/
│       ├── slice/
│       └── unit/
├── Dockerfile
└── pom.xml
```

## Configuration

Copy `.env.example` from the project root to `.env` and configure the required values.

| Variable | Description |
|---|---|
| `SPRING_DATASOURCE_URL` | MySQL connection URL |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET` | Secret used to sign JWT tokens |
| `JWT_EXPIRATION` | JWT lifetime in milliseconds |
| `SERVER_PORT` | Backend server port |
| `ALLOWED_ORIGIN` | Allowed frontend origin for CORS |
| `APP_UPLOAD_DIR` | Directory used to store listing images |
| `OPENWEATHER_API_KEY` | API key for OpenWeather |

When running through Docker Compose, use `mysql` as the database host. When running the backend outside Docker, use `localhost`.

## Run with Docker

From the project root:

```bash
docker compose --profile dev up --build
```

The API is available at `http://localhost:8080`.

## Run Tests

From the `backend` directory:

```bash
mvn test
```

## File Upload Limits

- Maximum file size: 5 MB per image
- Maximum multipart request size: 30 MB
