# Task Manager (Clone de Trello)

Application full-stack de gestion de taches collaborative avec:
- Backend: Spring Boot
- Frontend: Angular
- Base de donnees: MySQL

Fonctionnalites incluses:
- Gestion des projets
- Gestion des membres (collaboration)
- Colonnes Kanban (creation, suppression, renommage, reorder)
- Taches (creation, edition, suppression)
- Drag & drop des taches
- Mise a jour temps reel via WebSocket STOMP

## Structure

- `backend/` API Spring Boot
- `frontend/` UI Angular
- `docker-compose.yml` MySQL local

## Prerequis

- Java 21+
- Node.js 20+
- npm
- Maven (ou Docker pour lancer Maven)
- Docker (pour MySQL)

## Demarrage rapide

### 1) Base de donnees MySQL

```bash
docker compose up -d mysql
```

### 2) Backend Spring Boot

Option A (si Maven est installe):
```bash
cd backend
mvn spring-boot:run
```

Option B (sans Maven local, via Docker):
```bash
docker run --rm -it \
  -v "$PWD/backend":/app \
  -w /app \
  --network host \
  maven:3.9.9-eclipse-temurin-21 \
  mvn spring-boot:run
```

API disponible sur `http://localhost:8080`.

### 3) Frontend Angular

```bash
cd frontend
npm install
npm start
```

UI disponible sur `http://localhost:4200`.

## Variables backend

Par defaut (`backend/src/main/resources/application.yml`):
- `DB_URL=jdbc:mysql://localhost:3306/task_manager?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
- `DB_USERNAME=task_user`
- `DB_PASSWORD=task_password`
- `CORS_ALLOWED_ORIGINS=http://localhost:4200`

## API principale

### Users
- `GET /api/users`
- `POST /api/users`

### Projects
- `GET /api/projects`
- `POST /api/projects`
- `PUT /api/projects/{projectId}`
- `DELETE /api/projects/{projectId}`
- `GET /api/projects/{projectId}/board`
- `POST /api/projects/{projectId}/members`
- `DELETE /api/projects/{projectId}/members/{userId}`

### Columns
- `POST /api/projects/{projectId}/columns`
- `PUT /api/columns/{columnId}`
- `PATCH /api/projects/{projectId}/columns/reorder`
- `DELETE /api/columns/{columnId}`

### Tasks
- `POST /api/columns/{columnId}/tasks`
- `PUT /api/tasks/{taskId}`
- `PATCH /api/tasks/{taskId}/move`
- `DELETE /api/tasks/{taskId}`

### Realtime
- WebSocket endpoint: `/ws` (SockJS)
- Topic projet: `/topic/projects/{projectId}`
- Event publie: `BOARD_UPDATED`

## Demo data

Au premier demarrage du backend, des utilisateurs, un projet et des taches de demonstration sont crees automatiquement.
