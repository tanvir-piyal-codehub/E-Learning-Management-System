# 🎓 E-Learning Management System (ELMS)

An academic e-learning website built with Java and Spring Boot for an Object-Oriented Programming Lab project.

<p align="center">
  <a href="https://e-learning-management-system-production.up.railway.app"><strong>🚀 Open the live demo</strong></a>
  &nbsp;·&nbsp;
  <a href="https://github.com/tanvir-piyal-codehub/E-Learning-Management-System">Source code</a>
</p>

## 📖 About

ELMS brings students, instructors, and administrators together in one web application. Students can discover courses, enroll, study lessons, follow their progress, take quizzes, and submit assignments. Instructors can manage course materials and grade submissions. Administrators can manage users and courses and view system statistics.

The project uses a simple MVC structure so its Java OOP and Spring Boot concepts are clear and suitable for a university project and viva.

## ✨ Features

### 👩‍🎓 Student

- Register, log in, and view a student dashboard
- Browse and search courses, view course details, and enroll
- Read lessons and mark them complete
- Track course progress
- Take multiple-choice quizzes and view results
- View assignments, submit answers, and review grades and feedback
- View profile information

### 👩‍🏫 Instructor

- Create and manage courses and lessons
- Create quizzes and manage quiz questions
- Create assignments
- View student submissions and provide grades and feedback
- View course statistics

### 🛠️ Administrator

- View system statistics and enrollments
- Manage users and courses
- Generate a background statistics report

## 🧰 Technology stack

| Area | Technology |
|---|---|
| Language | Java 27 |
| Application framework | Spring Boot, Spring MVC |
| User interface | Thymeleaf, HTML, CSS, JavaScript |
| Database | MySQL |
| Persistence | Spring Data JPA, Hibernate |
| Build | Maven |
| Hosting | Railway |

## 🏗️ Application flow

```text
Browser and Thymeleaf pages
           ↓
Spring MVC controllers
           ↓
Services (application rules)
           ↓
Spring Data JPA repositories
           ↓
         MySQL
```

The application is organized into controllers, services, repositories, models, exceptions, and configuration. This separation keeps page handling, application rules, and database access in understandable places.

## 🧠 OOP concepts demonstrated

- **Encapsulation:** model fields are private and accessed through methods.
- **Inheritance and abstraction:** `Student`, `Instructor`, and `Admin` extend the abstract `User` class.
- **Polymorphism:** role-specific dashboard behavior is selected through `User` methods.
- **Interface:** `ProgressTrackable` defines course progress behavior.
- **Exception handling:** custom exceptions and a global handler display friendly error pages.
- **Multithreading:** administrator statistics reports run as a background task.
- **Event-driven web flow:** browser forms send HTTP requests to Spring MVC controllers.

## 🗃️ Main data models

The application uses JPA entities for users, courses, enrollments, lessons, lesson progress, quizzes, questions, quiz results, assignments, and submissions. Relationships connect instructors to courses, courses to learning materials, and students to their enrollments and work.

## 📊 UML class diagram

This diagram shows the main model classes, inheritance, progress interface, and entity relationships implemented in ELMS.

