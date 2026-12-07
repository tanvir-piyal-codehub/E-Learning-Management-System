# ELMS Testing Plan

## Test approach

- **Automated unit tests** use mocked repositories to check service rules without writing to MySQL.
- **Spring integration tests** start the app context, connect to the configured MySQL database, and check the background statistics report.
- **Browser checks** are still needed for full form submission, redirects, role access, and visual layout.

Run the automated checks from the project folder:

```powershell
.\mvnw.cmd test
```

## Core test cases

| ID | Test case | Input or action | Expected result | Actual result / status |
|---|---|---|---|---|
| T01 | Registration | Register a student with a name, unused email, and password | Student is created; saved password is hashed | Pass: service unit test |
| T02 | Duplicate registration | Register using an email already in the repository | Friendly duplicate-registration exception; no save | Pass: service unit test |
| T03 | Valid login | Existing user and correct password | The matching user is returned | Pass: service unit test |
| T04 | Invalid login | Existing user and wrong password | `InvalidLoginException` is thrown | Pass: service unit test |
| T05 | Course creation | Create a course with title, category, and instructor | Course is saved; title and category are trimmed | Pass: service unit test |
| T06 | Course update | Update an existing course | New title, description, and category are saved | Pass: service unit test |
| T07 | Course deletion | Delete a course from the instructor or admin page | Course is removed, or related-record message is shown | Manual browser check pending |
| T08 | Course search | Search for ` Java ` | Repository receives trimmed keyword `Java` | Pass: service unit test |
| T09 | Enrollment | Enroll a student in a course once | New enrollment is saved with student and course | Pass: service unit test |
| T10 | Duplicate enrollment | Enroll the same student in the same course again | `DuplicateEnrollmentException`; no second save | Pass: service unit test |
| T11 | Lesson creation | Instructor creates a lesson from course management | Lesson appears in that course in the chosen order | Manual browser check pending |
| T12 | Lesson completion | Mark a lesson complete twice | One progress record remains; it is completed | Pass: service unit test |
| T13 | Progress calculation | Three completed lessons out of five | Progress is 60%; zero lessons gives 0% | Pass: service unit test |
| T14 | Quiz submission and score | Submit two correct answers out of three | Result stores score `2` and total `3` | Pass: service unit test |
| T15 | Assignment submission | Submit nonblank text, then update it | Submission is saved; update replaces its text | Pass: service unit test |
| T16 | Assignment grading | Instructor saves a grade and feedback | Student can see the saved grade and feedback | Manual browser check pending |
| T17 | Invalid input | Submit blank course title or blank assignment text | Validation exception is raised | Pass: service unit tests |
| T18 | Database save error | Make user repository save throw a data-access error | Service wraps it in `DatabaseException` | Pass: service unit test |
| T19 | Logout | Log in, click Logout, then open a protected page | Session is cleared and user is sent to login | Manual browser check pending |
| T20 | Background admin report | Generate a statistics report | Worker finishes and report contains student and enrollment counts | Pass: Spring integration test |

## Additional browser checks

These checks are not covered by the current automated tests:

1. Log in as each role and confirm the correct dashboard opens.
2. Confirm students cannot open instructor or admin pages, and vice versa.
3. Sign in as two instructors. Try changing a course, lesson, quiz, assignment, or submission ID to an item owned by the other instructor; the request should return to the instructor's course list without changing the item.
4. Check admin user, course, and enrollment pages, including the delete messages for records that are still linked.
5. Check forms, alerts, tables, and navigation at desktop and narrow browser widths.
6. Confirm that a missing course displays the friendly error page.

## Current automated result

The latest `mvnw.cmd test` run passed **22 tests**, with zero failures or errors. The Spring integration tests connected to the configured MySQL database. The automated suite checks service logic and application startup; it does not replace the browser checks above.
