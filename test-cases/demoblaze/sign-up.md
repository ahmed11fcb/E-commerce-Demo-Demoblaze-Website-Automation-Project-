# Test Cases: Sign up

**Source:** Exploratory testing of https://www.demoblaze.com/ (sessions s02, s02b; see `exploration-report.md`)
**Date:** 2026-12-22

## Scope
In scope: Sign up modal (`#signInModal`) opened from navbar link **Sign up** (`#signin2`): fields **Username** (`#sign-username`), **Password** (`#sign-password`), buttons **Sign up**, **Close**, `×`; native alert messages; account creation verified by logging in.
Out of scope: Email verification (none exists), password strength policy (none observed), account deletion (no UI).

## Assumptions & open questions
- [QUESTION] Should whitespace-only usernames/passwords be rejected? Observed: whitespace-only password is accepted (`Sign up successful.`) and a whitespace-only username returns `This user already exist.`, meaning one was created earlier. Linked to BUG_DEMOBLAZE_007.
- [QUESTION] Should leading/trailing spaces in Username be trimmed? Observed: ` qa_trim_X ` and `qa_trim_X` are two different accounts. Linked to BUG_DEMOBLAZE_008.
- [QUESTION] Is there a maximum username length? No `maxLength`; a 300-character username was accepted.
- [QUESTION] Are usernames meant to be case-sensitive? Observed: `FADY123` could be registered although `fady123` exists.
- [ASSUMPTION] Expected rejection message for whitespace-only input is `Please fill out Username and Password.` (the existing empty-field message).
- Decided on 2026-12-24: the Sign up modal must be empty when it is reopened. Observed: the values are kept (BUG_DEMOBLAZE_028).
- Observed: a successful sign up does NOT log the user in; the modal closes and navbar still shows **Log in** / **Sign up**.

## Test design notes
Decision table (observed):

| Rule | Username | Password | Result (alert) |
|---|---|---|---|
| R1 | new, unique | non-empty | `Sign up successful.` modal closes |
| R2 | existing (`fady123`) | non-empty | `This user already exist.` modal stays open |
| R3 | empty | empty | `Please fill out Username and Password.` |
| R4 | filled | empty | `Please fill out Username and Password.` |
| R5 | empty | filled | `Please fill out Username and Password.` |
| R6 | spaces only | spaces only | expected R3 message; actual `This user already exist.` (BUG_007) |

Boundaries: no maxLength attribute on either field; 1-char password (`p`) accepted; 300-char username accepted.
Unique data rule: every username created by a case uses the pattern `qa_su_<unique suffix>` (for example a timestamp + random number) so parallel runs never collide.

## Summary
| ID | Title | Type | Technique | Priority | Automate |
|---|---|---|---|---|---|
| TC_SIGNUP_001 | Verify that a guest can sign up with a new unique username and password | Positive | UC | High | Yes |
| TC_SIGNUP_002 | Verify that a newly signed-up user can log in with the same credentials | Integration/E2E | UC | High | Yes |
| TC_SIGNUP_003 | Verify that sign up is rejected when the username already exists | Negative | EP/DT | High | Yes |
| TC_SIGNUP_004 | Verify that sign up is rejected when a required field is empty | Negative | DT | High | Yes |
| TC_SIGNUP_005 | Verify that sign up is rejected when username and password contain only spaces | Negative | EG | Medium | Yes |
| TC_SIGNUP_006 | Verify that sign up is rejected when the password contains only spaces | Negative | EG | Medium | Yes |
| TC_SIGNUP_007 | Verify that leading and trailing spaces in username are trimmed on sign up | Negative | EG | Medium | Yes |
| TC_SIGNUP_008 | Verify that a username with special characters and Unicode is stored and displayed literally | Security | EG | Medium | Yes |
| TC_SIGNUP_009 | Verify that a 1-character password is accepted | Boundary | BVA | Low | Yes |
| TC_SIGNUP_010 | Verify that a very long username is handled | Boundary | BVA | Low | Yes |
| TC_SIGNUP_011 | Verify that sign up does not log the user in automatically | Positive | ST | Medium | Yes |
| TC_SIGNUP_012 | Verify that the Sign up modal shows the expected fields and buttons | UI/UX | EP | Low | Yes |
| TC_SIGNUP_013 | Verify that the password field is masked | Security | EG | Medium | Yes |
| TC_SIGNUP_014 | Verify that the Sign up modal closes with Close and with the x icon | UI/UX | ST | Low | Yes |
| TC_SIGNUP_015 | Verify that a username differing only by letter case from an existing one is handled | Negative | EG | Low | Yes |
| TC_SIGNUP_016 | Verify that a guest can sign up from the product page and the cart page | Integration/E2E | EP | High | Yes |

