# Car Market – Backend

Spring Boot REST API med JWT-autentisering och MySQL.

## Förutsättningar

- Java 21
- Maven
- Docker (för lokal databas)
- IntelliJ IDEA med [EnvFile-plugin](https://plugins.jetbrains.com/plugin/7861-envfile)

## Kom igång lokalt

1. Starta MySQL från projektrot:

```bash
docker compose up mysql -d
```

2. Kopiera `.env.example` till `.env` i projektroten och fyll i värdena:

```bash
cp .env.example .env
```

`.env` ska innehålla:

```env
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/carmarket
DB_USERNAME=root
DB_PASSWORD=ditt-lösenord
JWT_SECRET=hemlig-nyckel-minst-256-bit
JWT_EXPIRATION=10800000
SERVER_PORT=8080
ALLOWED_ORIGIN=http://localhost:5173
```

> **OBS:** Använd `localhost` som host när du kör lokalt. `mysql` används bara inuti Docker-nätverket.

3. Starta backend via **Run-knappen i IntelliJ** (EnvFile-pluginet läser `.env` automatiskt).

> **OBS:** `mvn spring-boot:run` i terminalen fungerar inte utan att miljövariabler sätts manuellt, använd därför IntelliJ.

API:et körs på `http://localhost:8080`.

## Köra med Docker

Byggs och startas automatiskt via `docker-compose.yml` i projektroten. Använd då `mysql` som host i `.env`.

```bash
docker compose --profile dev up --build
```

## Miljövariabler

| Variabel | Beskrivning |
|---|---|
| `SPRING_DATASOURCE_URL` | URL till MySQL-databasen |
| `DB_USERNAME` | Användarnamn till MySQL |
| `DB_PASSWORD` | Lösenord till MySQL |
| `JWT_SECRET` | Hemlig nyckel för signering av JWT |
| `JWT_EXPIRATION` | Tokenlivstid i millisekunder |
| `SERVER_PORT` | Port som backend kör på |
| `ALLOWED_ORIGIN` | Tillåten CORS-origin, till exempel frontendens adress |

## Tester

```bash
mvn test
```

Projektet använder fyra testnivåer: `@DataJpaTest`, `@ExtendWith(MockitoExtension.class)`, `@WebMvcTest` och `@SpringBootTest`.

## Projektstruktur

```
backend/
├── src/
│   ├── main/java/.../carmarket/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   │   ├── request/
│   │   │   └── response/
│   │   ├── exception/
│   │   ├── model/
│   │   ├── repository/
│   │   ├── security/
│   │   └── service/
│   └── test/java/.../carmarket/
│       ├── integration/
│       ├── model/
│       ├── repository/
│       ├── slice/
│       └── unit/
├── Dockerfile
└── pom.xml
```
