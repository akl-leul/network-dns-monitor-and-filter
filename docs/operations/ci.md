# Continuous Integration (CI)

CI is configured in `.github/workflows/ci.yml`:
1. Checks out the repository on `ubuntu-latest`.
2. Installs Temurin JDK 21 and Gradle 8.10.2.
3. Runs `gradle build --no-daemon` (compiles all modules and executes JUnit 5 suites).
4. Runs `gradle :ipmanager-application:run --no-daemon` as a startup smoke check.