## Test cases

### TC_SIGNUP_001: Verify that a guest can sign up with a new unique username and password
- **Type / Technique / Priority:** Positive / UC / High
- **Preconditions (Arrange):** Fresh browser session on `https://www.demoblaze.com/`; user is logged out; Sign up modal is open (click **Sign up** `#signin2`)
- **Test data:** username = `qa_su_<unique suffix>`, password = `Qa12345`
- **Steps (Act):**
  1. Enter username in **Username** (`#sign-username`)
  2. Enter password in **Password** (`#sign-password`)
  3. Click **Sign up**
- **Expected result (Assert):** Native alert text is exactly `Sign up successful.`; after accepting it the Sign up modal is hidden
- **Automation candidate:** Yes

### TC_SIGNUP_002: Verify that a newly signed-up user can log in with the same credentials
- **Type / Technique / Priority:** Integration/E2E / UC / High
- **Preconditions (Arrange):** Fresh session; account `qa_su_<unique suffix>` / `Qa12345` created in this test via the Sign up modal (alert `Sign up successful.` accepted); Log in modal is open
- **Test data:** username = `qa_su_<unique suffix>`, password = `Qa12345`
- **Steps (Act):**
  1. Enter username in **Username** (`#loginusername`)
  2. Enter password in **Password** (`#loginpassword`)
  3. Click **Log in**
- **Expected result (Assert):** Navbar shows `Welcome qa_su_<unique suffix>` (`#nameofuser`); **Log out** (`#logout2`) is visible; **Log in** and **Sign up** are hidden
- **Automation candidate:** Yes

### TC_SIGNUP_003: Verify that sign up is rejected when the username already exists
- **Type / Technique / Priority:** Negative / EP, DT (R2) / High
- **Preconditions (Arrange):** Fresh session; user logged out; Sign up modal is open
- **Test data:** username = `fady123` (existing, read-only), password = `AnyPass1`
- **Steps (Act):**
  1. Enter username in **Username**
  2. Enter password in **Password**
  3. Click **Sign up**
- **Expected result (Assert):** Alert text is exactly `This user already exist.`; Sign up modal stays open; logging in as `fady123` / `123` still works (password not overwritten)
- **Automation candidate:** Yes
- **Note:** message grammar reported as BUG_DEMOBLAZE_010 (Low); assert the current text until it is fixed.

### TC_SIGNUP_004: Verify that sign up is rejected when a required field is empty
- **Type / Technique / Priority:** Negative / DT (R3, R4, R5) / High
- **Preconditions (Arrange):** Fresh session; user logged out; Sign up modal is open
- **Test data:**
  | username | password | expected alert |
  |---|---|---|
  | (empty) | (empty) | Please fill out Username and Password. |
  | qa_su_<unique suffix> | (empty) | Please fill out Username and Password. |
  | (empty) | Qa12345 | Please fill out Username and Password. |
- **Steps (Act):** 1. Enter username (if any) 2. Enter password (if any) 3. Click **Sign up**
- **Expected result (Assert):** Alert text is exactly `Please fill out Username and Password.`; modal stays open; no account is created (row 2: logging in with that username returns `User does not exist.`)
- **Automation candidate:** Yes

### TC_SIGNUP_005: Verify that sign up is rejected when username and password contain only spaces
- **Type / Technique / Priority:** Negative / EG / Medium
- **Preconditions (Arrange):** Fresh session; user logged out; Sign up modal is open
- **Test data:** username = `   ` (3 spaces), password = `   ` (3 spaces)
- **Steps (Act):** 1. Enter username 2. Enter password 3. Click **Sign up**
- **Expected result (Assert):** [ASSUMPTION] Alert `Please fill out Username and Password.`; modal stays open. **Actual (observed):** `This user already exist.`, meaning a whitespace-only account was accepted earlier. See BUG_DEMOBLAZE_007
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_007 is fixed)

