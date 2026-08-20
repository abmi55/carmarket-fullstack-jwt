# Car Market

Car Market is a full-stack web application for creating, managing, and browsing car listings. The project demonstrates modern web development practices, security, containerization, automated testing, and continuous integration.

## Features

- User registration and login with JWT authentication
- Role-based access control for `USER` and `ADMIN`
- Create, update, and remove car listings
- Search and filter listings by brand, model, price, year, and fuel type
- Manage personal listings
- Upload, remove, and reorder listing images
- Admin dashboard for managing users and listings
- Weather and forecast data through the OpenWeather API

## Tech Stack

### Frontend

- React
- Vite
- React Router
- Axios
- JavaScript, TypeScript, and CSS Modules

### Backend

- Java 21
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- Spring Security
- Bean Validation
- Lombok

### Database

- MySQL
- H2 for testing

### Security

- JWT authentication
- BCrypt password hashing
- Role-based authorization
- CORS configuration through environment variables

### DevOps and Deployment

- Docker
- Docker Compose
- Nginx for serving the production frontend
- GitHub Actions for continuous integration
- Maven dependency caching in CI

### Testing

- JUnit
- Spring Boot Test
- Unit tests
- Controller slice tests
- Repository tests
- Integration tests

### External Integrations

- OpenWeather API for current weather and forecasts

## Local Development

Copy `.env.example` to `.env` and configure the required environment variables.

```bash
docker compose --profile dev up --build
```

The frontend runs on `http://localhost:5173` and the backend runs on `http://localhost:8080`.

## Production Mode

```bash
docker compose --profile prod up --build
```

In production mode, the React application is built and served by Nginx.

## Continuous Integration

GitHub Actions compiles the backend and runs automated tests on every push and pull request.
