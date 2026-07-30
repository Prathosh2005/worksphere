# WorkSphere

<<<<<<< HEAD
WorkSphere is a Multi-Tenant Smart Workplace Issue & Operations Management Platform.

## Architecture & Tech Stack
- **Backend:** Java 21, Spring Boot 3.x, Spring Security, Spring Data JPA, JWT, PostgreSQL, MapStruct.
- **Frontend:** React, Material UI, Axios.

## Backend Structure
The backend follows a strictly layered architecture:
- `Controller` -> `Service` -> `Repository` -> `Entity`
- All communications to/from the API are wrapped in **DTOs**.

### Modules Currently Implemented
1. **common**: Contains standard DTOs like `ErrorResponse` and the `GlobalExceptionHandler` to manage all exceptions gracefully.
2. **company**: The core tenant module containing endpoints to create and manage companies.

## Setup Instructions

### Database
1. Create a PostgreSQL database named `worksphere`.
2. Ensure the credentials in `backend/src/main/resources/application.yml` match your local setup.

### Running the Backend
From the `backend` directory, run:
```bash
./mvnw spring-boot:run
```
=======
A Multi-Tenant Smart Workplace Issue & Operations Management Platform built using Java Spring Boot, React, and PostgreSQL.

## Tech Stack

- Java 21
- Spring Boot
- Spring Security
- PostgreSQL
- React
- JWT Authentication
- Docker
>>>>>>> 5b99ac3ce313acd9df06c86b0a37e1ec2e3e2253
