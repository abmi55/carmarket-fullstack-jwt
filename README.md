# Car Market

![CI](https://github.com/DITT-NAMN/REPO/actions/workflows/ci.yml/badge.svg)

Car Market är ett Spring Boot-baserat backendprojekt för bilannonser. Tjänsten stödjer registrering, inloggning med JWT, skapande och hantering av annonser samt administratörsfunktioner för användare och annonser.

## Förutsättningar

- Java 21
- Maven
- Docker
- MySQL 8

## Kom igång

1. Klona repot.
2. Starta MySQL i Docker:
```bash
docker run --name datalagring-mysql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=password -d mysql:latest
```
3. Skapa databasen:
```bash
docker exec -it datalagring-mysql mysql -uroot -ppassword -e "CREATE DATABASE IF NOT EXISTS carmarket;"
```
4. Skapa en `.env`-fil baserad på `.env.example`.
5. Starta applikationen:
```bash
mvn spring-boot:run
```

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

`application.properties` ska bara referera till dessa variabler. Faktiska värden ska ligga i `.env` och ska inte committas.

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

