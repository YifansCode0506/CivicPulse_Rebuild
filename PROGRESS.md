# CivicPulse Learning Progress

Last updated: 2026-12-26 (Australia/Adelaide)

The agreed Stage 4 feature scope is complete. The learner's final Git commit and push are pending. This log distinguishes learner-reported browser checks, automated tests, and direct inspection of the local database.

## Project direction

- Workspace: `G:\Coding\CivicPulse_Rebuild`.
- Frontend: React, TypeScript, Vite, and Tailwind CSS.
- Backend: Java and Spring Boot. This replaced the original Flask/Python plan.
- Database: SQLite, accessed through JDBC.
- The project ends after Stage 4.5. Users can register, sign in, create events, view their own events in **My Events**, and sign out.
- The learner removed Stages 5 and 6 from the plan on 2026-12-26. Administrator review and public release of user-created events are out of scope, along with business promotions, comments, and following.
- Project-facing text and documentation use English; teaching explanations use Chinese.
- Learning approach: the learner writes code and runs commands, one small verifiable stage at a time. The assistant can inspect files and explain results; direct edits are made when specifically requested.
- From 2026-12-12, each stage follows this workflow: implement, verify, update this log, then have the learner commit and push the stage before starting the next one.
- The learner combined Stages 2.4–2.6 in one Git commit after verifying HTTP logout.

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

### Implemented, awaiting acceptance checks at this session's close

- `frontend/src/RegisterForm.tsx` exists with controlled email and password inputs, labels, autocomplete settings, and password-length guidance.
- `App.tsx` imports and displays `<RegisterForm />` below the events section.
- At this point, submission only called `preventDefault()`. There was no submit button or registration API request in this component yet.
- Browser verification and a frontend build after this form change had not been reported. Session 3 completed submission and the acceptance checks.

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

## Session 3 — 2026-12-12

### Stage 1: Browser registration

Implemented and verified by the learner:

1. Connected `RegisterForm.tsx` to `POST /api/auth/register` with a JSON request body.
2. Added submitting, success, and error state, a submit button, and accessible feedback messages.
3. Disabled the inputs and submit button while a request is in progress.
4. Cleared the inputs after a successful registration and restored submission controls after completion or failure.
5. Confirmed successful registration with a new practice email, duplicate-email rejection, browser rejection of a short password, and failure feedback with button recovery when the backend is stopped.
6. Ran `npm.cmd run build` successfully: TypeScript checking and Vite production build passed.
7. Ran `npm.cmd run lint`: 0 warnings and 0 errors.

The browser checks and build/lint outputs were reported by the learner. The assistant reviewed the source diff and updated this document without rerunning those checks.

### Concepts learned

- A form's `onSubmit` receives a function to call when submission occurs.
- `preventDefault()` prevents the browser's default form navigation.
- `JSON.stringify` converts the input values into the JSON request body.
- HTTP status codes select the appropriate success or rejection feedback.
- A `finally` block restores submission state after either success or failure.
- Conditional button text and disabled controls communicate the pending state.
- A Git commit saves a local stage checkpoint; a push sends the commit to the configured remote repository.

### Stage summary

Registration now works from the browser through the Java API to SQLite. Successful requests clear the form, and rejection or service failure produces feedback. Login and session handling remain the next feature; registration itself does not sign the user in.

### Git handoff

- Branch: `main`.
- Remote: `origin`, configured for the CivicPulse_Rebuild repository on GitHub.
- Stage files: `frontend/src/RegisterForm.tsx` and `PROGRESS.md`.
- Commit: `cc728ed` — `feat: connect registration form to backend`.
- Follow-up inspection found this commit at both local `main` and the locally recorded `origin/main`, with a clean working tree before Stage 2.1 began.

### Stage 2.1: Login input and validation

Completed and verified:

1. Added `LoginRequest` with required email and password fields, email-format validation, and length limits.
2. Kept registration and login request types separate. Login checks existing credentials rather than enforcing the registration password minimum again.
3. Added `LoginRequestTest`, which directly invokes the validator and checks three cases: valid input, an empty password, and an invalid email.
4. Ran the targeted test with `.\mvnw.cmd "-Dtest=LoginRequestTest" test`.
5. The learner reported, and the saved Surefire report confirmed, `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`.

Concepts learned:

