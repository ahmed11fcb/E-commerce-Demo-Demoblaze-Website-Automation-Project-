# Test Cases: Log in / Log out

**Source:** Exploratory testing of https://www.demoblaze.com/ (sessions s02, s03, s07; see `exploration-report.md`)
**Date:** 2026-12-22

## Scope
In scope: Log in modal (`#logInModal`) opened from navbar **Log in** (`#login2`): **Username** (`#loginusername`), **Password** (`#loginpassword`), buttons **Log in**, **Close**, `×`; welcome text `#nameofuser`; **Log out** (`#logout2`); session persistence on reload.
Out of scope: Password reset (no UI), session expiry timing (not observable in a short session), account lockout (would require brute-force attempts, forbidden).

## Assumptions & open questions
- Known accounts: `fady123` / `123` (valid, read-only use), `ahmed123` (exists, password unknown).
- [QUESTION] Should pressing Enter in the Password field submit the form? Observed: nothing happens (BUG_DEMOBLAZE_013, Low).
- [QUESTION] Should leading/trailing spaces in Username be trimmed? Observed: ` fady123 ` returns `User does not exist.` (related to BUG_DEMOBLAZE_008).
- Decided on 2026-12-24: the Log in modal must be empty when it is reopened. Observed: username and password are kept (BUG_DEMOBLAZE_020).
- [QUESTION] Should a user whose login is no longer valid be told only once? Observed: the bad `tokenp_` cookie stays, so the alert comes back on every page until the next login.
- [QUESTION] Which text should a damaged login show? Observed: `Bad parameter, token malformed.`
- [QUESTION] Should a guest cart be merged into the user cart after login? Observed: not merged (see cart.md).

## Test design notes
Decision table (username × password), observed alerts:

| Rule | Username | Password | Result |
|---|---|---|---|
| R1 | existing | correct | logged in, `Welcome <user>` |
| R2 | existing | wrong | `Wrong password.` |
| R3 | not existing | any | `User does not exist.` |
| R4 | empty | empty | `Please fill out Username and Password.` |
| R5 | filled | empty | `Please fill out Username and Password.` |
| R6 | existing | correct with leading space (` 123`) | `Wrong password.` |

State transitions: Logged out --(valid login)--> Logged in --(reload)--> Logged in --(Log out)--> Logged out (URL `index.html`).

## Summary
| ID | Title | Type | Technique | Priority | Automate |
|---|---|---|---|---|---|
| TC_LOGIN_001 | Verify that user can log in with valid credentials | Positive | UC | High | Yes |
| TC_LOGIN_002 | Verify that login is rejected with invalid credentials | Negative | DT | High | Yes |
| TC_LOGIN_003 | Verify that login is rejected when a required field is empty | Negative | DT | High | Yes |
| TC_LOGIN_004 | Verify that the password is case and whitespace sensitive | Negative | EG | Medium | Yes |
| TC_LOGIN_005 | Verify that leading and trailing spaces in username are handled on login | Negative | EG | Low | Yes |
| TC_LOGIN_006 | Verify that injection-like input is treated as plain text | Security | EG | Medium | Yes |
| TC_LOGIN_007 | Verify that the login session persists after page reload | Positive | ST | High | Yes |
| TC_LOGIN_008 | Verify that the login session persists when navigating to the cart page | Positive | ST | Medium | Yes |
| TC_LOGIN_009 | Verify that the password field is masked | Security | EG | Medium | Yes |
| TC_LOGIN_010 | Verify that pressing Enter in the password field submits the login | UI/UX | EG | Low | Yes |
| TC_LOGIN_011 | Verify that the Log in modal closes with Close and with the x icon | UI/UX | ST | Low | Yes |
| TC_LOGIN_012 | Verify that the Log in modal shows the expected fields and buttons | UI/UX | EP | Low | Yes |
| TC_LOGOUT_001 | Verify that a logged-in user can log out | Positive | ST | High | Yes |
| TC_LOGOUT_002 | Verify that the user stays logged out after browser back and reload | Security | ST | Medium | Yes |
| TC_LOGIN_013 | Verify that a user can log in from the product page and the cart page | Integration/E2E | EP | High | Yes |
| TC_LOGIN_014 | Verify that login is rejected when the password differs only by letter case | Negative | EP | High | Yes |
| TC_LOGIN_015 | Verify that the Log in modal is empty when it is reopened | Security | ST | Low | Yes |
| TC_LOGIN_016 | Verify that a user whose saved login is invalid can log in again | Negative | ST | Medium | Yes |
| TC_LOGIN_017 | Verify that a user whose login has expired is asked to log in again | Negative | ST | Medium | Yes |

