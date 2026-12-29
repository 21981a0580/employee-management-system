# Employee Management System (EMS)

Full-stack Employee & Department Management System built with **Java 17, Spring Boot 3, Spring Security (JWT), Spring Data JPA, MySQL, React.js, and Axios**.

## Architecture & Highlights
- **Layered Spring Boot Backend (`Controller → Service → Repository`)** with DTO records, Bean Validation (`@Valid`), and centralized exception handling (`@RestControllerAdvice`).
- **Stateless JWT Authentication** via Spring Security 6 filter chain + BCrypt password hashing.
- **Full CRUD REST APIs** for Employees (with search, department filter, status filter) and Departments (with integrity guard preventing deletion of non-empty departments), plus real-time Workforce Dashboard analytics.
- **React.js SPA Frontend** featuring React Router `ProtectedRoute`, `AuthContext` state management, and **Axios request/response interceptors** for automatic JWT attachment and `401` session handling.
- **Database Support:** MySQL (`--spring.profiles.active=mysql` / `docker-compose.yml`) plus zero-config H2 MySQL-compatibility mode for instant cloud demo deployment.

## Demo Credentials
| Role | Email | Password |
|------|-------|----------|
| Admin | `admin@ems.com` | `Admin@123` |
| HR User | `hr@ems.com` | `User@123` |

## REST API Endpoints
- `POST /api/auth/register` — Register a new user and return JWT
- `POST /api/auth/login` — Authenticate and return JWT
- `GET /api/auth/me` — Fetch current authenticated user
- `GET/POST/PUT/DELETE /api/employees` — Full Employee CRUD + filtering (`search`, `departmentId`, `status`)
- `GET/POST/PUT/DELETE /api/departments` — Full Department CRUD with employee count
- `GET /api/dashboard/stats` — Headcount, active count, average salary, and department breakdown

## Run Locally
### With Docker Compose (Full Stack + MySQL)
```bash
docker compose up --build
```
Open `http://localhost:8080`.

### Separately (Dev Mode)
```bash
# Backend
cd backend && mvn spring-boot:run

# Frontend
cd frontend && npm install && npm run dev
```

## One-Click Cloud Deployment (Render)
This repository includes a multi-stage `Dockerfile` and `render.yaml` Blueprint. Connect this repo on [Render](https://render.com) as a **Blueprint** or **Docker Web Service** to deploy both the Spring Boot API and React frontend under a single URL.
