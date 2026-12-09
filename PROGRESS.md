# CivicPulse Learning Progress

Last updated: 2026-12-09 (Australia/Adelaide)

This log records the two learning sessions so far, their verified outcomes, and the next small step. A step is marked verified only when supported by an observed result or a reported check. Files being present does not by itself confirm that they work in the browser.

## Project direction

- Workspace: `G:\Coding\CivicPulse_Rebuild`.
- Frontend: React, TypeScript, Vite, and Tailwind CSS.
- Backend: Java and Spring Boot. This replaced the original Flask/Python plan.
- Database: SQLite, accessed through JDBC.
- First-version goal: registration and login, event creation, administrator approval, then public display of approved events.
- Out of scope for this version: business promotions, comments, and following.
- Project-facing text and documentation use English; teaching explanations use Chinese.
- Learning approach: the learner writes code and runs commands, one small verifiable stage at a time. The assistant can inspect files and explain results; direct edits are made when specifically requested.

## Session 1 — 2026-12-04 to 2026-12-05

### Completed and verified

1. Initialized the frontend in `frontend/` and displayed an English CivicPulse homepage.
2. Added Tailwind styling, navigation to the events section, and an empty-state message.
3. Practised JSX expressions, variables, TypeScript types, objects, arrays, and rendering lists with `.map()` and unique keys.
4. Verified both populated and empty event-list states.
5. Switched the backend plan to Java and generated a Spring Boot project in `backend/`.
6. Confirmed JDK 26.0.1 and configured the project to target Java 25 with Spring Boot 4.2.0.
7. Created `GET /api/health`, returning `{"status":"ok"}`.
8. Created `GET /api/events`, initially returning two hardcoded sample events.
9. Configured Vite to proxy `/api` requests to the backend on port 8080.
10. Connected the React homepage to the events API using `fetch`, `useState`, and `useEffect`.
11. Verified that changing an event in the backend changes the homepage after restarting the backend and refreshing the browser.
12. Verified that stopping the backend produces a loading-error message instead of an empty-list message.
13. Added the SQLite JDBC dependency and received `BUILD SUCCESS` from the backend tests.

### Concepts learned

- A `.tsx` file can contain TypeScript logic and JSX describing the interface.
- JSX braces evaluate an expression; text outside the braces is displayed literally.
- `string` is a TypeScript type; `'string'` is a specific string literal type.
- Arrays use `[]`; each object inside an array uses `{}`.
- React state updates cause the interface to update.
- Loading, failed requests, and successful empty responses are different states.
- Java public top-level types belong in files with matching names.
- Controllers handle HTTP requests; records hold structured data.
- JSON can contain several objects while being displayed on one line.

### Environment notes

- Use `npm.cmd` in PowerShell because the machine's script policy blocks `npm.ps1`.
- `frontend/.npmrc` uses the project's `.npm-cache` directory to avoid permissions problems with the global npm cache.
- Maven Wrapper (`mvnw.cmd`) supplies the project's Maven version without requiring a separate Maven installation.

### Stage summary

The project progressed from an empty folder to a working frontend and backend with an event API. The learner can follow a request from the browser through Vite to Java, and distinguish successful data loading from failure.

At the session pause, the instructions for creating the SQLite database and events table had been provided, but their acceptance checks were not yet confirmed. Session 2 resolved that pending item.

## Session 2 — 2026-12-09

### Completed and verified

1. Confirmed `DatabaseInitializer.java`, the `civicpulse.db` database file, and an initially empty `events` table through read-only inspection.
2. Confirmed that the root `.gitignore` excludes `/backend/civicpulse.db*`.
3. Added two sample events to SQLite using `INSERT ... ON CONFLICT(id) DO NOTHING`.
4. Observed insertion counts of `2` on the first run and `0` after restarting, demonstrating that the existing records persist and are not inserted again.
5. Replaced the hardcoded events response with a database query in `EventController`.
6. Verified the query by changing `ORDER BY id` to `ORDER BY id DESC`, restarting, and observing the changed response order. Restored ascending order afterward.
7. Created the `users` table with `id`, unique case-insensitive `email`, `password_hash`, and a constrained `role` defaulting to `USER`.
8. Confirmed `Users table is ready.` and successful database initialization in the startup logs.
9. Added `spring-security-crypto` and tested password hashing with PBKDF2-HMAC-SHA256, a 16-byte random salt, and 600,000 iterations.
10. Verified that the encoded result differs from the plaintext, the correct password matches, and an incorrect password does not match.
11. Moved the encoder configuration into `PasswordConfig` and updated the test to use that configuration. The test passed again.
12. Added the validation dependency and `RegisterRequest`, including email and password constraints. The backend test run reported two tests with no failures or errors.
13. Implemented `POST /api/auth/register` in `AuthController` with input validation, lowercase email normalization, password hashing, parameterized SQL, and a server-assigned `USER` role.
14. Verified registration and rejection cases through PowerShell requests:

| Scenario | Observed HTTP status | Meaning |
| --- | --- | --- |
| Valid new account | 201 | Account created |
| Repeated email | 409 | Registration conflicts with an existing account |
| Invalid email format | 400 | Input rejected |
| Password below the minimum length | 400 | Input rejected |

