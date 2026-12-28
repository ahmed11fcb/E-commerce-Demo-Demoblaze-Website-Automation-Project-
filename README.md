# Demoblaze UI Test Automation

Automated UI tests for the [Demoblaze](https://www.demoblaze.com/) demo e-commerce
store, built with Playwright for Java and TestNG using the Page Object Model.
Tests run in parallel, and every Maven test run produces an Allure report.

## Tech stack

| Tool | Version |
|---|---|
| Java | 17 |
| Playwright for Java | 1.58.0 |
| TestNG | 7.10.2 |
| Allure TestNG | 2.35.6 |
| Build tool | Maven |

## What is covered

- Home page: navigation, categories, product listing and pagination
- Sign up, log in and log out
- Product details and add to cart
- Cart and place order
- Contact form and About us
- End-to-end purchase journey

## Getting started

You need JDK 17 or later, Maven and an internet connection. The first run downloads
the Playwright browsers and the Allure command line.

```bash
git clone https://github.com/ahmed11fcb/E-commerce-Demo-Demoblaze-Website-Automation-Project-.git
cd E-commerce-Demo-Demoblaze-Website-Automation-Project-
mvn test
```

## Running tests

| Goal | Command |
|---|---|
| Whole suite, visible browsers | `mvn test` |
| Headless | `mvn test -Dheadless=true` |
| Stable suite (skip known defects) | `mvn test -DexcludedGroups=knownBug` |
| Known defects only | `mvn test -Dgroups=knownBug` |
| One class | `mvn test -Dtest=LoginPageTests` |
| One test | `mvn test -Dtest=LoginPageTests#VerifyThatUserCanLoginWithValidCredentials` |
| Firefox with 2 threads | `mvn test -Dbrowser=firefox -Dthreads=2` |
| Record videos of failed tests | `mvn test -Dvideo=true` |
| Suite from `testng.xml` | `mvn test -Dsurefire.suiteXmlFiles=testng.xml` |
| Fail the build on test failures (CI) | `mvn test -DtestFailureIgnore=false` |

In PowerShell, put quotes around each `-D` argument, for example
`mvn test "-Dtest=LoginPageTests"`.

> **Note:** `BUILD SUCCESS` does not mean that every test passed. By default the build
> continues after test failures so that the report is still generated. Check the
> `Tests run: ..., Failures: ...` line or the Allure report.

## Configuration

Defaults are in `src/main/resources/testing.properties`. Override any of them with
`-D<key>=<value>`.

| Key | Default | Values |
|---|---|---|
| `url` | `https://www.demoblaze.com/` | Site under test |
| `browser` | `chromium` | `chromium`, `firefox` |
| `headless` | `false` | `true`, `false` |

Tests use 4 threads by default. Change this with `-Dthreads=<n>`.

## Allure report

After `mvn test`, open `target/allure-report/index.html` in a browser. It is a single
self-contained file. To serve the latest results instead, run:

```bash
mvn allure:serve
```

## Failure evidence

Every failed test saves a screenshot to `target/evidence/`. With `-Dvideo=true` it also
saves a video. The folder is emptied at the start of each run.

## Project structure

```text
src/main/java/pages/       Page objects
src/main/java/utils/       Browser session, base test class and configuration
src/main/resources/        testing.properties
src/test/java/             Test classes, one per page, plus EndToEndTests
test-cases/demoblaze/      Manual test cases and testing reports
bug-reports/demoblaze/     Bug reports with screenshots and screen recordings
testng.xml                 Full suite definition
.claude/                   Claude Code skills, agents and site explorer
```

Each test thread gets its own isolated browser session. Tests follow the
Arrange-Act-Assert pattern.

## Known defects

Tests that check behaviour broken by a known application defect belong to the `knownBug`
group and are expected to fail. The defects, `BUG_DEMOBLAZE_001` to `BUG_DEMOBLAZE_029`,
are described in the
[exploration report](test-cases/demoblaze/exploration-report.md).
