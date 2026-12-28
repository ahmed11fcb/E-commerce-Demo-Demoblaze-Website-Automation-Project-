---
name: write-test-cases
description: Design and write manual/functional test cases for any feature, user story, requirement, acceptance criteria, screen or bug the user describes. Applies test design techniques (equivalence partitioning, boundary values, decision tables, state transitions, error guessing) to cover positive, negative and edge scenarios, and writes each case in a structure (preconditions / steps / expected result) that maps directly to Arrange-Act-Assert automation. Use whenever the user asks to write, design, generate, list or derive test cases, test scenarios or a test suite for a feature, story, page or requirement, before any automation code is written.
---

# Write test cases for a feature

Turn a feature description into a complete, reviewable set of test cases. Every
case must be ready to automate later with the `automate-test-case` skill, so each
one follows Arrange → Act → Assert:

| Test case field | AAA section |
|---|---|
| Preconditions + Test data | Arrange |
| Steps | Act |
| Expected result | Assert |

## 1. Understand the feature first

Inputs can be a user story, acceptance criteria, a requirement doc, a screenshot,
a URL, a Jira ticket, or a few sentences. Pull out:

- **Actors**: who uses it (guest, logged-in user, admin…).
- **Inputs**: every field, with its type, required/optional, length, format and
  allowed values.
- **Business rules**: validations, calculations, limits, permissions.
- **Outputs**: what the user sees or what changes (messages, navigation, data,
  totals).
- **States**: for example empty/filled cart or logged in/out, and what moves
  between them.
- **Integrations and side effects**: alerts, emails, API calls, saved data.

If the feature is a page of the app under test (demoblaze, see
`src/main/resources/testing.properties`), you may open the live page or read the
matching page object in `src/main/java/pages/` to confirm fields and behaviour.

**Never invent business rules.** If something the cases depend on is missing
(limits, exact messages, who can do what), first ask the user up to 3 short
questions. If they want you to go ahead anyway, write the assumption into the
**Assumptions** section and mark the affected cases with `[ASSUMPTION]`.

## 2. Derive scenarios with test design techniques

Use every technique that fits the feature, and say which one produced each case
(the **Technique** column):

- **Equivalence partitioning (EP)**: one case per valid class and per invalid
  class of each input.
- **Boundary value analysis (BVA)**: min-1, min, min+1, max-1, max, max+1 for
  every length, number or date limit.
- **Decision table (DT)**: for rules that combine conditions (for example
  username valid/invalid × password valid/invalid). Show the table, then one case
  per meaningful rule column.
- **State transition (ST)**: valid and invalid transitions between states.
- **Error guessing (EG)**: empty input, only spaces, leading/trailing spaces,
  special characters and Unicode, very long input, case sensitivity, copy-paste,
  double click or double submit, browser back/refresh, session expiry,
  slow network.
- **Use-case / happy path (UC)**: the main end-to-end flows.

Cover these categories, as they apply:
**Positive**, **Negative**, **Boundary**, **UI/UX** (labels, placeholders,
messages, enabled/disabled state), **Security** (for example masked password,
injection-like input, access without login), **Integration/E2E**.

## 3. Rules for each test case

- One case checks one behaviour, and its **expected result** is observable and
  specific: the exact message text, the URL, the value or the element state.
  Never write "works correctly" or "an error appears".
- Steps are numbered, short and imperative, one user action per step
  ("Click **Log in**", "Enter `fady123` in **Username**").
- Preconditions describe the start state ("User is logged out", "Cart contains
  Nokia lumia 1520").
- Test data is concrete: real values, not "valid username".
- Cases are independent: no case relies on another case having run, or on the
  order cases run in. The automated suite runs tests **in parallel**, each in a
  fresh browser session (no shared cookies, cart or login). So every case sets
  up its own preconditions, such as "User is logged in as `fady123`" or "Cart
  contains Nokia lumia 1520".
- Data the system keeps (new accounts, emails, orders) must be unique per case.
  Write it as a pattern, for example username = `qa_user_<unique suffix>`, so
  parallel runs don't collide. Read-only shared data (an existing account,
  product names) is fine.
- **ID format**: `TC_<FEATURE>_<NNN>`, for example `TC_LOGIN_001`.
- **Title format**: `Verify that <expected behaviour>`. It becomes the automated
  method name `VerifyThat…`.
- **Priority**: High = core flow or blocking defect, Medium = important
  alternative or validation, Low = cosmetic or rare edge.
- **Automation candidate**: Yes/No, and if No a short reason (for example
  "visual check", "needs email inbox").
- Group cases that differ only by data into one case with a data table. This
  maps to a TestNG `@DataProvider`. Only group rows that share the **same**
  expected result.

## 4. Output

Write the suite to `test-cases/<feature-name>.md` (kebab-case) in the project
root (or to the folder the caller gives, such as `test-cases/<site>/<feature>.md`), creating the folder if needed, and also show a short summary in chat. Use
this structure:

```markdown
# Test Cases: <Feature name>

**Source:** <story / ticket / description given>
**Date:** <today>

## Scope
In scope: ...
Out of scope: ...

## Assumptions & open questions
- [ASSUMPTION] ...
- [QUESTION] ...

## Test design notes
<decision tables, boundary tables, state diagrams (as lists or tables)>

## Summary
| ID | Title | Type | Technique | Priority | Automate |
|---|---|---|---|---|---|
| TC_LOGIN_001 | Verify that user can log in with valid credentials | Positive | UC | High | Yes |

## Test cases

### TC_LOGIN_001: Verify that user can log in with valid credentials
- **Type / Technique / Priority:** Positive / UC / High
- **Preconditions (Arrange):** User is logged out; Login modal is open
- **Test data:** username = `fady123`, password = `123`
- **Steps (Act):**
  1. Enter username in **Username**
  2. Enter password in **Password**
  3. Click **Log in**
- **Expected result (Assert):** Login modal closes; navbar shows `Welcome fady123`
- **Automation candidate:** Yes

### TC_LOGIN_005: Verify that login is rejected with invalid credentials
- **Type / Technique / Priority:** Negative / DT / High
- **Preconditions (Arrange):** User is logged out; Login modal is open
- **Test data:**
  | username | password | expected alert |
  |---|---|---|
  | fady123 | wrong | Wrong password. |
  | unknown_user_x | 123 | User does not exist. |
- **Steps (Act):** 1. Enter username 2. Enter password 3. Click **Log in**
- **Expected result (Assert):** Alert shows the expected message for the row; user stays logged out
- **Automation candidate:** Yes

## Traceability
| Requirement / rule | Test cases |
|---|---|
| R1 Valid users can log in | TC_LOGIN_001 |
```

If the user asks for another format (CSV or Excel for TestRail/Jira/Xray, or
Gherkin `Given/When/Then`), produce that instead with the same fields. In
Gherkin, Given = Arrange, When = Act, Then = Assert.

## 5. Self-check before you deliver

- Every business rule and acceptance criterion appears in the Traceability table.
- Each input has at least one valid case, one invalid case, and boundary cases
  where a limit exists.
- Expected results are specific and observable.
- No duplicate cases, and no grouped data rows with different expected results.
- Every case can run alone, in any order, at the same time as the others.
- Assumptions are listed and nothing is silently invented.

## 6. Hand off

End by stating the counts (total, by type, by priority, automation candidates)
and ask whether to automate the candidates. If the user says yes, use the
`automate-test-case` skill, and afterwards have the `automate-test-reviewer` agent
review the generated tests.
