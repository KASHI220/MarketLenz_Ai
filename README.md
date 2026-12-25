# MarketLenz AI — Backend

Backend-only starter implementation for MarketLenz AI. Java 21 / Spring Boot microservices plus a Python analytics service.

## Services

| Service | Port | Responsibility | Storage / integration |
|---|---:|---|---|
| gateway-service | 8080 | JWT validation and routing | — |
| auth-service | 8081 | Registration, login, JWT issuance | PostgreSQL |
| workspace-service | 8082 | User-owned workspaces | PostgreSQL |
| chat-service | 8083 | Chats and message history | MongoDB |
| document-service | 8084 | PDF upload and object storage | MinIO + Kafka |
| document-processor | internal | PDF extraction, chunking, embeddings | Kafka + pgvector + Gemini Embeddings |
| ai-service | 8085 | Workspace-scoped RAG chat | pgvector + Gemini |
| analytics-service | 8000 | Chart generation from structured data | FastAPI + Matplotlib + MinIO |

The services are independently deployable. The API gateway is included. The React frontend is intentionally excluded. During local development, you can call the gateway at port 8080 or call services directly.

## 1. Requirements
- Docker Engine and Docker Compose
- Java 21 (only needed to run/build Java services outside Docker)
- A Google Gemini API key

## 2. Configure environment
Copy `.env.example` to `.env` (`cp .env.example .env`) and replace `GEMINI_API_KEY` and `JWT_SECRET`.

Generate a base64 JWT secret with:

```bash
openssl rand -base64 32
```

Use the same `JWT_SECRET` in auth, workspace, chat, document and AI services. Do not commit `.env`.

## 3. Start infrastructure

```bash
docker compose up -d postgres mongo kafka minio
```

PostgreSQL exposes port 5433, MongoDB 27017, Kafka 9094 (host) / 9092 (Docker network), MinIO API 9000 and console 9001.

## 4. Build and run services

Each Java service is a standalone Gradle project. Example:

```bash
set -a; source .env; set +a
cd auth-service
./gradlew bootRun
```

Repeat for `gateway-service`, `workspace-service`, `chat-service`, `document-service`, `document-processor` and `ai-service`. Start Python analytics with:

```bash
cd analytics-service
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app:app --host 0.0.0.0 --port 8000 --reload
```

To run the complete backend stack in Docker after configuring `.env`, use `docker compose --profile apps up --build`.

## 5. Basic API flow
1. `POST http://localhost:8080/api/auth/register` (or port 8081 directly) with `{ "userName":"Kashi", "userEmail":"kashi@example.com", "userPassword":"StrongPassword123" }`.
2. `POST http://localhost:8080/api/auth/login` (or port 8081 directly) with `{ "email":"kashi@example.com", "password":"StrongPassword123" }`. Copy `token` from the response.
3. Send `Authorization: Bearer <token>` to the gateway on port 8080 for protected routes.
4. Create workspace: `POST http://localhost:8080/api/workspaces` with `{ "name":"Annual Reports", "description":"Company financial reports" }`.
5. Upload PDF: `POST http://localhost:8080/api/documents/upload?workspaceId=<uuid>` as multipart field `file`.
6. Ask a question: `POST http://localhost:8080/api/ai/chat` with `{ "workspaceId":"<uuid>", "question":"Summarize revenue trends" }`.
7. Create a chart: `POST http://localhost:8080/api/charts` with JSON containing `title`, `labels`, `values`, and optional `workspaceId` / `chatId`.

## Important implementation notes
- JWTs are signed, not encrypted. Do not put secrets or private financial data in claims.
- Services validate JWT signatures independently using the shared HMAC secret. For production, prefer RS256 (Auth owns private key; other services use public key).
- Ownership is checked using the `userId` claim, not a user ID supplied by the browser.
- Document processing is asynchronous: upload publishes a Kafka event; the processor extracts text, splits it into chunks, creates Gemini embeddings and stores them in pgvector.
- AI retrieval filters by `workspace_id`, so documents from another workspace are not searched.
- This is a development starter, not a production-hardened deployment. Add rate limiting, refresh-token rotation, migrations, retries/dead-letter topics, malware scanning, observability, tests, and stricter CORS before production.
