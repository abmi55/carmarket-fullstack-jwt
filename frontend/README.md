# Car Market – Frontend

React + TypeScript + Vite frontend med Tailwind CSS.

## Förutsättningar

- Node.js 20+
- npm

## Kom igång lokalt

```bash
npm install
npm run dev
```

Frontend körs på `http://localhost:5173`.  
Backend förväntas köra på `http://localhost:8080`.

## Köra med Docker

### Utvecklingsläge (hot reload)

```bash
docker compose --profile dev up frontend-dev 
```

### Produktionsläge (Nginx)

```bash
docker compose --profile prod up frontend-prod 
```

## Bygga för produktion

```bash
npm run build
```

Statiska filer hamnar i `dist/`.

## Projektstruktur

```
frontend/
├── src/
│   ├── api/
│   ├── assets/
│   ├── components/
│   │   ├── CarCard/
│   │   ├── Navbar/
│   │   ├── SlideMenu/
│   │   └── UserCard/
│   ├── context/
│   ├── pages/
│   │   ├── AdminPage/
│   │   ├── CarDetailPage/
│   │   ├── CarListPage/
│   │   ├── HomePage/
│   │   ├── RegisterPage/
│   │   └── UserDashboardPage/
│   └── utils/
├── public/
├── Dockerfile
├── nginx.conf
└── package.json
```