### TC_SIGNUP_006: Verify that sign up is rejected when the password contains only spaces
- **Type / Technique / Priority:** Negative / EG / Medium
- **Preconditions (Arrange):** Fresh session; user logged out; Sign up modal is open
- **Test data:** username = `qa_su_<unique suffix>`, password = `   ` (3 spaces)
- **Steps (Act):** 1. Enter username 2. Enter password 3. Click **Sign up**
- **Expected result (Assert):** [ASSUMPTION] Alert `Please fill out Username and Password.`; no account is created. **Actual (observed):** `Sign up successful.` See BUG_DEMOBLAZE_007
- **Automation candidate:** Yes (expected to fail until fixed)

### TC_SIGNUP_007: Verify that leading and trailing spaces in username are trimmed on sign up
- **Type / Technique / Priority:** Negative / EG / Medium
- **Preconditions (Arrange):** Fresh session; account `qa_su_<unique suffix>` / `Qa12345` created in this test; Sign up modal reopened
- **Test data:** username = ` qa_su_<same suffix> ` (leading and trailing space), password = `Other123`
- **Steps (Act):** 1. Enter username 2. Enter password 3. Click **Sign up**
- **Expected result (Assert):** [ASSUMPTION] Alert `This user already exist.` (value trimmed and recognised as the existing user). **Actual (observed):** `Sign up successful.` and a second look-alike account is created. See BUG_DEMOBLAZE_008
- **Automation candidate:** Yes (expected to fail until fixed)

### TC_SIGNUP_008: Verify that a username with special characters and Unicode is stored and displayed literally
- **Type / Technique / Priority:** Security / EG / Medium
- **Preconditions (Arrange):** Fresh session; user logged out; Sign up modal is open
- **Test data:** username = `qa_<b>x</b>'"é漢_<unique suffix>`, password = `p`
- **Steps (Act):**
  1. Sign up with the test data (accept `Sign up successful.`)
  2. Open **Log in**, enter the same username and password, click **Log in**
- **Expected result (Assert):** Sign up alert is `Sign up successful.`; navbar text is exactly `Welcome qa_<b>x</b>'"é漢_<unique suffix>` with the tags shown as plain text (no bold element rendered inside `#nameofuser`)
- **Automation candidate:** Yes

### TC_SIGNUP_009: Verify that a 1-character password is accepted
- **Type / Technique / Priority:** Boundary / BVA (min) / Low
- **Preconditions (Arrange):** Fresh session; user logged out; Sign up modal is open
- **Test data:** username = `qa_su_<unique suffix>`, password = `p`
- **Steps (Act):** 1. Enter username 2. Enter password 3. Click **Sign up**
- **Expected result (Assert):** Alert `Sign up successful.` (no minimum password length is enforced) [QUESTION] confirm this is the intended policy
- **Automation candidate:** Yes

### TC_SIGNUP_010: Verify that a very long username is handled
- **Type / Technique / Priority:** Boundary / BVA / Low
- **Preconditions (Arrange):** Fresh session; user logged out; Sign up modal is open
- **Test data:** username = `qa_su_<unique suffix>_` followed by 300 × `a`, password = `p`
- **Steps (Act):** 1. Enter username 2. Enter password 3. Click **Sign up**
- **Expected result (Assert):** Observed: alert `Sign up successful.`. [QUESTION] If a maximum length is defined, the expected result becomes a validation message and the field should have a `maxLength`
- **Automation candidate:** Yes

### TC_SIGNUP_011: Verify that sign up does not log the user in automatically
- **Type / Technique / Priority:** Positive / ST / Medium
- **Preconditions (Arrange):** Fresh session; user logged out; Sign up modal is open
- **Test data:** username = `qa_su_<unique suffix>`, password = `Qa12345`
- **Steps (Act):** 1. Sign up with the test data 2. Accept the alert
- **Expected result (Assert):** Navbar still shows **Log in** (`#login2`) and **Sign up** (`#signin2`); **Log out** and `Welcome` are not visible
- **Automation candidate:** Yes

