# Secure API Gateway

A Spring Boot backend that protects REST APIs with JWT authentication, role-based access control and rate limiting.

## Features
- Stateless JWT authentication with BCrypt password hashing
- USER and ADMIN roles
- Per-IP rate limiting with Bucket4j (5/min on auth, 60/min elsewhere)
- Input validation, error handling and Swagger docs

## Tech Stack
Java 17, Spring Boot 3.5, Spring Security, PostgreSQL, Docker, Maven

## Run Locally
1. Copy `.env.example` to `.env` and set your own values.
2. `docker compose up -d`
3. Run `GatewayApplication` from your IDE (working directory: project root).
4. Open http://localhost:8080/swagger-ui.html

## Endpoints
| Method | Path | Access |
|---|---|---|
| POST | /auth/register | Public |
| POST | /auth/login | Public |
| GET | /api/me | Logged in |
| GET | /api/admin/status | Admin |

To make a user an admin:

    docker compose exec db psql -U gateway -d gateway -c "UPDATE users SET role='ADMIN' WHERE username='yourname';"

## Tests
```bash
mvn test
```

## Docker Build
```bash
docker build -t secure-api-gateway .
```

## Limitations
- Rate limit counters are in memory and are never evicted.
- No refresh tokens or token revocation.
- It secures its own endpoints and does not yet forward requests to other services.

## License
[MIT](LICENSE)

## Author
[Rajat Bhade](https://github.com/rajat-bhade)
