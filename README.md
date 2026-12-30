# Secure API Gateway

![CI](https://github.com/rajat-bhade/secure-api-gateway/actions/workflows/ci.yml/badge.svg)
![Java 17](https://img.shields.io/badge/Java-17-29d4ff?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-2df598?style=flat-square&logo=springboot&logoColor=041114)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169e1?style=flat-square&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-ready-2496ed?style=flat-square&logo=docker&logoColor=white)
![License: MIT](https://img.shields.io/badge/License-MIT-2df598?style=flat-square)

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