- A test class needs an executable method marked with `@Test`; an empty class alone does not create a test.
- `validator.validate(...)` returns the validation problems, and `.isEmpty()` indicates whether none were found.
- Input-format validation does not verify account existence or password correctness.

Stage summary: login input is now defined and its basic validation is tested. No login endpoint or authenticated session has been implemented yet. The assistant inspected the source and saved report without rerunning the test.

Git handoff:

- Stage files: `LoginRequest.java`, `LoginRequestTest.java`, and `PROGRESS.md`.
- Code commit: `71485a9` — `feat: add validated login request`. Follow-up inspection found it at local `main` and the locally recorded `origin/main`.
- This stage's documentation was not included in that commit and is being carried into the Stage 2.2 checkpoint.

### Stage 2.2: Find stored users by email

Completed and verified:

1. Added the internal `StoredUser` record containing the database ID, email, password hash, and role. This record is not an API response.
2. Added `UserRepository.findByEmail`, using a prepared statement and `Optional` to represent a found or missing user.
3. Made the repository database URL configurable, defaulting to `jdbc:sqlite:civicpulse.db`.
4. Added `UserRepositoryTest`, which creates its own SQLite database in a JUnit temporary directory and does not modify the application database.
5. Verified case-insensitive email lookup, all returned fields, an unknown email returning an empty result, and SQL-like input being treated as a parameter rather than an instruction.
6. The learner ran `.\mvnw.cmd "-Dtest=UserRepositoryTest" test`. The reported output and saved Surefire report both show `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`.

Concepts learned: separating database access into a repository, configuring a constructor argument with `@Value`, representing missing results with `Optional`, and testing database behavior with `@TempDir`.

Stage summary: the backend can now look up a stored user by email through a reusable repository. Password verification against that user, login endpoints, and sessions are still pending. The assistant reviewed the files and existing test report without rerunning the test.

Git handoff:

- Stage files: `StoredUser.java`, `UserRepository.java`, `UserRepositoryTest.java`, and `PROGRESS.md`.
- Commit: `53058ee` — `feat: add user lookup by email`. Follow-up inspection found it at both local `main` and the locally recorded `origin/main`.

### Stage 2.3: Verify stored credentials

Completed and verified:

1. Added `AuthenticatedUser`, containing only the user ID, email, and role, without a password or password hash.
2. Added `AuthenticationService`, combining the user repository with the configured password encoder.
3. Implemented successful credential verification as an `Optional<AuthenticatedUser>` result; an unknown account or wrong password returns an empty result.
4. Included a dummy hash comparison for unknown accounts to reduce the obvious processing-time difference from an immediate return. This is not a claim of identical execution times.
5. Added `AuthenticationServiceTest`, which uses a temporary SQLite database and a real encoded practice password.
6. Verified that the correct password returns the expected identity, an incorrect password fails, and an unknown account fails.
7. The learner ran `.\mvnw.cmd "-Dtest=AuthenticationServiceTest" test`. The reported output and saved Surefire report both show `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`.

Concepts learned: separating business logic into a service, injecting existing components, verifying a password with `matches`, and returning an identity without exposing stored password hashes.

Stage summary: the backend can verify an email/password pair against stored data. This service does not yet expose an HTTP login endpoint or establish a logged-in session. The assistant reviewed the files and saved test report without rerunning the test.

Git handoff:

- Stage files: `AuthenticatedUser.java`, `AuthenticationService.java`, `AuthenticationServiceTest.java`, and `PROGRESS.md`.
- Commit: `4e95668` — `feat: verify user credentials`. Follow-up inspection found it at local `main` and the locally recorded `origin/main`, with a clean working tree before Stage 2.4.

### Stage 2.4: Server-side login sessions

Completed and verified:

1. Added `LoginSessionService` to start a new session, read the current identity, and invalidate a session on logout.
2. Starting a login session invalidates the previous session and stores an `AuthenticatedUser` in a new session with a 30-minute idle timeout.
3. Reading an anonymous request does not create a session; ending a missing session is harmless.
4. Added `LoginSessionServiceTest` using Spring mock requests and sessions.
5. Inspected the saved test report: `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0`.

Stage summary: server-side session behavior has been tested, including a new session ID, identity reuse across mock requests, and logout invalidation. Real HTTP login and cookie exchange are not yet implemented or verified at this checkpoint.

Git status at this checkpoint: the learner explicitly deferred submission. These files are included in the combined Stages 2.4–2.6 handoff below.

