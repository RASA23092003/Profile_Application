# Profile

A full-stack professional profile application. React and TypeScript power the responsive frontend; Java 21, Spring Boot, Spring Security, JPA, and MySQL power the API. JWT protects profile and connection endpoints, BCrypt hashes passwords, and Apache Kafka carries connection request and acceptance events.

## Requirements

- Java 21 and Maven 3.9+
- Node.js 20+
- MySQL 8+
- Docker Desktop for the local Kafka broker

## Start the services

Start MySQL on port 3306. The default JDBC URL creates the `profile_card` database if it does not exist. The defaults are MySQL user `root` with a blank password; override them with `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.

From the project root, start Kafka:

```powershell
docker compose up -d kafka
```

Kafka listens at `localhost:9092`. Set `KAFKA_BOOTSTRAP_SERVERS` to use a different broker.

## Run the backend

In a new PowerShell terminal:

```powershell
cd backend
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-mysql-password"
$env:JWT_SECRET = "use-a-random-secret-of-at-least-32-characters"
mvn spring-boot:run
```

The API listens at `http://localhost:8081` (`PORT` overrides it). `FRONTEND_ORIGIN` defaults to `http://localhost:5173`. Hibernate updates the local development schema; use migrations and `ddl-auto=validate` in production.

## Run the frontend

In another terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. The Axios base URL defaults to `http://localhost:8081/api`; set `VITE_API_URL` before starting Vite to override it.

## API overview

Authentication routes are public. Profile and connection routes require `Authorization: Bearer <token>`.

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | `/api/auth/register` | Create an account and return a JWT |
| POST | `/api/auth/login` | Sign in and return a JWT |
| GET | `/api/profiles/me` | Read your profile |
| POST | `/api/profiles` | Create your profile |
| PUT | `/api/profiles/me` | Update your profile |
| DELETE | `/api/profiles/me` | Delete your profile |
| GET | `/api/profiles` | Browse other profiles |
| POST | `/api/connections` | Queue a request in Kafka: `{ "profileId": 1 }` |
| GET | `/api/connections` | List requests and connected people |
| POST | `/api/connections/{id}/accept` | Queue acceptance in Kafka |

Connection commands return HTTP 202 after Kafka acknowledges the event. A consumer writes requests to MySQL and changes accepted relationships to `CONNECTED`. The frontend has separate Requests and Connections tabs; its Requests page polls while open. The send-request page searches profile names, roles, and skills. Profile validation is enforced by both client and server. Profile email is a public contact detail and does not change the sign-in email.

Use a private random `JWT_SECRET` (at least 32 bytes), HTTPS, restricted CORS, managed database credentials, and database migrations in production. This starter stores JWTs in local storage; evaluate HttpOnly cookies for your deployment's threat model.
