---
name: write-bug-report
description: Write bug reports for all failed or broken automated tests of a run in this Playwright Java + TestNG project, with a screenshot and optionally a screen recording of each failure as evidence. Groups failures by defect, separates application bugs from test and environment problems, and writes one Markdown report per bug plus an index to bug-reports/<site>/. Use after a run with failures, or whenever the user asks to report, document, log or write up bugs, defects or failed test cases, or asks for evidence, screenshots or videos of failures.
---

# Write bug reports for failed tests

Output: `bug-reports/<site>/` with one `<BUG_ID>.md` per defect, `README.md` as the index, and `evidence/`.
**Every failed or broken test must appear in it**, but tests that fail because of the same defect share one report.

Rules:
- Only report what the results and evidence show. Never invent steps, values, or a root cause. Mark a guess as a guess.
- Don't change tests, `pom.xml` or `testing.properties` here. Don't commit, push or file issues unless the user asks.
- Run Maven from PowerShell, and always with `mvn test` so the Allure report is built.

## 1. Get the failures and their evidence

`utils.Base` saves a screenshot of every failed test to `target/evidence/`, and a video too with `-Dvideo=true`.
Each `mvn test` empties that folder and the Allure results.

- **The latest run is the one to report:** go straight to the script.
- **A new run is needed:** run what the user asked for, with video:
  `mvn test "-Dvideo=true"` (add `"-Dgroups=knownBug"`, `"-Dtest=..."` and so on). Browsers are visible by
  default; add `-Dheadless=true` only if the user asks. Then use the `allure-report` skill.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\.claude\skills\write-bug-report\scripts\failure-evidence.ps1
```

It copies the evidence to `bug-reports/demoblaze/evidence/` (`-OutDir` for another site), and writes
`target/bug-report-failures.json`: test, parameters, `TC_` ids, bug id, error, location, and evidence links.

- **Exit 0:** every failure has a screenshot.
- **Exit 3:** some have none (for example, the run predates evidence capture). It prints the command that reruns them
  with video. The rerun replaces the results, so first copy the JSON to `target/bug-report-failures-original.json`.
  Afterwards run the script again and compare. A test that now passes is **not reproduced**: list it in the index
  as intermittent, with its original error. Don't drop it.
- **Exit 2:** there are no results. Run the tests.

## 2. Look at the evidence and triage

For each failure, read the error, the test source and **open the screenshot with Read**. Then classify it:

| Class | Signs | Where it goes |
|---|---|---|
| Known bug | Has a `BUG_*` id, and the evidence matches that defect in `test-cases/<site>/exploration-report.md` | Report under that id |
| New application bug | The site's behaviour contradicts the manual test case | Report under a new id: the next number after the highest in `exploration-report.md` and `bug-reports/` |
| Test problem | Wrong locator, wait, data or expectation | Index only, "Not application bugs" |
| Environment | Site down, network error, browser crash | Index only, "Not application bugs" |

- `broken` (a timeout or exception) is often a test or environment problem, but can be a real bug. Check the screenshot.
- A `BUG_*` id is not proof. If the test failed for a different reason, classify that reason.
- Evidence of a new bug is in `evidence/UNTRIAGED/`. Move it to `evidence/<new id>/` and link it there.
- **Native alerts are never visible in screenshots or videos.** Quote their text from the error instead.
- A video can't be opened with Read. Link it, and don't describe what it shows.

## 3. Write one report per bug

`bug-reports/<site>/<BUG_ID>.md`. Take steps and data from the test's Arrange and Act and the linked manual case,
written as user actions a person can repeat, not as code. If a report already exists, update it and keep what people added.

```markdown
# <BUG_ID>: <what is wrong, and where>

| | |
|---|---|
| **Severity** | High / Medium / Low (known bugs: same as the exploration report) |
| **Status** | Open |
| **Feature** | Place order |
| **Environment** | <url>, <browser>, Windows 11, <window or phone size if it matters> |
| **Last failed** | <failedAt> |
| **Test cases** | TC_ORDER_008 |

## Summary
One or two sentences: the problem and its effect on the user.

## Preconditions
## Steps to reproduce
1. ...

## Expected result
## Actual result

## Evidence
### `PlaceOrderPageTests.VerifyThat...` (parameters: `4111`)
Error: `<first meaningful line>` at `PlaceOrderPageTests.java:260`

![What the screenshot shows](evidence/<BUG_ID>/<file>.png)

[Screen recording](evidence/<BUG_ID>/<file>.webm)

## Notes
Only if useful: a confirmed root cause, a workaround, related bugs.
```

Give every failed test its own evidence entry, including each data-provider row. Severity: **High** = wrong orders or
money, data loss or exposure, or a blocked main flow. **Medium** = a feature misbehaves but has a workaround.
**Low** = cosmetic or minor.

## 4. Write the index

`bug-reports/<site>/README.md`: run date, command and totals, then:
1. **Bugs:** id (linked), title, severity, number of failed tests, highest severity first.
2. **Not application bugs:** test, class, reason, evidence links, suggested fix.
3. **Not reproduced:** test, original error.

## 5. Check and report back

Run the script again with `-Check`. It fails if a failed test isn't mentioned, an evidence link is broken, or a file
is unused. Fix the reports until it prints `OK`. Unused files may belong to an earlier run: ask before deleting them.

Then tell the user: the index path, failures covered, the number of bugs by severity, **new bugs first**, anything
classified as a test or environment problem, and any failure without evidence. Offer to add new bugs to
`exploration-report.md` and to commit. Videos can be large, so give the size of `evidence/` before committing.
