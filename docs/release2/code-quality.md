# Code Quality

## Coding Standards and Formatting
We follow Google’s Java style so the whole project looks the same. The Spotless Maven plugin runs `google-java-format` during `mvn validate`, and `.vscode/java-formatter.xml` makes the IDE follow the same rules. Because of that, formatting stays consistent whether we work locally or in CI.

## Static Analysis
Running `mvn verify` triggers two tools:
- `maven-checkstyle-plugin` with `google_checks.xml`. It scans both main and test code and fails the build if we break the style rules.
- `spotbugs-maven-plugin`, which generates an HTML report (see `config/spotbugs/exclude.xml` for the few suppressions we keep). When we intentionally keep mutable singletons around we add `@SuppressFBWarnings` so SpotBugs stays focused on real issues.

## Testing Approach
JUnit 5 (Jupiter) handles unit tests across the modules, and we manage the dependencies from the top-level POM. Mockito helps us isolate logic, while TestFX is used for UI regression tests. Tests live in each module (`core`, `persistence`, `ui`) and run through Maven Surefire so `mvn test` exercises the whole code base.

## Coverage Monitoring
The `jacoco-maven-plugin` attaches its agent automatically. After `mvn verify` each module writes a report under `target/site/jacoco/`. We also publish an aggregated HTML report to `quiz-app/jacoco/`, which is what we use for Release 2 status.

## Workflow Integration
Before committing we run `mvn spotless:apply` and `mvn verify` locally to make sure formatting, style, static analysis, and tests all pass. When we push our branch, CI runs the same commands and checks the JaCoCo coverage. If anything fails in CI, we fix it before the pull request can be merged.
