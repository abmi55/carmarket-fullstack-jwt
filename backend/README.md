# Car Market – Backend

Spring Boot REST API med JWT-autentisering och MySQL.

## Förutsättningar

- Java 21
- Maven
- Docker (för lokal databas)

## Kom igång lokalt

1. Starta MySQL från projektsrot:

```bash
docker compose up mysql 
```

2. Kopiera `.env.example` till `.env` i projektroten och fyll i värdena.

3. Starta backend:

```bash
mvn spring-boot:run
```

API:et körs på `http://localhost:8080`.

## Köra med Docker

Byggs och startas automatiskt via `docker-compose.yml` i projektroten.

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