## Test cases

### TC_LOGIN_001: Verify that user can log in with valid credentials
- **Type / Technique / Priority:** Positive / UC (R1) / High
- **Preconditions (Arrange):** Fresh session on home page; user logged out; Log in modal is open
- **Test data:** username = `fady123`, password = `123`
- **Steps (Act):**
  1. Enter username in **Username** (`#loginusername`)
  2. Enter password in **Password** (`#loginpassword`)
  3. Click **Log in**
- **Expected result (Assert):** Log in modal closes; `#nameofuser` shows exactly `Welcome fady123`; **Log out** visible; **Log in** and **Sign up** hidden
- **Automation candidate:** Yes

### TC_LOGIN_002: Verify that login is rejected with invalid credentials
- **Type / Technique / Priority:** Negative / DT (R2, R3) / High
- **Preconditions (Arrange):** Fresh session; user logged out; Log in modal is open
- **Test data:**
  | username | password | expected alert |
  |---|---|---|
  | fady123 | wrong | Wrong password. |
  | ahmed123 | 123 | Wrong password. |
  | qa_nouser_<unique suffix> | 123 | User does not exist. |
- **Steps (Act):** 1. Enter username 2. Enter password 3. Click **Log in**
- **Expected result (Assert):** Alert text equals the row's expected alert; modal stays open; navbar still shows **Log in**
- **Automation candidate:** Yes

### TC_LOGIN_003: Verify that login is rejected when a required field is empty
- **Type / Technique / Priority:** Negative / DT (R4, R5) / High
- **Preconditions (Arrange):** Fresh session; user logged out; Log in modal is open
- **Test data:**
  | username | password |
  |---|---|
  | (empty) | (empty) |
  | fady123 | (empty) |
  | (empty) | 123 |
- **Steps (Act):** 1. Enter username (if any) 2. Enter password (if any) 3. Click **Log in**
- **Expected result (Assert):** Alert text is exactly `Please fill out Username and Password.`; user stays logged out
- **Automation candidate:** Yes
- **Note:** row 3 (empty username, filled password) was not run during exploration; [ASSUMPTION] same message as rows 1–2 (same client-side check seen on Sign up).

### TC_LOGIN_004: Verify that the password is case and whitespace sensitive
- **Type / Technique / Priority:** Negative / EG (R6) / Medium
- **Preconditions (Arrange):** Fresh session; user logged out; Log in modal is open
- **Test data:**
  | username | password |
  |---|---|
  | fady123 | ` 123` (leading space) |
  | fady123 | `123 ` (trailing space) |
- **Steps (Act):** 1. Enter username 2. Enter password 3. Click **Log in**
- **Expected result (Assert):** Alert `Wrong password.`; user stays logged out
- **Automation candidate:** Yes
- **Note:** trailing-space row not run during exploration; [ASSUMPTION] same result as leading space.

### TC_LOGIN_005: Verify that leading and trailing spaces in username are handled on login
- **Type / Technique / Priority:** Negative / EG / Low
- **Preconditions (Arrange):** Fresh session; user logged out; Log in modal is open
- **Test data:** username = ` fady123 `, password = `123`
- **Steps (Act):** 1. Enter username 2. Enter password 3. Click **Log in**
- **Expected result (Assert):** Observed: alert `User does not exist.` (username is not trimmed). [QUESTION] If trimming is required, expected is `Welcome fady123`. Related to BUG_DEMOBLAZE_008
- **Automation candidate:** Yes

