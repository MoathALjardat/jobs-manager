# 📦 Job Manager

A Spring Boot application that demonstrates the **Producer / Consumer** pattern using **RabbitMQ** as the message broker and **PostgreSQL** as the persistence layer.

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Job Manager App                         │
│                                                                 │
│  REST API (POST /api/jobs)                                      │
│       │                                                         │
│       ▼                                                         │
│  ┌──────────┐   save (PENDING)   ┌────────────┐                 │
│  │ Producer │ ─────────────────► │ PostgreSQL │                 │
│  └──────────┘                    └────────────┘                 │
│       │                                ▲                        │
│       │  publish JobMessage            │ update (DONE/FAILED)   │
│       ▼                                │                        │
│  ┌──────────┐                   ┌──────────┐                    │
│  │ RabbitMQ │ ─────────────────►│ Consumer │                    │
│  └──────────┘    consume        └──────────┘                    │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

### Flow

1. **Client** sends `POST /api/jobs` with a title and payload.
2. **Producer** saves the job to PostgreSQL with status `PENDING`.
3. **Producer** publishes a lightweight `JobMessage` to RabbitMQ (`job.exchange` → `job.queue`).
4. **Consumer** picks up the message, simulates processing (1.5 s), then:
   - Updates status to **`DONE`** (70% probability)
   - Updates status to **`FAILED`** (30% probability)

---

## 🧩 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Message Broker | RabbitMQ 3.13 |
| Database | PostgreSQL 16 |
| ORM | Spring Data JPA / Hibernate |
| Build Tool | Maven |
| Containerization | Docker / Docker Compose |

---

## 🚀 Getting Started

### Prerequisites

- [Docker](https://docs.docker.com/get-docker/) & [Docker Compose](https://docs.docker.com/compose/)

### Run with Docker Compose

```bash
# Clone the repository
git clone https://github.com/<your-username>/job-manager.git
cd job-manager

# Build and start all services (app + postgres + rabbitmq)
docker compose up --build
```

Services will start in the correct order thanks to health checks:

| Service | URL |
|---|---|
| Job Manager API | http://localhost:8080 |
| RabbitMQ Management UI | http://localhost:15672 (guest / guest) |
| PostgreSQL | localhost:5432 |

---

## 📡 API Reference

### Create a Job

```http
POST /api/jobs
Content-Type: application/json

{
  "title": "Send Welcome Email",
  "payload": "{ \"userId\": 42, \"email\": \"user@example.com\" }"
}
```

**Response `201 Created`:**
```json
{
  "id": 1,
  "title": "Send Welcome Email",
  "payload": "{ \"userId\": 42, \"email\": \"user@example.com\" }",
  "status": "PENDING",
  "createdAt": "2024-03-15T10:30:00",
  "updatedAt": "2024-03-15T10:30:00"
}
```

---

### List All Jobs

```http
GET /api/jobs
```

### Filter by Status

```http
GET /api/jobs?status=PENDING
GET /api/jobs?status=DONE
GET /api/jobs?status=FAILED
```

---

## 🔬 Try It Out

```bash
# Submit 5 jobs
for i in {1..5}; do
  curl -s -X POST http://localhost:8080/api/jobs \
    -H "Content-Type: application/json" \
    -d "{\"title\": \"Job #$i\", \"payload\": \"data-$i\"}"
  echo
done

# Wait ~2 seconds, then check results
sleep 2
curl -s http://localhost:8080/api/jobs | python3 -m json.tool
```

---

## 📂 Project Structure

```
job-manager/
├── src/main/java/com/jobmanager/
│   ├── JobManagerApplication.java     # Entry point
│   ├── config/
│   │   └── RabbitMQConfig.java        # Queue, Exchange, Binding setup
│   ├── controller/
│   │   └── JobController.java         # REST endpoints
│   ├── model/
│   │   ├── Job.java                   # JPA entity
│   │   ├── JobStatus.java             # PENDING | DONE | FAILED
│   │   ├── JobMessage.java            # RabbitMQ DTO
│   │   └── JobRequest.java            # REST request DTO
│   ├── repository/
│   │   └── JobRepository.java         # Spring Data JPA
│   ├── producer/
│   │   └── JobProducer.java           # Publishes to RabbitMQ
│   ├── consumer/
│   │   └── JobConsumer.java           # Listens & processes jobs
│   └── service/
│       └── JobService.java            # Business logic
├── src/main/resources/
│   └── application.yml                # Configuration
├── docker-compose.yml                 # Full stack setup
├── Dockerfile                         # Multi-stage build
└── pom.xml
```

---

## ⚙️ Configuration

All settings are driven by environment variables with sensible defaults for local development:

| Variable | Default | Description |
|---|---|---|
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `jobmanager` | Database name |
| `DB_USER` | `postgres` | Database user |
| `DB_PASSWORD` | `postgres` | Database password |
| `RABBITMQ_HOST` | `localhost` | RabbitMQ host |
| `RABBITMQ_PORT` | `5672` | RabbitMQ AMQP port |
| `RABBITMQ_USER` | `guest` | RabbitMQ user |
| `RABBITMQ_PASSWORD` | `guest` | RabbitMQ password |

---

## 🛠️ Run Locally (without Docker)

```bash
# Start infrastructure only
docker compose up postgres rabbitmq -d

# Run the app
./mvnw spring-boot:run
```

---

## 🧹 Cleanup

```bash
docker compose down -v   # stops containers and removes volumes
```

---

## 📖 Key Concepts Demonstrated

- **Producer / Consumer pattern** — decoupled, async job processing
- **RabbitMQ** — Direct Exchange, durable Queue, JSON message serialization
- **PostgreSQL** — JPA entity with lifecycle hooks (`@PrePersist`, `@PreUpdate`)
- **Status tracking** — `PENDING → DONE | FAILED`
- **Docker Compose health checks** — ensures correct startup order
- **Multi-stage Docker build** — lean runtime image
