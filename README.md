# Car Market

Car Market är ett fullstack-projekt för bilannonser med Spring Boot backend, React frontend och MySQL databas.

## Förutsättningar

- Docker

## Kom igång

1. Klona repot
2. Kopiera `.env.example` till `.env` och fyll i dina värden

```bash
cp .env.example .env
```

`.env` ska innehålla:

```env
SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/carmarket
DB_USERNAME=root
DB_PASSWORD=ditt-lösenord
JWT_SECRET=hemlig-nyckel-minst-256-bit
JWT_EXPIRATION=10800000
SERVER_PORT=8080
ALLOWED_ORIGIN=http://localhost:5173
```

> **OBS:** `.env` committas aldrig till Git. Känsliga värden stannar lokalt.

### Starta i utvecklingsläge (hot reload)

```bash
docker compose --profile dev up --build
```

Frontend körs på `http://localhost:5173` med hot reload via Vite.  
Backend körs på `http://localhost:8080`.

### Starta i produktionsläge

```bash
docker compose --profile prod up --build
```

Frontend serveras via Nginx på `http://localhost:5173`.  
Backend körs på `http://localhost:8080`.

### Stäng ner

```bash
docker compose down
```

Lägg till `-v` för att även ta bort volymer (databas och uppladdningar):

```bash
docker compose down -v
```

## Miljövariabler

Kopiera `.env.example` och döp om till `.env`. Filen ska **inte** committas.

| Variabel | Beskrivning |
|---|---|
| `SPRING_DATASOURCE_URL` | URL till MySQL-databasen |
| `DB_USERNAME` | Användarnamn till MySQL |
| `DB_PASSWORD` | Lösenord till MySQL |
| `JWT_SECRET` | Hemlig nyckel för signering av JWT |
| `JWT_EXPIRATION` | Tokenlivstid i millisekunder |
| `SERVER_PORT` | Port som backend kör på |
| `ALLOWED_ORIGIN` | Tillåten CORS-origin, till exempel frontendens adress |

## Projektstruktur

```
.
├── backend/
├── frontend/
├── .github/workflows/
├── docker-compose.yml
├── .env.example
└── README.md
```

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

## CI/CD

Projektet använder GitHub Actions för att köra testsviten automatiskt vid varje `push` och `pull_request`. Workflow-filen ligger i `.github/workflows/ci.yml`.
