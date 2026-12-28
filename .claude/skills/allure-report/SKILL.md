---
name: allure-report
description: Make sure every test execution in this Playwright Java + TestNG project ends with a fresh Allure report (target/allure-report/index.html), regenerate it when a run did not produce one, and report the results (report path, total/passed/failed/broken/skipped, and each failed or broken test with its error and location). Use after ANY test execution (mvn test, one class, one test, the stable or knownBug suite, a rerun) and whenever the user asks for, about, or to open the Allure report, test results, or a run summary.
---

# Allure report after each execution

In this project `mvn test` already builds the report: `pom.xml` wires Allure into the
Maven lifecycle. This skill makes sure that happened for the run that just finished,
rebuilds the report if it did not, and reports the results the same way every time.

Hard rules from `CLAUDE.md`, which this skill does not change:
- **Do not touch `pom.xml`.** Its dependencies and plugins are frozen, and so is the Allure wiring
  (clean results in `initialize`, copy history in `generate-test-resources`, `allure:report` in `test`).
- **Never run tests in a way that skips the report**: no `-Dallure.skip`, no `mvn surefire:test`,
  no running TestNG directly. Always use `mvn test ...`.
- **Run Maven from PowerShell.** Under Git Bash, Maven is sometimes killed on this machine (exit 207).

## How the report is produced (for reference)

| Phase | Plugin | Effect |
|---|---|---|
| `initialize` | maven-clean-plugin | empties `target/allure-results`, so the report shows only this run |
| `generate-test-resources` | maven-resources-plugin | copies `target/allure-report/history` into the results, for trend charts |
| `test` | surefire + allure-testng | runs the tests and writes `*-result.json` to `target/allure-results` |
| `test` (after surefire) | allure-maven (`singleFile=true`) | builds `target/allure-report/index.html` and `summary.json` |

`testFailureIgnore=true` is the default, so a run with failing tests still reaches the report step and
still prints `BUILD SUCCESS`. **`BUILD SUCCESS` does not mean all tests passed.**

## Workflow (do this for every execution)

### 1. Record the start time and run the tests with `mvn test`

Run it in **PowerShell**, recording the start time in the same command:

```powershell
$start = Get-Date; mvn test -Dheadless=true -DexcludedGroups=knownBug; "mvn exit=$LASTEXITCODE"; $start.ToString('o')
```

Swap in whatever the user asked to run:
- `-Dtest=CartPageTests`
- `-Dtest=LoginPageTests#VerifyThatUserCanLoginWithValidCredentials`
- `-Dgroups=knownBug`
- `-Dthreads=2`
- `-Dbrowser=firefox`

A full suite takes about 2–3 minutes, so give the tool a 10-minute timeout or run it in the background.

### 2. Check the report and get its summary

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\.claude\skills\allure-report\scripts\allure-summary.ps1 -Since "<start time from step 1>"
```

The script checks that `target/allure-report/index.html` exists and was built after `-Since`.
- **Exit code 0:** it prints the totals from `summary.json`, then each failed or broken test, with:
  - the first line of its error;
  - the first stack frame in the project's own code (`pages.*`, `utils.*` or `*Tests`);
  - the TestNG `description`, if any. This holds the `BUG_DEMOBLAZE_*` id for knownBug tests.
- **Exit code 2:** the report is missing or stale. Go to step 3.

### 3. If the report is missing or stale, regenerate it

Find out why first:

| What the Maven output shows | Cause | What to do |
|---|---|---|
| `COMPILATION ERROR` | the tests never ran, so there are no results | Fix the compile error and rerun step 1. Don't build a report from old results. |
| `Tests run:` line present, but no `Report successfully generated` | the report step failed or was interrupted | Run `mvn allure:report` (it rebuilds from `target/allure-results`) |
| Maven ended with no `Tests run:` line (killed JVM, exit 207 / 0xCF) | an environment crash | Rerun step 1 from PowerShell. If it crashes again, tell the user. |
| `allure-results` is empty | nothing ran (for example a `-Dtest` filter that matched nothing) | Check the filter and rerun |

`mvn allure:report` reuses the plugin's configuration (single-file report in `target/allure-report`).
It does not run any tests. Rerun step 2 after it.

The Allure CLI is downloaded once into `.allure/` (git-ignored). If that download fails (offline or
behind a proxy), say so. Don't add or change plugins to work around it.

### 4. Report to the user

Always include the following:

1. **The report path:** `target/allure-report/index.html`. It is a single self-contained file that opens straight in a browser. `mvn allure:serve` is an alternative.
2. **The totals line,** using the same counts as Allure: `total N | passed N | failed N | broken N | skipped N`. Also give surefire's `Tests run / Failures / Errors / Skipped` line from the Maven output.
3. **Each failed or broken test,** with its error and location, and a one-line reading of each. Allure's statuses mean different things:
   - **failed**: an assertion failed. The app or the expectation is wrong.
   - **broken**: an exception such as a `TimeoutError` or `IllegalStateException`. Usually a wait, a locator or the environment, not the assertion itself.
   - **knownBug tests** (when `-Dgroups=knownBug` ran) are *expected* to fail. List them separately with their `BUG_DEMOBLAZE_*` id, and don't count them as regressions.
4. **What the command was,** including which groups were included or excluded, so the counts can be compared between runs.

Example:

```
Allure report: target/allure-report/index.html
Stable suite (-DexcludedGroups=knownBug, 4 threads): total 116 | passed 115 | failed 0 | broken 1 | skipped 0
Surefire: Tests run: 116, Failures: 1, Errors: 0, Skipped: 0
- [BROKEN] LoginPageTests.VerifyThatUserStaysLoggedOutAfterBrowserBackAndReload
  Timeout 30000ms exceeded @ pages.HomePage.logout(HomePage.java:70)
  The page's load event never fired after logout. This is a wait problem in the page object, not a login defect.
```

Don't call a run "green" unless failed, broken and unknown are all 0.

## Several executions in a row

Each `mvn test` replaces the previous results (the `initialize` clean). So:
- report after **each** run, before the next one starts;
- if you rerun only the failed tests (`-Dtest=Class#method+method2`), the report then covers just those. Say so, and quote the full-suite numbers from the earlier run next to them.

The trend charts (history) carry over between runs, so the report's "Trend" widget shows earlier runs too.

## Files

- `scripts/allure-summary.ps1`: checks that the report is fresh and prints the summary. It only reads files.
