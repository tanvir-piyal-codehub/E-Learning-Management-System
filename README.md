# E-Learning Management System (ELMS)

**Live demo:** [Open ELMS](https://e-learning-management-system-production.up.railway.app)

## About

E-Learning Management System (ELMS) is a university OOP lab project for managing online courses and learning activities. Students can browse and enroll in courses, study lessons, track progress, take quizzes, and submit assignments. Instructors can manage course materials and grade submissions, while administrators can oversee users and courses. The application is built with Java, Spring Boot, Spring MVC, Thymeleaf, Spring Data JPA, and MySQL.

## Features

- **Student:** browse and search courses, enroll, read lessons, track lesson completion, take quizzes, submit assignments, and view results.
- **Instructor:** manage courses, lessons, quizzes and questions; create assignments; view submissions and grade them.
- **Administrator:** view system counts and enrollments, manage users and courses, and generate a background statistics report.
- Session-based login, input checks, custom exceptions, and role-specific pages.

## Requirements

- Java 27 (the version configured in `pom.xml`)
- MySQL
- IntelliJ IDEA or another Java IDE

## Run locally

1. Start MySQL and create the `elearning_db` database, or allow the JDBC URL to create it.
2. Copy `.env.example` to `.env` in the project root.
3. Fill in `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in `.env` with your local MySQL settings.
4. To seed a local administrator account, set `ELMS_ADMIN_EMAIL` and `ELMS_ADMIN_PASSWORD` in `.env`. Keep these values private.
5. Run `ElearningApplication.java` from IntelliJ, or run:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

6. Open [http://localhost:8080](http://localhost:8080).

The `.env` file is excluded by `.gitignore`. Commit `.env.example`, but never commit `.env` or share its values.

## Run tests

```powershell
.\mvnw.cmd test
```

The integration tests use the database configured in `.env`.

## Project structure

```text
src/main/java/com/example/elearning/
├── config/       Startup setup and password utility
├── controller/   HTTP routes and page navigation
├── exception/    Custom exceptions and friendly error handling
├── model/        JPA entities and OOP types
├── repository/   Spring Data JPA database interfaces
└── service/      Application rules and background report task

src/main/resources/
├── static/       CSS and JavaScript assets
├── templates/    Thymeleaf pages
└── application.properties
```

## Deployment

See [docs/deployment-railway.md](docs/deployment-railway.md) for the Railway setup steps and required environment variables.

## Testing plan and UML

- [Testing plan](docs/testing-plan.md)
- [PlantUML source diagrams](docs/uml/README.md)