### Stage 2.5: HTTP login and current-user lookup

Completed and verified:

1. Added `SessionController` with JSON-only `POST /api/auth/login` and `GET /api/auth/me`.
2. Connected validated login input to credential verification, then started a session only after successful authentication.
3. Returned identity data without passwords or hashes and used `Cache-Control: no-store` for successful identity responses and current-user responses.
4. Configured HttpOnly session cookies, SameSite=Lax, and cookie-only session tracking.
5. The learner verified login using PowerShell's `-SessionVariable loginSession` and received the expected ordinary-user identity.
6. A subsequent `/api/auth/me` request using `-WebSession $loginSession` returned the same identity without resubmitting credentials.
7. A `/api/auth/me` request without the saved session returned HTTP 401.

Stage summary: login now works over HTTP, and a client can reuse its session cookie to retrieve the current identity. Verification was performed manually with PowerShell; the frontend login interface and HTTP logout have not yet been completed. The assistant inspected the controller and configuration and recorded the learner's results.

Git status at this checkpoint: submission was still deferred. These files are included in the combined Stages 2.4–2.6 handoff below.

### Stage 2.6: HTTP logout

Completed and verified:

1. Added JSON-only `POST /api/auth/logout` to `SessionController`, calling the existing session invalidation service.
2. The endpoint returns HTTP 204 with no response body and `Cache-Control: no-store`.
3. The learner confirmed the manual HTTP sequence: log in, log out with the saved client session (204), query `/api/auth/me` using that same session (401), and repeat logout (204).

Stage summary: the backend now supports HTTP login, current-user lookup, and logout. The old client session cannot retrieve an identity after logout. Repeating logout succeeds without creating a new authenticated session. Browser login/logout controls remain to be implemented; the HTTP checks were performed through PowerShell.

### Combined Git handoff: Stages 2.4–2.6

- The learner confirmed the logout acceptance checks and explicitly resumed Git submission.
- Files: `LoginSessionService.java`, `SessionController.java`, `LoginSessionServiceTest.java`, `backend/src/main/resources/application.properties`, and `PROGRESS.md`.
- Commit: `4db97a7` — `feat: add session login and logout`.
- Session-service tests and manual login/current-user/logout checks are complete. The assistant reviewed the source and updated this log; no new tests were run during this documentation update.
- Follow-up inspection found this commit at local `main` and the locally recorded `origin/main`, with a clean working tree before Stage 3.1 began.

### Stage 3.1: Browser login and identity display

Completed and verified:

1. Added a shared frontend `AuthenticatedUser` type containing the ID, email, and role.
2. Added `LoginForm.tsx` with controlled inputs, JSON submission to `/api/auth/login`, session-cookie handling, a pending state, and error feedback.
3. Connected the form's `onLogin` callback to `App` state. Successful login displays the email and hides the login and registration forms.
4. The learner confirmed all four browser acceptance checks: incorrect-password feedback; backend-unavailable feedback with button recovery; successful login after restarting the backend; and continued normal event-list display.
5. The learner reported a successful `npm.cmd run build` and `npm.cmd run lint` with 0 warnings and 0 errors.

Concepts learned: passing callbacks through props, keeping shared state in the parent component, conditional rendering, grouping JSX with fragments, and distinguishing build checks from browser behavior checks.

Stage summary: users can now sign in from the homepage and see their email. The displayed identity is currently held in React memory; refreshing the page resets that display even if the server session is still valid. Restoring the identity after refresh and adding browser logout controls remain for later stages. The assistant reviewed the source and recorded the learner's checks without rerunning them.

Git handoff:

- Stage files: `frontend/src/App.tsx`, `frontend/src/LoginForm.tsx`, `frontend/src/types.ts`, and `PROGRESS.md`.
- Commit: `2907ddd` — `feat: add browser login form`.
- Follow-up inspection found this commit at local `main` and the locally recorded `origin/main`, with a clean working tree before Stage 3.2 began.

## Session 4 — 2026-12-13

### Stage 3.2: Restore the displayed identity after refresh

Completed and verified:

