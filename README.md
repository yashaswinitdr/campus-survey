# Campus Survey

A web app where prospective students fill in a survey about their campus visit. Surveys can be created, listed, viewed, edited and deleted.

**Authors:** Yashaswini Tarigonda and Praharshitha Gatta

We built the original version in December 2024 as an extra credit project for SWE 642 (Software Engineering for the World Wide Web) at George Mason University. In December 2026 the project was improved: see [What changed since the course version](#what-changed-since-the-course-version).

## Screenshots

All names and answers are made up.

| Survey list | Survey details |
|---|---|
| ![List of surveys with View, Edit and Delete buttons](docs/screenshots/survey-list.png) | ![Pop-up showing one survey](docs/screenshots/survey-details.png) |

| Form errors | Delete dialog |
|---|---|
| ![Survey form with an error under each invalid field](docs/screenshots/form-validation.png) | ![Dialog asking to confirm deleting a survey](docs/screenshots/delete-dialog.png) |

## Built with

| Part | Technology |
|---|---|
| Frontend | Vue 3 (Composition API), Vue Router, Axios, Tailwind CSS |
| Backend | Java 17, Spring Boot 3.4, Spring Data JPA, Bean Validation |
| Database | MySQL 8.4 in Docker |
| Tests | Selenium WebDriver with TestNG, Playwright, Postman/Newman, JUnit 5, Mockito, MockMvc, Vitest |

## How it fits together

```mermaid
flowchart LR
    A["Vue app<br/>localhost:8080"] -->|"JSON over HTTP"| B["Spring Boot API<br/>localhost:8085"]
    B -->|JPA| C[("MySQL<br/>localhost:3307")]
```

The form checks each field while you fill it in, for quick feedback. The backend checks everything again, because anyone can call the API without using the form.

## Run it locally

You need Java 17, Node.js 22.12 or newer 22.x, and Docker Desktop.

1. Copy `.env.example` to `.env` and replace the placeholders with your own values. Git ignores `.env`.

2. Start the database from the project folder:

   ```
   docker compose up -d --wait
   ```

3. Start the backend:

   ```
   cd backend
   ./mvnw spring-boot:run
   ```

   On Windows, use `.\mvnw.cmd spring-boot:run`.

4. In a second terminal, start the frontend from the project folder:

   ```
   cd frontend
   npm ci
   npm run serve
   ```

5. Open http://localhost:8080.

To stop the database, run `docker compose stop`. The data is kept for next time.

## API

| Method | Path | Success | Errors |
|---|---|---|---|
| GET | `/api/surveys` | 200 | |
| GET | `/api/surveys/{id}` | 200 | 404 |
| POST | `/api/surveys` | 201, with a `Location` header | 400 |
| PUT | `/api/surveys/{id}` | 200 | 400, 404 |
| DELETE | `/api/surveys/{id}` | 200 | 404 |

A 400 for invalid fields includes one message per field:

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Validation failed",
  "errors": { "zip": "ZIP must be 5 digits" }
}
```

## Tests

| What | Folder to run in | Command | Needs |
|---|---|---|---|
| Backend: rules, status codes, startup | `backend` | `./mvnw test` | MySQL |
| Form validation rules | `frontend` | `npm run test:unit` | |
| API, with Postman/Newman | `tests` | `npm run test:api` | MySQL and the backend |
| Pages and saved data, with Selenium | `selenium-tests` | `./mvnw test` | MySQL, both apps running and Google Chrome |
| Pages in a real browser, with Playwright | `tests` | `npm run test:ui` | MySQL and Google Chrome |

Run `npm ci` once in `tests` first. The Playwright command starts the backend and frontend if they are not already running. The API and UI tests create their own made-up surveys and delete them afterwards.

The Selenium suite is the main UI suite. It uses page objects, explicit waits and data-driven tests, and it checks with SQL that MySQL holds exactly what was typed into the form. It writes a report to `selenium-tests/target/selenium-report.html`, with a screenshot for each failed test. Add `-Dheadless=true` to run it without opening browser windows. In PowerShell, use `.\mvnw.cmd test "-Dheadless=true"`.

### Continuous integration

[The GitHub Actions workflow](.github/workflows/ci.yml) builds the app and runs all of these tests on every push and pull request. If something fails, the app logs and the test reports are kept for seven days.

## What changed since the course version

- The database login moved out of the code into environment variables.
- The API returns correct status codes, and errors are handled in one place.
- Personal data from surveys is no longer printed in the log.
- A create request can no longer overwrite an existing survey.
- The form shows an error under each field as you fill it in.
- Browser popups were replaced with messages and a dialog on the page, plus loading, empty and error states.
- UI, API, database and unit tests were added, with a GitHub Actions workflow to run them.

## Known limits

- There is no login. Anyone who can open the app can see, change and delete every survey, so use made-up data only.
- The frontend always calls the API at `http://localhost:8085`, so it runs on one computer as it is.