These registration checks were manual HTTP checks, not automated controller tests.

### Implemented, awaiting acceptance checks

- `frontend/src/RegisterForm.tsx` exists with controlled email and password inputs, labels, autocomplete settings, and password-length guidance.
- `App.tsx` imports and displays `<RegisterForm />` below the events section.
- Submission currently only calls `preventDefault()`. There is no submit button or registration API request in this component yet.
- Browser verification and a frontend build after this latest form change have not been reported. They remain the first checks for the next session.

### Concepts learned

- SQL tables, primary keys, unique constraints, defaults, and `CHECK` constraints.
- Repeated initialization can preserve existing records with `ON CONFLICT ... DO NOTHING`.
- `executeUpdate` performs database changes; `executeQuery` returns rows to read.
- `while (result.next())` visits the returned rows, and an `ArrayList` collects response objects.
- Startup logs appear in the terminal running the backend, not in the browser.
- Password hashing and password matching are different from decrypting a password.
- `@Configuration`, `@Bean`, and constructor injection let application code share configured tools.
- JUnit assertions check expected behavior; a successful build alone does not prove every feature has been tested.
- `@RequestBody` reads JSON, `@Valid` triggers validation, and `BindingResult` exposes validation errors.
- Prepared-statement placeholders keep submitted values separate from SQL instructions.
- HTTP 201, 400, and 409 communicate different outcomes. PowerShell may display expected rejection responses in red.
- A React component can be defined in its own file and imported into another component.
- Controlled inputs connect `value`, `onChange`, and React state.

### Deferred environment warning

Java reports a native-access warning when the SQLite driver loads its native library. Database operations succeeded. The learner chose to leave this warning unchanged for now. A startup option was discussed but its adoption was not confirmed.

### Stage summary

Events are now read from a persistent SQLite database. The registration backend creates ordinary users with password hashes and rejects duplicate or invalid input. The frontend registration inputs are implemented, with their final checks and API submission still pending.

Registration does not yet create a logged-in session. Login, event creation, and administrator approval have not been implemented. The current homepage shows sample events; it does not yet filter events through an approval workflow.

## Current file map

| File | Purpose |
| --- | --- |
| `frontend/src/App.tsx` | Homepage, event fetching, loading/error/empty states, and form placement |
| `frontend/src/RegisterForm.tsx` | Registration inputs; submission is not connected yet |
| `frontend/vite.config.ts` | React/Tailwind configuration and development API proxy |
| `backend/pom.xml` | Backend dependencies and build configuration |
| `backend/src/main/java/com/civicpulse/backend/HealthController.java` | Health endpoint |
| `backend/src/main/java/com/civicpulse/backend/CommunityEvent.java` | Event response data |
| `backend/src/main/java/com/civicpulse/backend/EventController.java` | Query events from SQLite |
| `backend/src/main/java/com/civicpulse/backend/DatabaseInitializer.java` | Create tables and seed sample events |
| `backend/src/main/java/com/civicpulse/backend/PasswordConfig.java` | Shared password encoder configuration |
| `backend/src/main/java/com/civicpulse/backend/RegisterRequest.java` | Registration input and validation rules |
| `backend/src/main/java/com/civicpulse/backend/AuthController.java` | Registration endpoint |
| `backend/src/test/java/com/civicpulse/backend/PasswordEncodingTest.java` | Password encoding and matching checks |

## Resume here next time

1. Verify the new registration inputs in the browser: typing, editing, clearing, password masking, and the existing event list.
2. Run the frontend build and resolve any reported issues.
3. In the next small implementation stage, add a submit button and POST the form data to `/api/auth/register`.
4. Handle pending submission, success, rejected input, and network failure in the form.
5. Continue toward login, authenticated event creation, administrator approval, and public display of approved events in later stages.

The sequence above is a roadmap, not a request to implement all steps at once.

## Useful commands

Start the backend from its directory so the relative SQLite path points to the intended database:

```powershell
cd G:\Coding\CivicPulse_Rebuild\backend
.\mvnw.cmd spring-boot:run
```

Start the frontend in a separate terminal:

```powershell
cd G:\Coding\CivicPulse_Rebuild\frontend
npm.cmd run dev -- --host 127.0.0.1 --port 5173 --strictPort
```

Frontend homepage: `http://127.0.0.1:5173/`.

Backend tests, from `backend/`:

```powershell
.\mvnw.cmd test
```

Password test only, from `backend/`:

```powershell
.\mvnw.cmd "-Dtest=PasswordEncodingTest" test
```

Frontend checks, from `frontend/`:

```powershell
npm.cmd run build
npm.cmd run lint
```

Press `Ctrl+C` in each running server terminal to stop it. This document update did not start servers or rerun tests.

## Format for future session entries

Append an entry when a learning session is wrapped up, and update the resume checklist:

```markdown
## Session N — YYYY-MM-DD

### Completed and verified
- Changes made and the evidence that verified them.

### Implemented, awaiting acceptance checks
- Work present in files but not yet confirmed by the learner or a check.

### Concepts learned
- The main programming concepts practised.

### Stage summary
A short description of the new capability and its current limits.

### Next small step
One concrete task and its acceptance criteria.
```