1. Added a separate effect in `App.tsx` to request `/api/auth/me` with same-origin credentials and without using the browser response cache.
2. Added authentication-loading and authentication-error states. HTTP 401 displays the login and registration forms; a successful response restores the user identity; other failures display an error.
3. Added effect cleanup to ignore results from a request whose effect has been cleaned up.
4. The learner reported a successful `npm.cmd run build` and `npm.cmd run lint` with 0 warnings and 0 errors.
5. The learner confirmed all four browser checks: identity restored after refreshing while signed in; forms shown in a new private window; an authentication-check error after stopping the backend and refreshing; and recovery after restarting the backend and refreshing.

Concepts learned: React state resets on page reload while a session cookie may remain valid; the backend determines whether that session is authenticated; checking, anonymous, authenticated, and failed-check states have different meanings. A backend restart can discard the current in-memory sessions.

Stage summary: the homepage now checks the existing session on load and restores the signed-in display when the session remains valid. A failed request is distinguished from a confirmed anonymous response. Browser logout controls are the next small stage. The assistant inspected the source and recorded the learner's checks without rerunning the build, lint, or browser checks.

Git handoff:

- Stage files: `frontend/src/App.tsx` and `PROGRESS.md`.
- Commit `aeefeae` — `feat: restore login state on page refresh`.
- Local `main` and the locally recorded `origin/main` both pointed to this commit when Stage 3.3 began.

## Session 5 — 2026-12-26

### Stage 3.3 — Sign out from the homepage

The learner added a **Sign out** button below the signed-in email in `App.tsx`. Clicking it sends a JSON `POST` request to `/api/auth/logout` with the session cookie. The button is disabled while the request is pending.

The frontend clears `currentUser` after HTTP 204. This response has no body to parse. If the request fails, the page keeps the last displayed identity, shows an error, and enables another attempt.

#### Verification

- The assistant reviewed the changes and ran `npm.cmd run build` and `npm.cmd run lint`. Both passed.
- The learner indicated the stage was ready to commit. Individual browser results were not reported. The browser checklist covered button visibility, return to the forms after sign-out, remaining signed out after refresh, and error recovery when the backend is unavailable.

#### Stage summary

The homepage now supports sign-in, session lookup on refresh, and sign-out. Refreshing after sign-out checks whether the server still recognizes the session, since the page requests `/api/auth/me` again.

#### Git handoff

- Commit `383813c` — `feat: add browser sign-out`.
- Local `main` and the locally recorded `origin/main` both pointed to this commit, with a clean working tree before the roadmap update.

### Stage 4.1 — Link events to their creators

The learner added `user_events` in `DatabaseInitializer.java`. Each event has an ID, a title, a location, and a required `creator_id` that references `users.id`. One user can own many events. The public endpoint still reads only the sample `events` table.

#### Verification

- The learner reported no issues with the startup, restart, and public event checks.
- Read-only inspection of the application database confirmed the four columns, the foreign key, and both original sample events. `PRAGMA foreign_key_check` reported no violations.
- A separate in-memory SQLite database using the same table definitions accepted two events for one user and rejected an event for a missing user with foreign key enforcement enabled. No test rows were written to the application database.

#### Stage summary

The database can now associate events with their creators. SQLite enables foreign key checks per connection. Stage 4.3 must enable them on the connection used to insert events and obtain the creator ID from the authenticated session.

#### Git handoff

- Commit `87843a7` — `feat: link user events to their creators`.
- Local `main` and the locally recorded `origin/main` both pointed to this commit before Stage 4.2.

### Stage 4.2 — Validate event input

`CreateEventRequest` accepts a title and a location. Both must contain non-whitespace text. The title may contain up to 100 characters and the location up to 200. Stage 4.3 will take the creator ID from the session.

#### Verification

Moving `CreateEventRequestTest.java` from `src/main/java` to `src/test/java` resolved the JUnit import errors. Maven makes the test dependencies available when compiling test sources.

The learner ran `./mvnw.cmd "-Dtest=CreateEventRequestTest" test` after adding the boundary case. The saved Surefire report confirmed that one test method passed with no failures, errors, or skips. Its six checks covered the following inputs.

- Accepted a typical event and an event with exactly 100 title characters and 200 location characters.
- Rejected a whitespace-only title, an empty location, a 101-character title, and a 201-character location.

#### Stage summary

The request validation rules are verified. The next step is to apply them to the authenticated event creation endpoint. Continue with complete code examples and explanations so the learner can enter and run each step without fill-in exercises.

#### Git handoff

- Commit `565de24` — `feat: validate event creation requests`.
- Local `main` and the locally recorded `origin/main` both pointed to this commit before Stage 4.3.

