# Car Market Frontend

A React single-page application for browsing car listings, managing user accounts, and administering the Car Market platform.

## Features

- Browse car listings and view listing details
- Search and filter available cars
- User registration and login
- Protected user dashboard for managing personal listings
- Protected administrator view for platform management
- Weather information displayed through the backend API
- Client-side routing with React Router

## Technology Stack

### Application

- React
- Vite
- React Router
- Axios
- JavaScript and TypeScript
- CSS Modules

### Code Quality

- ESLint
- React Hooks linting

### Containerization and Serving

- Docker
- Docker Compose
- Nginx for serving the production build

## Project Structure

```
frontend/
├── public/                 # Static assets
├── src/
│   ├── api/                # API clients and requests
│   ├── assets/             # Application assets
│   ├── components/         # Reusable UI components
│   ├── context/            # Authentication state
│   ├── pages/              # Route-level page components
│   ├── utils/              # Shared utilities
│   └── App.jsx             # Application routes
├── Dockerfile
├── nginx.conf
└── package.json
```

## API Configuration

The frontend uses `VITE_API_BASE_URL` to configure the backend API base URL. If it is not set, the application uses `http://localhost:8080`.

```env
VITE_API_BASE_URL=http://localhost:8080
```

## Local Development

From the `frontend` directory:

```bash
npm install
npm run dev
```

The application runs on `http://localhost:5173`.

## Available Scripts

```bash
npm run dev
npm run build
npm run lint
npm run preview
```

## Run with Docker

From the project root:

```bash
docker compose --profile dev up --build
```

This starts the Vite development server with hot reload.

## Production Mode

From the project root:

```bash
docker compose --profile prod up --build
```

The production build is served by Nginx on `http://localhost:5173`.
