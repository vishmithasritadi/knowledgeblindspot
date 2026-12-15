# KnowledgeBlindspot

KnowledgeBlindspot is a learning analytics application for discovering evidence-based hidden knowledge gaps.

## Stack

- Java 21 and Spring Boot 4
- Spring Security, JWT, Spring Data JPA
- MySQL 8 production database and H2 test database
- Flyway migrations
- React, Vite, Axios, React Router and Recharts

## Run backend

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

The backend runs on port 8080 by default.

## Run frontend

```powershell
cd frontend
npm install
npm run dev
```

The frontend runs on port 5173 by default.

## Environment variables

- `PORT`: backend HTTP port
- `DB_URL`: JDBC MySQL URL
- `DB_USERNAME`: database username
- `DB_PASSWORD`: database password
- `JWT_SECRET`: signing secret with sufficient length
- `JWT_EXPIRATION_MS`: JWT lifetime in milliseconds
- `CORS_ALLOWED_ORIGINS`: permitted frontend origin
- `VITE_API_BASE_URL`: frontend backend URL

Do not commit real credentials.