### Stage 4.3 — Create events for the signed-in user

`UserEventController` handles JSON requests to `POST /api/my-events`. It checks the session and validates the event details before inserting a row into `user_events`. The controller takes the creator ID from the session, trims the title and location, and enables foreign key checks on the connection used for the insert.

#### Verification

The learner confirmed all four manual PowerShell checks.

| Request | Result |
| --- | --- |
| Create an event without a session | HTTP 401 |
| Sign in with the practice account | Returned the expected user |
| Create a valid event with the saved session | HTTP 201 |
| Submit an empty title with the saved session | HTTP 400 |

Read-only inspection of SQLite found exactly one row in `user_events`. Event 1 was **Beach Cleanup** at **Glenelg Beach**, and its `creator_id` matched the practice account's ID of 1. There were no blank fields or foreign key violations. The public `events` table still contained two rows and no copy of the new event.

#### Stage summary

Signed-in users can now create private events through the API. The next step is to submit the same title and location from a React form.

#### Git handoff

- Commit `72ab534` — `feat: allow signed-in users to create events`.
- Local `main` and the locally recorded `origin/main` both pointed to this commit before Stage 4.4.

### Stage 4.4 — Create events in the browser

`App.tsx` displays `CreateEventForm` for signed-in users. The form shows character counts, checks for blank input, and sends the trimmed title and location to `POST /api/my-events`. A successful response clears the fields. If the server returns HTTP 401, the form calls `onSessionExpired` so the parent can show the sign-in form and a notice.

#### Verification

- The learner reported that the browser checks met expectations. These covered form visibility before and after sign-in, live character counts, rejection of a whitespace-only title, successful submission with cleared inputs, and hiding the form after sign-out.
- The assistant reviewed both React files and ran `npm.cmd run build` and `npm.cmd run lint`. Both passed.
- Read-only inspection of SQLite confirmed one **Community BBQ** at **Adelaide Park** (ID 2) alongside **Beach Cleanup** (ID 1). Both belong to the practice account. Neither event appeared in the public table, which still held two samples. No blank fields or foreign key violations were found.

#### Stage summary

Users can now save private events from the homepage. The final stage will display the current user's events and verify that a second account cannot see them.

#### Git handoff

- Commit `eba0646` — `feat: add event creation form for signed-in users`.
- Local `main` and the locally recorded `origin/main` both pointed to this commit before Stage 4.5.

### Stage 4.5 — My Events and project close

#### 4.5.1 — Read the signed-in user's events

`GET /api/my-events` takes the user ID from the server session and binds it to `WHERE creator_id = ?`. The query orders rows by descending ID. The endpoint sends `Cache-Control: no-store` and returns HTTP 401 for a missing session. The learner confirmed that anonymous access failed and the signed-in practice account received its two events in the expected order.

#### 4.5.2 — Display and refresh My Events

`MyEvents.tsx` displays the private list and handles loading, errors, an empty result, and an expired session. A successful creation triggers `onEventCreated` in the form. The parent increments `eventsVersion`, changing the list's React key so it reloads from the API. Both lists share the `CommunityEvent` type.

The learner reported that the two existing events appeared, **Weekend Football** at **Adelaide Oval** appeared first without a manual refresh, all three events survived a page reload, and signing out hid the private list and form while the public samples stayed visible.

#### 4.5.3 — Final verification

- The assistant ran `npm.cmd run build` and `npm.cmd run lint`. Both passed.
- The complete Maven test suite passed in a temporary project copy using Maven 3.10.2. All eight tests ran with zero failures, errors, or skips.
- A separate local HTTP check used a temporary SQLite database and independent sessions for two test accounts. Both accounts started with empty lists. Account A created two events and account B created one. A saw only its two events, newest first, and B saw only its own. Signing out of A caused its next private read to return 401. Signing back in restored A's list, and B's list stayed unchanged. Anonymous reads and writes returned 401. The public list retained its two samples.
- Read-only inspection of the learner's database found **Weekend Football**, **Community BBQ**, and **Beach Cleanup** under the practice account. None appeared in the public table. SQLite reported no foreign key violations. The temporary accounts and their events never entered this database.

#### Project summary

The learner built a React and TypeScript homepage backed by Spring Boot and SQLite. A user can register, sign in, refresh the page, create private events, view their own events, and sign out. The public homepage lists the two original samples. The backend checks ownership using the session before it returns personal records.

