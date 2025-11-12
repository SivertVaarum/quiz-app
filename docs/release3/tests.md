# Testing
Each module has unit-tests covering its own self contained logic, in addition we have a few integration tests for communication between modules.

## Coverage
![Jacoco Coverage Report](images/jacoco-coverage.png)

## DummyQuizData
`DummyQuizData.java` is only used for tests. It can generate dummy data for all the classes in core, so an array of options, list of questions or a whole Quiz.

## UI tests
TestFX runs headless by default (`headlessTest=true`), using Monocle. If they don't run headlessly then it takes control of your device, which is quite frustrating, especially since it takes around 30s to complete. To run non headlessly run maven cmds with this flag `-DheadlessTest=false`

## Integration tests
`integration-test` module tests the communication from client to server, currently this only includes `RemoteQuizAccess` in `client-logic`. Needs to be a separate module due to client and server being independent from each other

## Tooling
- **JUnit + Maven Surefire** execute all suites when running `mvn verify`.
- **JaCoCo** attaches an agent in every module from `jacoco-collector` and aggregates the HTML report under `jacoco/` at the repository root.
- Mockito is used mainly in `ui` module to simulate communication with rest api, so mock responses are returned instead of actually sending the request to the server
