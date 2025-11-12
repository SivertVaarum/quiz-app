# Code Quality

## Purpose and Scope
This document captures the binding code-quality practices for Release 3 of the Quiz App. The
guidelines apply to every module in `quiz-app/` (`core`, `client-logic`, `persistence`, `rest`, `ui`,
`integration-test`, `report-aggregate`, and `make-package`) as well as the helper scripts in the
repository root (`verify.py`, `format.py`, `package.py`). Whenever a change spans multiple modules,
this document is the source of truth for deciding how code is structured, formatted, validated, and
reviewed. Testing strategy, coverage targets, and regression steps are documented separately in
`docs/release3/tests.md`; this chapter focuses on non-testing levers such as style, linting,
refactoring, and workflow automation.

## Architecture and Responsibilities
- `core` holds the domain model (`Quiz`, `Question`, `Option`, `DummyQuizData`) and all invariants.
  Constructors reject null/empty input, and collections are never exposed in a mutable form.
- `client-logic` is the UI-agnostic layer that coordinates quiz editing and play (`QuizFactory`,
  `QuizSession`, `RemoteQuizAccess`). Controllers in `ui` defer to these classes to keep JavaFX code
  thin. The module only depends on `core` and Jackson.
- `ui` provides the JavaFX desktop client. It consumes `client-logic` services (quiz editing,
  session management, remote access) and is the only place where FXML, TestFX, and Monocle are used.
- `persistence` implements the file-based repository through `QuizStorage`. It depends exclusively on
  `core`, so the same storage logic can be reused by `rest` and the desktop app.
- `rest` exposes `/quizzes` via Spring Boot. `QuizBackendController` delegates to
  `QuizBackendService`, which in turn uses the `persistence` module. Only this module depends on
  Spring.
- `integration-test` boots the REST server (via the Spring Boot Maven plugin) and drives the public
  HTTP API through `RemoteQuizAccessIntegration`.
- `report-aggregate` is a build-time helper that gathers JaCoCo data from every module into
  `quiz-app/jacoco/index.html`.
- `make-package` runs `jpackage` for the JavaFX client and REST server; it has no source code but
  verifies the binaries can be shipped.

Dependency flow is outward only: `core` is framework-free; `client-logic`, `persistence`, and `rest`
depend on it; `ui` depends on both `core` and `client-logic`. The JPMS `module-info.java` files
capture these boundaries and prevent accidental leakage of JavaFX/Spring dependencies into the core.

## Coding Style and Formatting
- We follow Google Java Style. Spotless uses `google-java-format`; run `mvn spotless:apply` (or
  `mvn spotless:check`) locally before committing, because Spotless is not bound to the Maven
  lifecycle.
- `.vscode/java-formatter.xml` matches the Maven formatter, and we cap line length at 120
  characters. Formatting/organising imports happens inside each module to avoid IDE drift.
- Domain classes favour immutability and explicit invariants. Use `Objects.requireNonNull`,
  defensive copies, or `List.copyOf` when returning collections. Avoid exposing mutable state from
  JavaFX controllers—pass data through `client-logic` abstractions instead.
- Prefer small, intention-revealing methods. Shared helpers belong in `client-logic` so that they
  can be reused by JavaFX and integration tests without duplicating logic.
- JavaDoc is required on every public type and method. It must describe the behaviour, pre/post
  conditions, nullability expectations, and notable error codes/exceptions. Inline comments are only
  added when the reason for an implementation detail is non-obvious.

## Static Analysis and Tooling
- `mvn verify` (run from `quiz-app/`) executes unit tests, TestFX suites, Checkstyle, SpotBugs, and
  JaCoCo. The Checkstyle ruleset lives in `config/checkstyle/eclipse-java-google-style.xml`
  (referenced as `google_checks.xml`), and SpotBugs uses the custom suppression list in
  `config/spotbugs/exclude.xml`. Violations fail the build; suppressions require a short
  justification.
