# Study Buddy Match (Lab pair roulette)

**Pitch:** Tinder-style matching for study partners — post a **course + topic + time window**; the **Java** service finds others in the same course with **overlapping hours**; **MongoDB** stores flexible session documents (tags, location, chat-style notes, extra `meta` fields) without rigid SQL tables.

**Stack:** React (Vite) · Spring Boot 3 · MongoDB

## Run locally

1. **MongoDB** (pick one):

   ```bash
   docker compose up -d
   ```

   Or use your own Mongo on `localhost:27017`.

2. **API** (from repo root):

   ```bash
   cd backend && ./mvnw spring-boot:run
   ```

   If you do not use the wrapper, use `mvn spring-boot:run` with Maven installed.

3. **UI:**

   ```bash
   cd frontend && npm install && npm run dev
   ```

   Open [http://localhost:5173](http://localhost:5173). The dev server proxies `/api` to the backend.

## Environment

| Variable        | Default                         | Purpose              |
|----------------|----------------------------------|----------------------|
| `MONGODB_URI`  | `mongodb://localhost:27017/studybuddy` | Mongo connection |
| `SERVER_PORT`  | `8080`                          | API port             |
| `CORS_ORIGINS` | `http://localhost:5173`         | Allowed browser origins (comma-separated) |

Frontend: `VITE_API_BASE` — leave unset in dev (proxy); set in production if the API is on another origin.

## API ( concise )

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/sessions` | Create session (JSON body) |
| `GET` | `/api/sessions` | List all; optional `?course=CS101` |
| `GET` | `/api/sessions/{id}` | Get one |
| `GET` | `/api/sessions/{id}/matches` | Same course + time overlap, unpaired |
| `POST` | `/api/sessions/{id}/pair` | Body `{"otherSessionId":"..."}` — confirms a pair |

Matching rule: same `courseCode` (case-insensitive) and interval overlap `windowStart`/`windowEnd`.

## Why it stands out

Relatable domain, one clear algorithm story, and each tier has a job: **Mongo** for evolving session shape, **Spring** for validation and matching rules, **React** for a tight demo flow — without building a huge product.