### TC_SIGNUP_012: Verify that the Sign up modal shows the expected fields and buttons
- **Type / Technique / Priority:** UI/UX / EP / Low
- **Preconditions (Arrange):** Fresh session on home page; user logged out
- **Test data:** none
- **Steps (Act):** 1. Click **Sign up** in the navbar
- **Expected result (Assert):** Modal title `Sign up`; labels `Username:` and `Password:`; inputs `#sign-username` and `#sign-password` are empty and enabled; buttons **Close** and **Sign up** are visible
- **Automation candidate:** Yes

### TC_SIGNUP_013: Verify that the password field is masked
- **Type / Technique / Priority:** Security / EG / Medium
- **Preconditions (Arrange):** Fresh session; Sign up modal is open
- **Test data:** password = `Secret123`
- **Steps (Act):** 1. Enter password in **Password**
- **Expected result (Assert):** `#sign-password` has `type="password"`; the typed characters are not displayed in clear text
- **Automation candidate:** Yes

### TC_SIGNUP_014: Verify that the Sign up modal closes with Close and with the x icon
- **Type / Technique / Priority:** UI/UX / ST / Low
- **Preconditions (Arrange):** Fresh session; Sign up modal is open
- **Test data:**
  | close control |
  |---|
  | **Close** button |
  | `×` icon (`#signInModal .close`) |
- **Steps (Act):** 1. Click the close control for the row
- **Expected result (Assert):** Sign up modal is hidden; home page product list is visible; no alert is shown
- **Automation candidate:** Yes

### TC_SIGNUP_015: Verify that a username differing only by letter case from an existing one is handled
- **Type / Technique / Priority:** Negative / EG / Low
- **Preconditions (Arrange):** Fresh session; account `qa_su_<unique suffix>` (lower case) created in this test; Sign up modal reopened
- **Test data:** username = `QA_SU_<same suffix>`, password = `Qa12345`
- **Steps (Act):** 1. Enter username 2. Enter password 3. Click **Sign up**
- **Expected result (Assert):** Observed: `Sign up successful.` (usernames are case-sensitive). [QUESTION] If usernames must be case-insensitive, expected is `This user already exist.`
- **Automation candidate:** Yes

### TC_SIGNUP_016: Verify that a guest can sign up from the product page and the cart page
- **Type / Technique / Priority:** Integration/E2E / EP / High
- **Preconditions (Arrange):** Fresh session; home page opened once, then the start page; user logged out
- **Test data:** Username = `qa_su_<unique suffix>`, Password = `Qa12345`;
  | start page |
  | --- |
  | `prod.html?idp_=5` |
  | `cart.html` |
- **Steps (Act):** 1. Click **Sign up** 2. Enter Username and Password 3. Click **Sign up**
- **Expected result (Assert):** Alert `Sign up successful.`; the modal closes; the URL is still the start page
- **Automation candidate:** Yes
- **Note:** these pages have their own copy of the modal and of `register()`.

### TC_SIGNUP_017: Verify that the Sign up modal is empty when it is reopened
- **Type / Technique / Priority:** Security / ST / Low
- **Preconditions (Arrange):** Home page opened; Sign up modal open and filled in
- **Test data:** Username = `qa_x`, Password = `Secret123`
- **Steps (Act):** 1. Click **Close** 2. Click **Sign up** in the navbar
- **Expected result (Assert):** **Username** and **Password** are empty
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_028 is fixed)

## Traceability
| Requirement / rule | Test cases |
|---|---|
| R1 New unique user can register | TC_SIGNUP_001, TC_SIGNUP_002 |
| R2 Duplicate usernames are rejected | TC_SIGNUP_003, TC_SIGNUP_007, TC_SIGNUP_015 |
| R3-R5 Both fields are required | TC_SIGNUP_004 |
| R6 Whitespace-only input is not valid | TC_SIGNUP_005, TC_SIGNUP_006 |
| Input handling (special chars, length) | TC_SIGNUP_008, TC_SIGNUP_009, TC_SIGNUP_010 |
| State after sign up | TC_SIGNUP_011 |
| UI and security of the modal | TC_SIGNUP_012, TC_SIGNUP_013, TC_SIGNUP_014 |
| Sign up works from every page | TC_SIGNUP_016 |
| Modal state after closing | TC_SIGNUP_017 |