- SpotBugs HTML reports are written to `target/site/spotbugs.html` inside each module; Checkstyle
  reports are under `target/site/checkstyle.html`. Treat warnings in those reports as regressions.
- Run `python/python3 verify.py` from the repository root when you want the faster loop: it executes
  `mvn clean verify -T 1C` and reruns `mvn checkstyle:check`, failing if any `[WARN]` lines appear.
- Keep third-party code generators (e.g., `jpackage`, JaCoCo) out of source control. Generated files
  belong under `target/` or `package/` and are cleaned before committing.

## Error Handling and API Behaviour
- All input is validated at the boundaries: domain constructors throw `IllegalArgumentException` or
  `NullPointerException` for invalid data; `QuizFactory`/`QuizSession` guard against inconsistent
  indexes; `RemoteQuizAccess` rejects blank names and wraps HTTP failures in `IOException` or
  `Optional<Integer>` error codes.
- The REST API exposes `/quizzes` without versioning. `QuizBackendController` returns
  `ResponseStatusException` with `404` for missing quizzes, `400` for mismatched names, and `500`
  for persistence failures. There is no global `@RestControllerAdvice`, so any future error-envelope
  standardisation must be implemented per endpoint.
- Clients send and receive the canonical `core.Quiz` representation. Serialization happens via
  Jackson both in the REST layer and in `RemoteQuizAccess`, keeping mapping responsibilities out of
  the UI.

## Workflow and CI
- Local workflow:
  1. `mvn spotless:apply`
  2. `python/python3 verify.py` (or `mvn clean verify -T 1C`)
  3. Inspect `target/site/spotbugs.html` and `target/site/checkstyle.html` if the build fails.
- Packaging (`mvn -pl make-package package` or `python/python3 package.py`) is optional for development but
  must succeed when preparing a release candidate to prove that both the JavaFX client and REST
  server produce runnable installers.

## Refactoring and Maintainability
- We extracted quiz-building and play state into the `client-logic` module so UI layers and future
  clients reuse the same safeguards. `QuizFactory` centralises validation when editing questions
  (bounds checking, null guards, immutable construction) instead of duplicating this logic across
  FXML controllers (`quiz-app/client-logic/src/main/java/client/logic/QuizFactory.java:20-175`).
- `QuizSession` holds the quiz lifecycle as a resettable singleton (`quiz-app/client-logic/src/main/java/client/logic/QuizSession.java:10-199`). The UI, headless tools, and integration tests can all
  query score, timing, and completion state without exposing JavaFX internals, which keeps the state
  machine consistent.
- Remote persistence concerns were moved out of the UI and into `RemoteQuizAccess`
  (`quiz-app/client-logic/src/main/java/client/logic/RemoteQuizAccess.java:20-194`). The class wraps
  HTTP plumbing, enforces argument validation, and produces explicit status codes so controllers
  only deal with domain objects.
- `QuizPickerLauncher` is now the sole bridge between JavaFX scenes and remote CRUD actions
  (`quiz-app/ui/src/main/java/ui/pages/picker/QuizPickerLauncher.java:1-96`). This removes modal
  setup and networking code from individual pages and enables experiments with alternative clients,
  because `client-logic` exposes the same API without JavaFX dependencies.
- Refactors follow “boy-scout” rules: when touching a file we align it with Checkstyle/Spotless,
  replace ad-hoc null checks with `Objects.requireNonNull`, and document decisions that are not
  obvious. This incremental approach avoided risky big-bang rewrites while still improving
  readability and maintainability release by release.

## Logging and Observability
- We rely on Spring Boot’s default logging in the REST module and the built-in JavaFX logging in the
  client. Add contextual log lines (never secrets, tokens, or personal data) around error paths or
  complex flows. Prefer structured log messages with identifiers (quiz name, question UUID) so that
  manual debugging and integration tests can reference the same data.