The main concepts practised were controlled inputs, callbacks and effects, HTTP status codes, server sessions, input validation, parameterized SQL, foreign keys, and testing with separate accounts. This completes the agreed project scope. No additional development stages are planned.

## Current file map

| File | Purpose |
| --- | --- |
| `frontend/src/App.tsx` | Homepage, event fetching, session lookup on load, signed-in identity display, and sign-out controls |
| `frontend/src/RegisterForm.tsx` | Registration inputs, API submission, pending state, and success/error feedback |
| `frontend/src/LoginForm.tsx` | Login inputs, API submission, pending state, and error feedback |
| `frontend/src/CreateEventForm.tsx` | Event inputs, character counts, API submission, feedback, and session expiry callback |
| `frontend/src/MyEvents.tsx` | Load and display personal events for the signed-in user |
| `frontend/src/types.ts` | Shared authenticated-user and community-event types |
| `frontend/vite.config.ts` | React/Tailwind configuration and development API proxy |
| `backend/pom.xml` | Backend dependencies and build configuration |
| `backend/src/main/java/com/civicpulse/backend/HealthController.java` | Health endpoint |
| `backend/src/main/java/com/civicpulse/backend/CommunityEvent.java` | Event response data |
| `backend/src/main/java/com/civicpulse/backend/EventController.java` | Query events from SQLite |
| `backend/src/main/java/com/civicpulse/backend/UserEventController.java` | Create and list private events using the signed-in user's ID |
| `backend/src/main/java/com/civicpulse/backend/DatabaseInitializer.java` | Create users, sample events, and user-owned events tables and seed the public samples |
| `backend/src/main/java/com/civicpulse/backend/PasswordConfig.java` | Shared password encoder configuration |
| `backend/src/main/java/com/civicpulse/backend/RegisterRequest.java` | Registration input and validation rules |
| `backend/src/main/java/com/civicpulse/backend/LoginRequest.java` | Login input and validation rules |
| `backend/src/main/java/com/civicpulse/backend/CreateEventRequest.java` | Event title and location validation rules |
| `backend/src/main/java/com/civicpulse/backend/StoredUser.java` | Internal database user record, including the password hash |
| `backend/src/main/java/com/civicpulse/backend/UserRepository.java` | Parameterized lookup of a user by email |
| `backend/src/main/java/com/civicpulse/backend/AuthenticatedUser.java` | Verified identity containing no password hash |
| `backend/src/main/java/com/civicpulse/backend/AuthenticationService.java` | Verify credentials using the repository and password encoder |
| `backend/src/main/java/com/civicpulse/backend/LoginSessionService.java` | Start, read, and invalidate server-side login sessions |
| `backend/src/main/java/com/civicpulse/backend/AuthController.java` | Registration endpoint |
| `backend/src/main/java/com/civicpulse/backend/SessionController.java` | HTTP login, current-user lookup, and logout endpoints |
| `backend/src/test/java/com/civicpulse/backend/PasswordEncodingTest.java` | Password encoding and matching checks |
| `backend/src/test/java/com/civicpulse/backend/LoginRequestTest.java` | Valid, empty-password, and invalid-email input checks |
| `backend/src/test/java/com/civicpulse/backend/CreateEventRequestTest.java` | Normal, blank, overlong, and exact-limit event inputs |
| `backend/src/test/java/com/civicpulse/backend/UserRepositoryTest.java` | User lookup checks against an isolated temporary SQLite database |
| `backend/src/test/java/com/civicpulse/backend/AuthenticationServiceTest.java` | Correct-password, wrong-password, and unknown-account checks |
| `backend/src/test/java/com/civicpulse/backend/LoginSessionServiceTest.java` | Session renewal, identity retrieval, anonymous access, and invalidation checks |

## Final Git checklist

1. **4.1 — Event ownership.** Verified and committed in `87843a7`.
2. **4.2 — Input validation.** Verified and committed in `565de24`.
3. **4.3 — Create events on the server.** Verified and committed in `72ab534`.
4. **4.4 — Create events in the browser.** Verified and committed in `eba0646`.
5. **4.5 — My Events and project close.** Verification complete. The learner will commit the controller, four frontend files, and this log with `feat: show and refresh the signed-in user's events`, push to `origin/main`, and check for a clean working tree.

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

Press `Ctrl+C` in each running server terminal to stop it.
