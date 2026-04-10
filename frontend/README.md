# Frontend - Task Manager

Frontend Angular de l'application Trello-like.

## Stack

- Angular 21
- Angular CDK (drag and drop)
- HTTP client Angular
- STOMP over WebSocket (temps reel)

## Fonctionnalites

- Selection et creation de projets
- Affichage board Kanban par colonnes
- Drag & drop des taches entre colonnes
- Creation / edition / suppression de taches
- Gestion des membres du projet
- Synchronisation temps reel via WebSocket

## Routing

- `/board` : page principale Kanban
- `/` : redirection vers `/board`

## Lancement local

```bash
npm install
npm start
```

Application disponible sur `http://localhost:4200`.

## Configuration environnement

Dans `src/environments/environment.ts` :

- `apiUrl`: URL de l'API backend (`http://localhost:8080/api`)
- `wsUrl`: URL de base websocket (`http://localhost:8080/ws`)

## Build

```bash
npm run build
```

## Tests

```bash
npm test
```
