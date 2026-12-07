# ELMS UML Diagrams

These PlantUML source files describe the current application code. They are kept as text so they can be reviewed and updated alongside the project.

## Diagram files

- `use-case-diagram.puml` — actions supported for Student, Instructor, and Administrator roles.
- `class-diagram.puml` — user inheritance, model relationships, services, controllers, repositories, and the progress interface.
- `er-diagram.puml` — MySQL tables, primary keys, foreign keys, and unique constraints.
- `activity-learning-workflow.puml` — the main student learning process through enrollment, lessons, quiz, and assignment grading.
- `sequence-enrollment.puml` — student course enrollment, including the duplicate-enrollment branch.
- `sequence-quiz-submission.puml` — quiz scoring and saving its result.
- `sequence-assignment-grading.puml` — instructor ownership check and grade saving.
- `sequence-admin-report.puml` — submitting a report job and checking its status while a worker thread gathers counts.

## Design notes

- `User`, `Student`, `Instructor`, and `Admin` use JPA `SINGLE_TABLE` inheritance. They share the `users` table; its `role` discriminator stores the user type.
- The entity classes store foreign-key associations from the many side with `@ManyToOne`. Parent entities do not define JPA collection fields, so the class diagram notes that the displayed reverse multiplicities describe the database relationship rather than an implemented collection property.
- Student quiz and assignment tasks are optional. The application does not require a student to finish lessons before submitting either.
- The admin report's counts run sequentially on a single executor worker thread. The worker runs separately from the web request thread; the four database counts do not run in parallel with each other.

## Rendering

Each `.puml` file can be opened with a PlantUML preview in an IDE or rendered by a PlantUML tool. Keep edits in these source files so the diagrams remain reviewable. The PNG/SVG rendering is optional; PlantUML source is the project artifact.
