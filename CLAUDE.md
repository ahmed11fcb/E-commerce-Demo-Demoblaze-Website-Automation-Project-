# CLAUDE.md

This file guides Claude Code (claude.ai/code) when working in this repository.

UI test automation for the demoblaze demo store (https://www.demoblaze.com/), built
with Playwright for Java + TestNG in a Page Object Model. Tests run in parallel and
every run produces an Allure report.

## Hard rules

1. **Dependencies are frozen.** Do not add, remove, upgrade or downgrade any
   `<dependency>` or `<plugin>` in `pom.xml`, and don't change their versions
   or the `allure.*` version properties. This also covers "small" helpers
   (AssertJ, Lombok, Selenium, WebDriverManager, extra Allure modules…). If a
   task seems to need a new library, solve it with the current stack or ask
   the user first. Only an explicit request from the user allows a change.
   Current stack: Java 17, Playwright 1.58.0, TestNG 7.10.2,
   allure-testng 2.35.6, surefire 3.5.4, allure-maven 2.18.0 (Allure CLI 2.46.2),
   maven-clean 3.4.0, maven-resources 3.3.1.
2. **Every execution creates the Allure report.** `mvn test` must always end with
   `target/allure-report/index.html`. Don't remove or rebind the Allure setup in
   `pom.xml`, and don't run tests in a way that skips it (for example
   `-Dallure.skip`, invoking TestNG directly, or `mvn surefire:test`). After a
   run, mention the report path and the `Tests run / Failures` summary.
3. Keep the parallel design: `forkCount=0`, `parallel=methods`, `threadCount=${threads}`,
   the `ThreadLocal` session in `utils.Base`. `forkCount=0` is deliberate (the
   forked JVM gets killed on this machine).
4. Don't edit `src/main/resources/testing.properties` to make a run pass. Use
   `-D<key>=<value>` overrides.

## Commands

```bash
mvn -q test-compile                                   # compile check
mvn test                                              # whole suite, 4 threads, then Allure report
mvn test -Dheadless=true                              # recommended for parallel runs
mvn test -Dheadless=true -DexcludedGroups=knownBug    # stable suite (skip tests of known app defects)
mvn test -Dheadless=true -Dgroups=knownBug            # only tests of known defects (expected to fail)
mvn test -Dtest=LoginPageTests                        # one class
mvn test -Dtest=LoginPageTests#VerifyThatUserCanLoginWithValidCredentials   # one test
mvn test -Dthreads=2 -Dbrowser=firefox                # parallelism / any testing.properties key
mvn test -DtestFailureIgnore=false                    # CI gate: build fails on test failures
mvn test -Dsurefire.suiteXmlFiles=testng.xml -Dheadless=true   # whole suite from testng.xml (all classes incl. knownBug)
mvn test -Dvideo=true                                 # also record videos, kept only for failed tests
mvn allure:serve                                      # open latest results in a browser
```

How a `mvn test` run works (all wired in `pom.xml`):
1. `initialize`: `maven-clean-plugin` empties `target/allure-results`, so the report shows only this run.
2. `generate-test-resources`: `maven-resources-plugin` copies `target/allure-report/history` into the new results (trend charts).
3. `test`: surefire runs TestNG; `allure-testng` writes results to `target/allure-results`.
4. `test` (after surefire): `allure-maven` builds `target/allure-report/index.html` (single self-contained file). The Allure CLI is downloaded once to `.allure/` (git-ignored).

`testFailureIgnore` is `true` by default so that step 4 runs even when tests fail.
So `BUILD SUCCESS` does **not** mean all tests passed: read the
`Tests run: …, Failures: …` line or the report.

## Architecture

- `src/main/resources/testing.properties`: `url`, `browser` (`chromium`/`firefox`), `headless`.
- `utils.ConfigReader`: singleton that loads the properties, with `-D` overrides.
- `utils.BrowserFactory`: one isolated Playwright/Browser/Context/Page session.
- `utils.Base`: parent of every test class. Keeps one `BrowserFactory` per thread
  (`ThreadLocal`). `@BeforeMethod` opens the browser and navigates to `url`;
  `@AfterMethod` tears it down. Sets the web-first assertion timeout to 10 s.
- `utils.FailureEvidence`: on every failed test `Base` saves a screenshot to `target/evidence/<test>-<id>/`, plus a
  video with `-Dvideo=true`. The folder is emptied at the start of each run.
- `pages.*Page`: page objects extending `pages.BasePage` (`clickOnElement`,
  `fillTextInElement`, `getElement`, `getAlertMessageAfter` for native alerts).
  Pages: Home, Login, Signup, Product, Cart, PlaceOrder, Contact, AboutUs.
  No assertions and no static state in pages.
- `src/test/java/*PageTests.java`: default package, one class per page, extends
  `Base`. Every test is `VerifyThat…`, written Arrange → Act → Assert, creates
  its page objects locally and uses unique data (`System.nanoTime()`) for
  anything the site stores. `/** TC_xxx */` comments link tests to manual cases.
- `EndToEndTests`: cross-page journeys (`TC_E2E_*`). There the whole journey is the Act, with
  checkpoint values recorded after each stage and compared in Assert.
- `testng.xml` (project root): the whole suite, with the same parallel settings as the pom.
- Tests that check behaviour broken by a known application bug use
  `@Test(groups = "knownBug", description = "BUG_DEMOBLAZE_<NNN>: …")`.
- `test-cases/demoblaze/`: manual test cases per feature plus `exploration-report.md`
  (defect list `BUG_DEMOBLAZE_*`).

## Claude tooling in `.claude/`

- Skill `write-test-cases`: writes manual test cases (AAA-shaped) for a feature.
- Skill `automate-test-case`: turns test cases into tests that follow this
  framework (read it before writing or changing tests).
- Skill `allure-report`: after every test execution, checks that the Allure report is fresh (rebuilds it
  with `mvn allure:report` if not) and reports totals plus each failed/broken test. Use it after every run.
- Skill `write-bug-report`: writes a bug report for every failed test, with screenshots and videos, to
  `bug-reports/<site>/`. Use it after a run with failures.
- Agent `exploratory-tester`: explores a URL with `.claude/explorer/explore.mjs`
  (Node + Playwright, its own `node_modules`) and writes test cases.
- Agent `feature-coverage-reviewer`: compares the live site's features with the manual cases and automated tests,
  and writes the gaps to `test-cases/<site>/coverage-report.md`. Use it after adding cases or when the site changes.
- Agent `risk-based-prioritizer`: scores every case by impact and likelihood of failure and writes the execution order (P1-P4)
  with the commands to `test-cases/<site>/execution-priority.md`. Tell it what changed. Use it to choose what to run first.
- Agent `automate-test-reviewer`: reviews automated tests for framework structure, AAA and parallel safety.
