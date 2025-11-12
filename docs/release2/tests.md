## Approach to Testing

### Test Strategy
We test all three layers of the architecture:

- **Core (domain):** unit tests for rules, validation, and calculations.  
- **Persistence (JSON):** integration tests that actually read/write files with Jackson. We use `@TempDir` for safe temporary directories and test both valid and invalid input.  
- **UI:** we test controller logic and input handling (not full JavaFX rendering). The UI is connected to test doubles of the domain layer. 

New features are only made together with corresponding tests.  
See also [work-practices](work-practices.md).

### Coverage Goals
We prioritize high coverage in **core** (goal ≥ 80% lines / high branch coverage).  
Persistence/UI: somewhat lower acceptable, but all critical control-flow branches and error cases must be covered.

### Core
* QuizFactory.java 94%
* QuizSession.java 93%
* Question.java 88%
* Option.java 100%
* Quiz.java 100%

### Ui
* CreateQuizController.java 72%
* HomeController.java 16%
* CreateQuizViewHelper.java 79%
* Main.java 67%
* FilePickerUtil.java 78%
* QuizPlayerViewHelper.java 94%
* QuizPlayerController.java 96%

### Persistance
* QuizPersistence.java 100% test-coverage

### Where Tests Are Located
- All tests are under `src/test/java` in each module.
- Test data (JSON templates etc.) are under `src/test/resources/...` only for core.  

Our project uses several quality assurance tools, all configured through Maven (`pom.xml` in root, and in each module).
- **Unit Testing (JUnit 5):**
  - Managed via `maven-surefire-plugin`.
  - All tests in `core`, `ui` and `persistence` run automatically, and the build fails if tests fail.
  - `ui` additionally uses **TestFX** and **Hamcrest** for testing JavaFX interactions.
- **Checkstyle:**
  - Plugin: `maven-checkstyle-plugin`.
  - Configuration: `google_checks.xml` with `failsOnError=true`.
  - Purpose: enforces Google Java Style consistently across modules.
- **SpotBugs:**
  - Plugin: `spotbugs-maven-plugin`.
  - Configuration: produces HTML reports, with rules refined by `config/spotbugs/exclude.xml`.
  - Purpose: detects common programming errors such as null pointer risks and resource leaks.
- **Spotless:**
  - Plugin: `spotless-maven-plugin`.
  - Configuration: automatically reformats code using `googleJavaFormat`.
  - Purpose: ensures consistent formatting and reduces manual style corrections.
- **JaCoCo:**
  - Plugin: `jacoco-maven-plugin`.
  - Configuration: generates both module-level and aggregated coverage reports in the `verify` phase.
  - Purpose: monitors test coverage across all modules.

**Summary:**
All tools are integrated in the Maven build lifecycle. This means:
- Style violations → fail the build (Checkstyle, Spotless)
- Logical bugs → reported and can block merges (SpotBugs)
- Missing/failed tests → fail the build (JUnit + Surefire)
- Insufficient coverage is visible in reports (JaCoCo)
This setup ensures that `core`, `ui`, and `persistence` remain consistent, reliable, and maintainable throughout development.

All of the above are run in `mvn verify`. Any failure will block merging.  
Config details/thresholds: see [code-quality](code-quality.md)

### Pull requests/Merge Policy
- Pull requests must be linked to an issue with clear acceptance criteria.  
- `mvn verify` must pass (tests, coverage, Checkstyle, SpotBugs).  
- Pair programming is documented in commit footers with:  Co-authored-by: Name <email>

### What We Test
# Core Module Tests
- **QuestionTest:** verifies question creation, getters, correct option lookup, and error handling.  
- **QuizTest:** checks quiz name, iteration order, and immutability of the questions list.  
- **QuizSessionTest:** tests score updates on answers, correctness flag, and quiz progression until finished.  

## Persistence Tests
- **QuizPersistenceTest:** verifies saving/loading quizzes to JSON, reading from bundled quiz.json, and throwing errors on missing files.  

## UI controllers
- **QuizControllerTest:** currently only a placeholder test, no actual UI logic tested yet.  

### Troubleshooting
- **Failing tests:** check reports in `target/surefire-reports`.  
- **Low coverage:** open `target/site/jacoco/index.html` and check “missed lines/branches”.  
- **Checkstyle/SpotBugs:** see HTML reports in `target/site/`.  