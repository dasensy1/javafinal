# AI Blog Backend

Spring Boot 3.x REST API with LLM integration (OpenAI / Ollama), Kafka, Redis, PostgreSQL.

## Stack

| Technology       | Version   | Role                          |
|------------------|-----------|-------------------------------|
| Java             | 17        | Language                      |
| Spring Boot      | 3.2.5     | Framework                     |
| Spring Security  | 6.x       | JWT + OAuth2 auth             |
| Spring Data JPA  | 3.x       | PostgreSQL ORM                |
| Spring Kafka     | 3.x       | Async tasks + audit log       |
| Spring Data Redis| 3.x       | Cache + rate limits           |
| Flyway           | 9.x       | DB migrations                 |
| OpenAI / Ollama  | —         | LLM providers (Strategy)      |
| Testcontainers   | 1.19.7    | Integration tests             |
| springdoc-openapi| 2.5.0     | Swagger UI / OpenAPI 3.0      |

## Quick Start

### Prerequisites
- Docker & Docker Compose
- Java 17 (for local build)
- Maven 3.9+

### 1. Copy environment file

```bash
cp .env.example .env   # edit secrets before running
```

### 2. Start all services

```bash
docker-compose up -d
```

Services:
- **App**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Kafka UI**: http://localhost:8090
- **PostgreSQL**: localhost:5432

### 3. Run tests

```bash
mvn verify
```

## API Endpoints

### Auth

```bash
# Register
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"user@example.com","password":"password123"}'

# Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"user@example.com","password":"password123"}'

# Refresh token
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H 'Content-Type: application/json' \
  -d '{"refreshToken":"<refresh_token>"}'
```

### Posts

```bash
# List published posts
curl http://localhost:8080/api/v1/posts?page=0&size=10

# Create post (requires EDITOR or ADMIN role)
curl -X POST http://localhost:8080/api/v1/posts \
  -H 'Authorization: Bearer <token>' \
  -H 'Content-Type: application/json' \
  -d '{"title":"My Post","body":"Content...","tags":["java","spring"],"autoTags":false}'

# Get post by ID
curl http://localhost:8080/api/v1/posts/1
```

### AI Queries

```bash
# Custom AI query
curl -X POST http://localhost:8080/api/v1/ai/query \
  -H 'Authorization: Bearer <token>' \
  -H 'Content-Type: application/json' \
  -d '{"prompt":"Explain Spring Boot","type":"CUSTOM"}'

# Summarize a post
curl -X POST http://localhost:8080/api/v1/ai/query \
  -H 'Authorization: Bearer <token>' \
  -H 'Content-Type: application/json' \
  -d '{"postId":1,"type":"SUMMARY"}'

# Query history
curl http://localhost:8080/api/v1/ai/history \
  -H 'Authorization: Bearer <token>'
```

### Admin

```bash
# List users (ADMIN only)
curl http://localhost:8080/api/v1/admin/users \
  -H 'Authorization: Bearer <admin_token>'

# Update user role
curl -X PUT http://localhost:8080/api/v1/admin/users/2/role \
  -H 'Authorization: Bearer <admin_token>' \
  -H 'Content-Type: application/json' \
  -d '{"role":"EDITOR"}'

# Update LLM config
curl -X PUT http://localhost:8080/api/v1/admin/config/llm \
  -H 'Authorization: Bearer <admin_token>' \
  -H 'Content-Type: application/json' \
  -d '{"provider":"openai","model":"gpt-4o","temperature":0.5,"maxTokens":2000}'
```

## Architecture

```
Controller → Service → Repository → Domain
                ↓
           LlmAdapter (Strategy: OpenAI | Ollama)
                ↓
           Kafka (async tasks + audit)
                ↓
           Redis (cache + rate limits + refresh tokens)
```

### Rate Limits (per day)

| Role   | Requests/day |
|--------|-------------|
| GUEST  | 5           |
| USER   | 50          |
| EDITOR | 200         |
| ADMIN  | Unlimited   |

## Environment Variables

| Variable           | Description                      | Required |
|--------------------|----------------------------------|----------|
| POSTGRES_PASSWORD  | PostgreSQL password              | Yes      |
| REDIS_PASSWORD     | Redis password                   | Yes      |
| JWT_SECRET         | JWT signing secret (min 32 chars)| Yes      |
| OPENAI_API_KEY     | OpenAI API key                   | No*      |
| OLLAMA_BASE_URL    | Ollama server URL                | No*      |
| LLM_ENCRYPTION_KEY | AES-256 key (exactly 32 chars)   | Yes      |

*At least one LLM provider must be configured.

## Kubernetes

```bash
kubectl apply -f k8s/configmap.yml
kubectl apply -f k8s/secret.yml     # edit secrets first!
kubectl apply -f k8s/deployment.yml
kubectl apply -f k8s/service.yml
```
