# Playwright Java Hybrid Automation Framework

Scalable hybrid automation framework built with Playwright, Java, TestNG, Gradle, Jenkins, and GitHub. The framework uses the Page Object Model, externalized configuration, thread-safe browser management, and data-driven execution through TestNG data providers.

## Stack

- Java 21
- Playwright for Java `1.58.0`
- TestNG `7.9.0`
- Gradle wrapper for build and dependency management
- Jenkins pipeline for CI execution
- GitHub repository structure and workflow for version control collaboration

## Framework Highlights

- POM-based page classes for maintainable UI abstraction
- Thread-local Playwright lifecycle for parallel TestNG execution
- External configuration via `config.properties` and JVM overrides
- CSV-backed test data providers for hybrid data-driven coverage
- Failure artifacts: screenshots and Playwright traces
- Suite-based execution for smoke and regression runs
- Jenkinsfile and GitHub Actions workflow for CI integration

## Project Structure

```text
src
|-- main/java/com/demo/framework
|   |-- constants
|   |-- enums
|   |-- exceptions
|   |-- factories
|   |-- listeners
|   |-- pages
|   `-- utils
`-- test
    |-- java/com/demo/tests
    |   `-- dataproviders
    `-- resources
        |-- config
        |-- suites
        `-- testdata
```

## Prerequisites

- JDK 21 installed and available on `PATH`
- Git installed for repository versioning
- Jenkins agent with Java available
- Network access to download Playwright browser binaries

## Run Commands

Install Playwright browsers:

```bash
./gradlew installBrowsers
```

Run the default smoke suite:

```bash
./gradlew clean test
```

Run smoke explicitly:

```bash
./gradlew clean smoke
```

Run regression:

```bash
./gradlew clean regression
```

Override runtime settings from the command line:

```bash
./gradlew clean regression -Dbrowser=firefox -Dheadless=false -DbaseUrl=https://www.saucedemo.com
```

## Configuration

Default configuration is stored in [src/test/resources/config/config.properties](src/test/resources/config/config.properties).

Supported runtime overrides:

- `browser`
- `headless`
- `baseUrl`
- `slowMo`
- `defaultTimeout`
- `navigationTimeout`
- `viewportWidth`
- `viewportHeight`
- `trace.enabled`

## Test Data

Login test data is stored in [src/test/resources/testdata/login-data.csv](src/test/resources/testdata/login-data.csv). Each row supports:

- `scenario`
- `username`
- `password`
- `expectedTitle`
- `expectedError`
- `runMode`

## Jenkins Pipeline

[Jenkinsfile](Jenkinsfile) provides:

- parameterized browser selection
- parameterized suite selection
- headless toggle
- artifact archiving for reports, test results, screenshots, and traces

For Linux Jenkins agents, install the required Playwright system dependencies in the node image or switch the browser installation stage to `installBrowsersWithDeps`.

## GitHub Version Control

Initialize and push the framework to GitHub:

```bash
git init -b main
git add .
git commit -m "Initial Playwright Java hybrid framework"
git remote add origin <your-github-repo-url>
git push -u origin main
```

The repository already includes:

- `.gitignore` for Gradle, IntelliJ, and test artifacts
- `.github/workflows/ci.yml` for optional GitHub CI validation

## Reporting Artifacts

Execution outputs are created under `build/`:

- `build/reports/tests/` for Gradle HTML reports
- `build/reports/testng/index.html` for the custom TestNG execution dashboard
- `build/reports/extent/*.html` for Extent Spark reports
- `build/test-results/` for XML results
- `build/artifacts/screenshots/` for failure screenshots
- `build/artifacts/traces/` for Playwright trace archives
