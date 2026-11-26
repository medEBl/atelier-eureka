# Atelier — Eureka Server (Architecture Web Distribuée)

## Membres de l'équipe

- Med ben lakhal
- yasser chebbi
- med housayn
- eya frikha
- aziz arfaoui
- yousef jaouani

## Architecture

Tous les microservices s'enregistrent auprès du même serveur Eureka et se retrouvent grâce à leur nom.

| Microservice  | Technologie            | Port(s)      | Nom dans Eureka |
|---------------|------------------------|--------------|-----------------|
| Eureka Server | Spring Boot 3.5        | 8761         | –               |
| Candidat      | Spring Boot + H2       | 8081, 8091   | CANDIDAT        |
| Job           | Spring Boot            | 8082         | JOB             |
| Meeting       | Node.js / Express      | 8083, 8093   | MEETING         |
| Notification  | Python / FastAPI       | 8084, 8094   | NOTIFICATION    |

```
eureka-server/   Partie 1 – serveur de découverte (@EnableEurekaServer)
candidat/        Partie 2 – client Eureka Spring Boot (H2)
job/             Partie 2 – client Eureka Spring Boot
meeting/         Partie 3 – client Eureka Node.js (eureka-js-client)
notification/    Partie 3 – client Eureka Python (py-eureka-client, lifespan FastAPI)
```

## Dashboard Eureka

Les quatre services visibles en même temps, avec plusieurs instances de CANDIDAT, MEETING et NOTIFICATION :

![Dashboard Eureka](docs/eureka-dashboard.jpg)

## Captures des services

Chaque instance enregistrée dans Eureka répond sur son endpoint `hello`.

### Candidat (Spring Boot) — CANDIDAT

`GET http://localhost:8081/api/candidats/hello`

![Candidat 8081](docs/candidat-8081.png)

`GET http://localhost:8091/api/candidats/hello` (2ᵉ instance)

![Candidat 8091](docs/candidat-8091.png)

### Job (Spring Boot) — JOB

`GET http://localhost:8082/api/jobs/hello`

![Job 8082](docs/job-8082.png)

### Meeting (Node.js / Express) — MEETING

`GET http://localhost:8083/api/meetings/hello`

![Meeting 8083](docs/meeting-8083.png)

`GET http://localhost:8093/api/meetings/hello` (2ᵉ instance)

![Meeting 8093](docs/meeting-8093.png)

### Notification (Python / FastAPI) — NOTIFICATION

`GET http://localhost:8084/api/notifications/hello`

![Notification 8084](docs/notification-8084.png)

`GET http://localhost:8094/api/notifications/hello` (2ᵉ instance)

![Notification 8094](docs/notification-8094.png)

## Lancement

Prérequis : Java 17+, Node.js 18+, Python 3.10+ (Maven est fourni via `mvnw`).

### Tout lancer en une commande (Windows)

```bash
powershell -ExecutionPolicy Bypass -File .\start-all.ps1
```

Lance Eureka, attend qu'il réponde, puis ouvre chaque instance (Candidat 8081/8091, Job 8082, Meeting 8083/8093, Notification 8084/8094) dans sa propre fenêtre. Pour tout arrêter :

```bash
powershell -ExecutionPolicy Bypass -File .\stop-all.ps1
```

### Lancement manuel

### 1. Eureka Server (à lancer en premier)

```bash
cd eureka-server && ./mvnw spring-boot:run
```

Dashboard : http://localhost:8761

### 2. Candidat et Job

```bash
cd candidat && ./mvnw spring-boot:run
```

Deuxième instance de Candidat :

```bash
cd candidat && ./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8091
```

```bash
cd job && ./mvnw spring-boot:run
```

### 3. Meeting (Node.js) — port lu depuis `PORT`

```bash
cd meeting && npm install && npm start
```

Deuxième instance (PowerShell : `$env:PORT=8093; npm start`) :

```bash
cd meeting && PORT=8093 npm start
```

### 4. Notification (Python) — port lu depuis `PORT`

```bash
cd notification && python -m venv .venv && .venv/Scripts/pip install -r requirements.txt
```

```bash
cd notification && .venv/Scripts/python main.py
```

Deuxième instance (PowerShell : `$env:PORT=8094; .venv\Scripts\python main.py`) :

```bash
cd notification && PORT=8094 .venv/Scripts/python main.py
```

(Sous Linux/macOS remplacer `.venv/Scripts/` par `.venv/bin/`.)

## Vérification

```
GET http://localhost:8081/api/candidats/hello
GET http://localhost:8082/api/jobs/hello
GET http://localhost:8083/api/meetings/hello
GET http://localhost:8084/api/notifications/hello
```

Liste des instances via l'API REST d'Eureka : `GET http://localhost:8761/eureka/apps` (en-tête `Accept: application/json`).
