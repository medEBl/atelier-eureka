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
| Job           | Spring Boot + MySQL    | 8082         | JOB             |
| Meeting       | Node.js / Express      | 8083, 8093   | MEETING         |
| Notification  | Python / FastAPI       | 8084, 8094   | NOTIFICATION    |

```
eureka-server/   Partie 1 – serveur de découverte (@EnableEurekaServer)
candidat/        Partie 2 – client Eureka Spring Boot (H2)
job/             Partie 2 – client Eureka Spring Boot (MySQL)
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

Prérequis : Java 17+, Node.js 18+, Python 3.10+ (Maven est fourni via `mvnw`), MySQL (XAMPP ou WAMP) pour Job.

**Ordre de démarrage :** MySQL (démarrer MySQL dans XAMPP/WAMP — la base `jobdb` est créée automatiquement, utilisateur `root` sans mot de passe), puis Eureka, puis les microservices.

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

---

# Atelier 2 — Observabilité avec Spring Boot Actuator

## Ce qui a été ajouté

| Microservice | Ajouts |
|---|---|
| Candidat (H2) | Actuator, `/actuator/info`, liste `GET /api/candidats`, **HealthIndicator personnalisé** `candidat` |
| Job (MySQL) | Actuator, base MySQL `jobdb` (composant `db` dans `/health`), liste `GET /api/jobs` |
| Meeting (Node.js) | Routes `GET /health` et `GET /info` (nom/version lus dans `package.json`), déclarées à Eureka (`healthCheckUrl`, `statusPageUrl`) |
| Notification (Python) | Routes `GET /health` et `GET /info`, déclarées à Eureka (`health_check_url`, `status_page_url`) |

Configuration Actuator (dans `application.properties` de Candidat et Job) :

```properties
management.endpoints.web.exposure.include=health,info,metrics,loggers
management.endpoint.health.show-details=always
eureka.client.healthcheck.enabled=true
management.info.env.enabled=true
info.app.name=job
info.app.version=1.0.0
info.app.description=Microservice de gestion des offres
```

## Partie 2 — Lire l'état d'un microservice

### /actuator/health (Job, MySQL démarré)

`GET http://localhost:8082/actuator/health` → `UP`, le composant `db` indique MySQL.

![Job health UP](docs/actuator/job-health-up.jpg)

### Panne de la base de données : passage UP → DOWN

1. MySQL arrêté → `/actuator/health` de Job répond **DOWN** avec le code HTTP **503** (`db` : `CannotGetJdbcConnectionException`).

![Job health DOWN](docs/actuator/job-health-down.jpg)

2. Grâce à `eureka.client.healthcheck.enabled=true`, le statut est transmis à Eureka : **JOB passe DOWN** dans le dashboard (~35 s après l'arrêt de MySQL). L'instance n'est plus proposée aux autres services.

![Eureka JOB DOWN](docs/actuator/eureka-job-down.jpg)

3. MySQL redémarré → Job repasse **UP** dans Eureka (~40 s).

![Eureka tous UP](docs/actuator/eureka-all-up.jpg)

### HealthIndicator personnalisé (Candidat)

`CandidatHealthIndicator` ajoute le composant `candidat` dans `/actuator/health` : **UP** avec le nombre de candidats, **OUT_OF_SERVICE** si la table est vide, **DOWN** si elle est inaccessible.

![Candidat health](docs/actuator/candidat-health.jpg)

### /actuator/info

`GET http://localhost:8081/actuator/info` (c'est aussi le lien de chaque instance dans le dashboard Eureka) :

![Candidat info](docs/actuator/candidat-info.png)

### /actuator/metrics

- `GET /actuator/metrics` : liste des 65 métriques disponibles (mémoire, threads, requêtes HTTP…).
- `GET /actuator/metrics/jvm.memory.used` : mémoire JVM utilisée (≈ 165 Mo, `baseUnit: bytes`).
- Après plusieurs appels à `GET /api/candidats`, `GET /actuator/metrics/http.server.requests` :

![http.server.requests](docs/actuator/metrics-http-requests.png)

`GET /actuator/metrics/http.server.requests?tag=status:200` :

![http.server.requests status 200](docs/actuator/metrics-http-requests-200.png)

**Question :** Combien de requêtes HTTP Candidat a-t-il traitées (COUNT) ? Quelle est la durée de la requête la plus lente (MAX) ? Que donne `?tag=status:200` ?

**Réponse :**
- **COUNT = 35** : nombre total de requêtes HTTP traitées par Candidat depuis son démarrage. Ce compteur inclut nos appels à `/api/candidats` **mais aussi** les appels aux endpoints Actuator eux‑mêmes (`/actuator/health`, `/actuator/metrics`…) ; il augmente donc à chaque consultation.
- **MAX = 0,0496 s (≈ 50 ms)** : durée de la requête la plus lente. Ce maximum est calculé sur une **fenêtre glissante** (quelques minutes) : juste après le démarrage il valait 0,108 s (première requête, « à froid »), puis il a diminué une fois cette requête sortie de la fenêtre.
- **`?tag=status:200`** filtre la métrique sur les requêtes **réussies** (code 200) : **COUNT = 26** au moment de la capture. Les autres requêtes ont un autre statut (`204` pour le POST sur `/actuator/loggers`, `404` pour une URL inexistante). On peut filtrer de la même façon par `uri`, `method` ou `outcome` (ex. `?tag=uri:/api/candidats` → uniquement la liste des candidats).

### /actuator/loggers — changer le niveau des logs sans redémarrer

```bash
curl -X POST -H "Content-Type: application/json" -d '{"configuredLevel":"DEBUG"}' http://localhost:8081/actuator/loggers/com.eureka.candidat
```

Réponse `204`, puis `GET /actuator/loggers/com.eureka.candidat` :

![Candidat loggers](docs/actuator/candidat-loggers.png)

## Partie 5 — Santé des services Node.js et Python

### Meeting (Node.js / Express)

`GET http://localhost:8083/health` :

![Meeting health](docs/actuator/meeting-health.png)

`GET http://localhost:8083/info` (nom et version lus dans `package.json`) — c'est la page ouverte par le lien MEETING du dashboard :

![Meeting info](docs/actuator/meeting-info.png)

### Notification (Python / FastAPI)

`GET http://localhost:8084/health` :

![Notification health](docs/actuator/notification-health.png)

`GET http://localhost:8084/info` :

![Notification info](docs/actuator/notification-info.png)

Les deux URL sont bien déclarées dans le registre (`GET http://localhost:8761/eureka/apps/NOTIFICATION`) :

![Registre NOTIFICATION](docs/actuator/eureka-registry-notification.png)