```mermaid
classDiagram
    class User {
        <<abstract>>
        #id: Long
        #name: String
        #email: String
        #password: String
        +getDashboardType(): String
        +getRole(): String
    }

    class Student
    class Instructor
    class Admin

    User <|-- Student
    User <|-- Instructor
    User <|-- Admin

    class Course {
        -id: Long
        -title: String
        -description: String
        -category: String
    }

    class Enrollment {
        -id: Long
        -enrollmentDate: LocalDate
    }

    class Lesson {
        -id: Long
        -title: String
        -content: String
        -lessonOrder: int
    }

    class LessonProgress {
        -id: Long
        -completed: boolean
    }

    class Quiz {
        -id: Long
        -title: String
    }

    class Question {
        -id: Long
        -questionText: String
        -optionA: String
        -optionB: String
        -optionC: String
        -optionD: String
        -correctAnswer: String
    }

    class QuizResult {
        -id: Long
        -score: int
        -totalQuestions: int
        -date: LocalDateTime
    }

    class Assignment {
        -id: Long
        -title: String
        -description: String
        -deadline: LocalDate
    }

    class Submission {
        -id: Long
        -submissionText: String
        -grade: String
        -feedback: String
        -submissionDate: LocalDateTime
    }

    class ProgressTrackable {
        <<interface>>
        +calculateProgress(completedLessons: int, totalLessons: int): double
    }

    class ProgressService
    ProgressTrackable <|.. ProgressService

    Instructor "1" --> "0..*" Course : teaches
    Student "1" --> "0..*" Enrollment : enrolls
    Course "1" --> "0..*" Enrollment : has
    Course "1" --> "0..*" Lesson : contains
    Student "1" --> "0..*" LessonProgress : tracks
    Lesson "1" --> "0..*" LessonProgress : has progress
    Course "1" --> "0..*" Quiz : contains
    Quiz "1" --> "0..*" Question : contains
    Student "1" --> "0..*" QuizResult : receives
    Quiz "1" --> "0..*" QuizResult : has results
    Course "1" --> "0..*" Assignment : contains
    Assignment "1" --> "0..*" Submission : receives
    Student "1" --> "0..*" Submission : submits
```

## 🚀 Run locally

### Requirements

- Java 27
- MySQL
- IntelliJ IDEA (or another Java IDE)

### Setup

1. Clone the repository and open it in IntelliJ IDEA:

   ```bash
   git clone https://github.com/tanvir-piyal-codehub/E-Learning-Management-System.git
   cd E-Learning-Management-System
   ```

2. Create a MySQL database named `elearning_db`.
3. Copy `.env.example` to `.env` in the project root.
4. Edit `.env` and enter your local MySQL settings for `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.
5. To create the initial administrator account, set `ELMS_ADMIN_EMAIL` and `ELMS_ADMIN_PASSWORD` in `.env`.
6. Start the application:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

7. Open [http://localhost:8080](http://localhost:8080).

Keep `.env` private. It is excluded from Git; never commit it or share its values.

## 🧪 Tests

The test suite uses the database settings in `.env`. Run it from the project root:

```powershell
.\mvnw.cmd test
```

## 📁 Project structure

```text
E-Learning-Management-System/
├── .env.example
├── .gitignore
├── README.md
├── pom.xml
├── mvnw
├── mvnw.cmd
├── docs/
│   ├── deployment-railway.md
│   ├── testing-plan.md
│   └── uml/
├── src/
│   ├── main/
│   │   ├── java/com/example/elearning/
│   │   │   ├── ElearningApplication.java
│   │   │   ├── config/       Startup configuration and password utility
│   │   │   ├── controller/   Web routes and page navigation
│   │   │   ├── exception/    Custom exceptions and global error handling
│   │   │   ├── model/        JPA entities and OOP types
│   │   │   ├── repository/   Spring Data JPA database interfaces
│   │   │   └── service/      Application rules and background report task
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── static/css/app.css
│   │       └── templates/
│   │           ├── error.html
│   │           ├── login.html
│   │           ├── register.html
│   │           ├── admin/
│   │           ├── instructor/
│   │           └── student/
│   └── test/java/com/example/elearning/
│       └── Service and application tests

# The local static/js directory is currently empty; Git does not track empty folders.
```

## ☁️ Deployment

The live application is hosted on Railway:

**[https://e-learning-management-system-production.up.railway.app](https://e-learning-management-system-production.up.railway.app)**

See [docs/deployment-railway.md](docs/deployment-railway.md) for deployment setup details. The demo depends on the Railway service being available.

## 📚 Project documentation

- [Testing plan](docs/testing-plan.md)
- [UML diagrams](docs/uml/README.md)
- [Railway deployment notes](docs/deployment-railway.md)

## 👤 Author

**Md. Tanvir Hossain** · [GitHub profile](https://github.com/tanvir-piyal-codehub)
