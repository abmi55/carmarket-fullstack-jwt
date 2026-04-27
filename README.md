# Car Market

Car Market är ett fullstack-projekt för bilannonser med Spring Boot backend, React frontend och MySQL databas.

## Förutsättningar

- Java 21
- Maven
- Docker
- Node.js

## Kom igång

1. Klona repot
2. Kopiera `.env.example` till `.env` och fyll i dina värden
3. Starta MySQL med Docker Compose:
```bash
docker-compose up -d
```
4. Starta backend:
```bash
cd backend
mvn spring-boot:run
```
5. Starta frontend:
```bash
cd frontend
npm install
npm run dev
```

Frontend körs på `http://localhost:5173`  
Backend körs på `http://localhost:8080`

## Miljövariabler

| Variabel | Beskrivning |
|---|---|
| `SPRING_DATASOURCE_URL` | JDBC-URL till databasen |
| `SPRING_DATASOURCE_USERNAME` | Databasens användarnamn |
| `SPRING_DATASOURCE_PASSWORD` | Databasens lösenord |
| `JWT_SECRET` | Hemlig nyckel för signering av JWT |
| `JWT_EXPIRATION` | Tokenlivstid i millisekunder |
| `SERVER_PORT` | Port som backend kör på |
| `ALLOWED_ORIGIN` | Tillåten CORS-origin, till exempel frontendens adress |

`application.properties` refererar endast till dessa variabler. Faktiska värden ska ligga i `.env` och ska inte committas.

## API-dokumentation

### Auth `/api/auth`

| Method | Path | Auth | Beskrivning |
|---|---|---|---|
| POST | `/register` | Nej | Registrera ny användare |
| POST | `/login` | Nej | Logga in och få JWT |

### Listings `/api/listings`

| Method | Path | Auth | Beskrivning |
|---|---|---|---|
| GET | `/` | Nej | Hämta alla aktiva annonser |
| GET | `/{id}` | Nej | Hämta en annons |
| GET | `/search` | Nej | Filtrera annonser |
| POST | `/` | USER/ADMIN | Skapa annons |
| PUT | `/{id}` | Ägare/ADMIN | Uppdatera annons |
| DELETE | `/{id}` | Ägare/ADMIN | Sätt annons som REMOVED |
| GET | `/my-listings` | USER/ADMIN | Hämta inloggad användares annonser |

### Admin `/api/admin`

| Method | Path | Auth | Beskrivning |
|---|---|---|---|
| GET | `/listings` | ADMIN | Lista alla annonser, inklusive REMOVED |
| DELETE | `/listings/{id}` | ADMIN | Ta bort annons permanent |
| GET | `/users` | ADMIN | Lista alla användare |
| DELETE | `/users/{id}` | ADMIN | Ta bort användare |
| PUT | `/listings/{id}/status` | ADMIN | Ändra annonsstatus |

## Tester

Kör alla tester med:

```bash
mvn test
```

## CI/CD

Projektet använder GitHub Actions för att köra testsviten i CI. Workflow-filen ligger i `.github/workflows/ci.yml` och körs på varje `push` och `pull_request`.

