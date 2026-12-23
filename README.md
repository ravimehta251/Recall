# Recall

Recall is a private document knowledge workspace. Upload PDF, DOCX, or TXT files, wait for ingestion, and chat with an assistant that answers from retrieved document chunks with source citations.

## Stack

- Java 21, Spring Boot 3, Spring AI, Spring Security, and JPA
- PostgreSQL 16 with PgVector
- React 19, TypeScript, Vite, Tailwind CSS, and Zustand
- Groq for streamed chat answers and a local ONNX model for document embeddings
- JWT authentication and fetch-based SSE streaming

## Prerequisites

- Java 21 and Maven 3.9+
- Node.js 20+
- Docker with Docker Compose
- A Groq API key from https://console.groq.com/keys
- A Gemini API key for embeddings from https://aistudio.google.com/

## Local Development

Start PgVector from the repository root:

```powershell
docker compose up -d postgres
```

Create `backend/.env` from `backend/.env.example`, then set `GROQ_API_KEY` to your Groq key. `GROQ_CHAT_MODEL` defaults to `llama-3.3-70b-versatile`; you can choose another Groq chat model supported by your account. Enter the model ID without quotes, including in Render environment variables (for example, `openai/gpt-oss-120b`). Keep your existing `JWT_SECRET` if you already have users. Spring Boot loads `backend/.env` for direct Maven runs from either the repository root or the `backend` directory.
Set `GEMINI_API_KEY` in `backend/.env` as well. On Render, set the same variable in the service environment.

```powershell
Copy-Item backend/.env.example backend/.env
mvn -f backend/pom.xml spring-boot:run
```

The backend sends chat requests to Groq. For embeddings, document chunks and search queries  are sent to Google's `gemini-embedding-001` API (768 dimensions). The new `vector_store_gemini` table is separate from the old 384-dimensional MiniLM table; old vectors are not searched or deleted. Re-upload documents to index them in the new table. Google's free tier may use content to improve its products.

In a second terminal, install and run the frontend:

```powershell
npm install --prefix frontend
npm run dev --prefix frontend
```

Open:

- Frontend: http://localhost:5173
- Backend: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

The `dev` Spring profile creates and updates the local database schema. Uploaded files are parsed in memory and only extracted chunks and metadata are persisted.

## Docker Compose

Create `backend/.env` from `backend/.env.example` and set `GROQ_API_KEY` and a strong `JWT_SECRET`. Docker Compose reads this file into the backend container. The root `.env` is optional and only holds Compose overrides such as `DB_PASSWORD`. Then run:

```powershell
docker compose up --build
```

Open the containerized application at http://localhost:3000. Nginx serves the SPA and proxies `/api` requests to the backend. The backend remains available at http://localhost:8080.

## Deploy the frontend on Vercel

1. Import this repository in Vercel. Select the Vite framework preset and set the Root Directory to `frontend`.
2. In **Settings → Environment Variables**, set `VITE_API_URL` to your public backend URL, such as `https://recall-api.onrender.com`. Recall appends `/api/v1` to a bare URL.
3. On your backend host, set `CORS_ORIGIN` to your Vercel frontend origin, such as `https://your-project.vercel.app`. Use the exact origin without a trailing slash.
4. Redeploy the frontend and restart the backend to apply the environment settings.

For local testing against a hosted backend, copy `frontend/.env.example` to `frontend/.env.local` and set `VITE_API_URL`. Set the backend's allowed origin to the origin serving that frontend.

## Existing Azure data

Azure's `text-embedding-3-small` vectors were 1536-dimensional; the local ONNX vectors are 384-dimensional. Existing stored vectors cannot be searched with the new model, and Recall does not retain the original uploaded files for automatic re-embedding. Back up any data you need, create a fresh PgVector database, and upload your documents again. For a disposable local Compose database, `docker compose down -v` removes the database and model cache volumes, including users, spaces, sessions, and documents. Do not run it if you need to keep that data.

## Validation

Run backend tests, frontend tests, the production frontend build, and Compose validation:

```powershell
mvn -f backend/pom.xml clean test
npm test --prefix frontend
npm run build --prefix frontend
docker compose config --quiet
```

## API

All application endpoints use `/api/v1`. The main groups are authentication, knowledge spaces, documents, chat sessions, and messages. Chat responses stream from `POST /api/v1/sessions/{sessionId}/messages` as `token`, `citations`, and `done` SSE events over an authenticated fetch request.

The API and implementation are documented in the backend controllers and services under `backend/src/main/java/com/recall`.