### TC_LOGIN_006: Verify that injection-like input is treated as plain text
- **Type / Technique / Priority:** Security / EG / Medium
- **Preconditions (Arrange):** Fresh session; user logged out; Log in modal is open
- **Test data:** username = `fady123`, password = `' OR '1'='1`
- **Steps (Act):** 1. Enter username 2. Enter password 3. Click **Log in**
- **Expected result (Assert):** Alert `Wrong password.`; user is not logged in (no `Welcome` text)
- **Automation candidate:** Yes
- **Note:** during exploration the username `' OR '1'='1` returned `Wrong password.`, which only means that someone has registered that username; it is not a bypass.

### TC_LOGIN_007: Verify that the login session persists after page reload
- **Type / Technique / Priority:** Positive / ST / High
- **Preconditions (Arrange):** Fresh session; logged in as `fady123` / `123` (navbar shows `Welcome fady123`)
- **Test data:** none
- **Steps (Act):** 1. Reload the page
- **Expected result (Assert):** Navbar still shows `Welcome fady123` and **Log out**
- **Automation candidate:** Yes

### TC_LOGIN_008: Verify that the login session persists when navigating to the cart page
- **Type / Technique / Priority:** Positive / ST / Medium
- **Preconditions (Arrange):** Fresh session; logged in as `fady123` / `123`
- **Test data:** none
- **Steps (Act):** 1. Click **Cart** (`#cartur`)
- **Expected result (Assert):** URL is `https://www.demoblaze.com/cart.html`; navbar shows `Welcome fady123`
- **Automation candidate:** Yes

### TC_LOGIN_009: Verify that the password field is masked
- **Type / Technique / Priority:** Security / EG / Medium
- **Preconditions (Arrange):** Fresh session; Log in modal is open
- **Test data:** password = `123`
- **Steps (Act):** 1. Enter password in **Password**
- **Expected result (Assert):** `#loginpassword` has `type="password"`
- **Automation candidate:** Yes

### TC_LOGIN_010: Verify that pressing Enter in the password field submits the login
- **Type / Technique / Priority:** UI/UX / EG / Low
- **Preconditions (Arrange):** Fresh session; user logged out; Log in modal is open
- **Test data:** username = `fady123`, password = `123`
- **Steps (Act):** 1. Enter username 2. Enter password 3. Press **Enter** in **Password**
- **Expected result (Assert):** [ASSUMPTION] User is logged in (`Welcome fady123`). **Actual (observed):** nothing happens, modal stays open. See BUG_DEMOBLAZE_013
- **Automation candidate:** Yes (expected to fail until fixed)

### TC_LOGIN_011: Verify that the Log in modal closes with Close and with the x icon
- **Type / Technique / Priority:** UI/UX / ST / Low
- **Preconditions (Arrange):** Fresh session; Log in modal is open
- **Test data:**
  | close control |
  |---|
  | **Close** button |
  | `×` icon (`#logInModal .close`) |
- **Steps (Act):** 1. Click the close control for the row
- **Expected result (Assert):** Log in modal is hidden; user is still logged out; no alert shown
- **Automation candidate:** Yes

### TC_LOGIN_012: Verify that the Log in modal shows the expected fields and buttons
- **Type / Technique / Priority:** UI/UX / EP / Low
- **Preconditions (Arrange):** Fresh session on home page; user logged out
- **Test data:** none
- **Steps (Act):** 1. Click **Log in** in the navbar
- **Expected result (Assert):** Modal title `Log in`; labels `Username:` and `Password:`; inputs `#loginusername` and `#loginpassword` are empty; buttons **Close** and **Log in** visible
- **Automation candidate:** Yes

### TC_LOGOUT_001: Verify that a logged-in user can log out
- **Type / Technique / Priority:** Positive / ST / High
- **Preconditions (Arrange):** Fresh session; logged in as `fady123` / `123`
- **Test data:** none
- **Steps (Act):** 1. Click **Log out** (`#logout2`)
- **Expected result (Assert):** URL becomes `https://www.demoblaze.com/index.html`; navbar shows **Log in** and **Sign up**; `Welcome fady123` and **Log out** are not visible
- **Automation candidate:** Yes

### TC_LOGOUT_002: Verify that the user stays logged out after browser back and reload
- **Type / Technique / Priority:** Security / ST / Medium
- **Preconditions (Arrange):** Fresh session; logged in as `fady123`; navigated to **Cart**; then clicked **Log out**
- **Test data:** none
- **Steps (Act):** 1. Click browser **Back** 2. Reload the page
- **Expected result (Assert):** Cart page is shown with navbar **Log in** / **Sign up**; no `Welcome fady123`
- **Automation candidate:** Yes

### TC_LOGIN_013: Verify that a user can log in from the product page and the cart page
- **Type / Technique / Priority:** Integration/E2E / EP / High
- **Preconditions (Arrange):** Fresh session; home page opened once, then the start page; user logged out
- **Test data:** username = `fady123`, password = `123` (read-only use);
  | start page |
  | --- |
  | `prod.html?idp_=5` |
  | `cart.html` |
- **Steps (Act):** 1. Click **Log in** 2. Enter username and password 3. Click **Log in**
- **Expected result (Assert):** Navbar shows `Welcome fady123` and **Log out**; **Log in** is hidden; the URL is still the start page
- **Automation candidate:** Yes
- **Note:** these pages have their own copy of the modal and of `logIn()`.

### TC_LOGIN_014: Verify that login is rejected when the password differs only by letter case
- **Type / Technique / Priority:** Negative / EP / High
- **Preconditions (Arrange):** Fresh session; user `qa_login_<unique suffix>` / `Qa12345` created in this test; logged out; Log in modal is open
- **Test data:** 
  | password |
  | --- |
  | `qa12345` |
  | `QA12345` |
- **Steps (Act):** 1. Enter the username 2. Enter the password 3. Click **Log in**
- **Expected result (Assert):** Alert `Wrong password.`; no welcome text
- **Automation candidate:** Yes

### TC_LOGIN_015: Verify that the Log in modal is empty when it is reopened
- **Type / Technique / Priority:** Security / ST / Low
- **Preconditions (Arrange):** Fresh session; Log in modal is open
- **Test data:** username = `qa_x`, password = `Secret123`
- **Steps (Act):** 1. Enter username and password 2. Click **Close** 3. Click **Log in** in the navbar again
- **Expected result (Assert):** **Username** and **Password** are both empty
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_020 is fixed)
- **Note:** expected behaviour decided on 2026-12-24.

### TC_LOGIN_016: Verify that a user whose saved login is invalid can log in again
- **Type / Technique / Priority:** Negative / ST / Medium
- **Preconditions (Arrange):** Home page opened; cookie `tokenp_` = `cWFfY292X2ludmFsaWQ`, which the server does not accept; page opened again
- **Test data:** username = `fady123`, password = `123` (read-only use)
- **Steps (Act):** 1. Accept the alert 2. Click **Log in**, enter username and password, click **Log in**
- **Expected result (Assert):** Navbar shows `Welcome fady123` and **Log out**
- **Automation candidate:** Yes

### TC_LOGIN_017: Verify that a user whose login has expired is asked to log in again
- **Type / Technique / Priority:** Negative / ST / Medium
- **Preconditions (Arrange):** Home page opened; a `tokenp_` cookie is set; the reply of `/check` is replaced with `{"errorMessage":"Token has expired"}`
- **Test data:** none
- **Steps (Act):** 1. Open the home page
- **Expected result (Assert):** Alert `Your token has expired, please login again.`; **Log in** is visible; no welcome text
- **Automation candidate:** Yes
- **Note:** the server reply is simulated because a real login does not expire during a test; this checks the page, not the server.

## Traceability
| Requirement / rule | Test cases |
|---|---|
| R1 Valid credentials log the user in | TC_LOGIN_001 |
| R2/R3 Wrong password / unknown user rejected | TC_LOGIN_002, TC_LOGIN_004, TC_LOGIN_005 |
| R4/R5 Both fields required | TC_LOGIN_003 |
| Security of credentials | TC_LOGIN_006, TC_LOGIN_009, TC_LOGOUT_002 |
| Session persistence | TC_LOGIN_007, TC_LOGIN_008 |
| Logout | TC_LOGOUT_001, TC_LOGOUT_002 |
| Modal UI | TC_LOGIN_010, TC_LOGIN_011, TC_LOGIN_012 |
| Log in works from every page | TC_LOGIN_013 |
| Password letter case matters | TC_LOGIN_014 |
| Modal state after closing | TC_LOGIN_015 |
| Login that is no longer valid | TC_LOGIN_016, TC_LOGIN_017 |
