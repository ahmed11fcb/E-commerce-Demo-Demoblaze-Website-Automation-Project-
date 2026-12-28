# Test Cases: Contact

**Source:** Exploratory testing of https://www.demoblaze.com/ (sessions s01, s05)
**Date:** 2026-12-22

## Scope
In scope: **Contact** navbar link, the `New message` modal (`#exampleModal`) with **Contact Email** (`#recipient-email`), **Contact Name** (`#recipient-name`), **Message** (`#message-text`, textarea), buttons **Close**, `×`, **Send message**; alert `Thanks for the message!!`.
Out of scope: Whether the message arrives in an inbox (no access). Whether the site sends it to the server is in scope (TC_CONTACT_008).

## Assumptions & open questions
- Observed: any input (even all empty) results in alert `Thanks for the message!!` and the modal closes; reopening shows empty fields.
- [QUESTION] Which fields are required, and must the email be a valid address? Observed: no validation (BUG_DEMOBLAZE_009).
- [ASSUMPTION] Expected validation messages are unknown; the negative cases assert "no `Thanks for the message!!` alert and modal stays open" until the product owner defines the text.
- Accessibility: the label `Contact Email:` has `for="recipient-name"`, so `#recipient-email` has no label and two labels point to `#recipient-name` (BUG_DEMOBLAZE_012).

## Test design notes
EP for email: valid (`qa.explore+<suffix>@example.com`), invalid format (`not-an-email`), empty. EP for name/message: filled, empty, special/Unicode.

## Summary
| ID | Title | Type | Technique | Priority | Automate |
|---|---|---|---|---|---|
| TC_CONTACT_001 | Verify that a message with all fields filled is sent | Positive | UC | High | Yes |
| TC_CONTACT_002 | Verify that the form is cleared after sending | Positive | ST | Low | Yes |
| TC_CONTACT_003 | Verify that sending with all fields empty is rejected | Negative | EP | Medium | Yes |
| TC_CONTACT_004 | Verify that an invalid email format is rejected | Negative | EP | Medium | Yes |
| TC_CONTACT_005 | Verify that special characters and Unicode are accepted in name and message | Positive | EG | Low | Yes |
| TC_CONTACT_006 | Verify that the Contact modal closes without sending | UI/UX | ST | Low | Yes |
| TC_CONTACT_007 | Verify that the Contact modal shows the expected labelled fields | UI/UX | EP | Low | Yes |
| TC_CONTACT_008 | Verify that Send message sends the message to the server | Integration/E2E | UC | Medium | Yes |

## Test cases

### TC_CONTACT_001: Verify that a message with all fields filled is sent
- **Type / Technique / Priority:** Positive / UC / High
- **Preconditions (Arrange):** Fresh session on home page; Contact modal open
- **Test data:** Contact Email = `qa.explore+<unique suffix>@example.com`, Contact Name = `QA Explore`, Message = `qa_explore test message <unique suffix>`
- **Steps (Act):** 1. Enter Contact Email 2. Enter Contact Name 3. Enter Message 4. Click **Send message**
- **Expected result (Assert):** Native alert text is exactly `Thanks for the message!!`; after accepting it the modal is hidden
- **Automation candidate:** Yes

### TC_CONTACT_002: Verify that the form is cleared after sending
- **Type / Technique / Priority:** Positive / ST / Low
- **Preconditions (Arrange):** Fresh session; a message was sent in this test (alert `Thanks for the message!!` accepted)
- **Test data:** none
- **Steps (Act):** 1. Click **Contact** again
- **Expected result (Assert):** `#recipient-email`, `#recipient-name` and `#message-text` are empty
- **Automation candidate:** Yes

### TC_CONTACT_003: Verify that sending with all fields empty is rejected
- **Type / Technique / Priority:** Negative / EP / Medium
- **Preconditions (Arrange):** Fresh session; Contact modal open
- **Test data:** all fields empty
- **Steps (Act):** 1. Click **Send message**
- **Expected result (Assert):** [ASSUMPTION] A validation message; no `Thanks for the message!!`; modal stays open. **Actual (observed):** alert `Thanks for the message!!` and modal closes. See BUG_DEMOBLAZE_009
- **Automation candidate:** Yes (expected to fail until fixed)

### TC_CONTACT_004: Verify that an invalid email format is rejected
- **Type / Technique / Priority:** Negative / EP / Medium
- **Preconditions (Arrange):** Fresh session; Contact modal open
- **Test data:**
  | Contact Email |
  |---|
  | not-an-email |
  | qa@ |
- **Steps (Act):** 1. Enter Contact Email from the row 2. Enter Contact Name `QA Explore` 3. Enter Message `hello` 4. Click **Send message**
- **Expected result (Assert):** [ASSUMPTION] An email format validation message; no success alert. **Actual (observed for `not-an-email`):** `Thanks for the message!!`. See BUG_DEMOBLAZE_009
- **Automation candidate:** Yes (expected to fail until fixed)

### TC_CONTACT_005: Verify that special characters and Unicode are accepted in name and message
- **Type / Technique / Priority:** Positive / EG / Low
- **Preconditions (Arrange):** Fresh session; Contact modal open
- **Test data:** Contact Email = `qa.explore+<unique suffix>@example.com`, Contact Name = `QA <b>Explore</b> é漢`, Message = `Ünïcødé ' " <i>test</i>`
- **Steps (Act):** 1. Fill the three fields 2. Click **Send message**
- **Expected result (Assert):** Alert `Thanks for the message!!`; no page error in the console
- **Automation candidate:** Yes

### TC_CONTACT_006: Verify that the Contact modal closes without sending
- **Type / Technique / Priority:** UI/UX / ST / Low
- **Preconditions (Arrange):** Fresh session; Contact modal open with Message `draft`
- **Test data:**
  | close control |
  |---|
  | **Close** button |
  | `×` icon (`#exampleModal .close`) |
- **Steps (Act):** 1. Click the close control for the row
- **Expected result (Assert):** Modal is hidden; no alert is shown
- **Automation candidate:** Yes

### TC_CONTACT_007: Verify that the Contact modal shows the expected labelled fields
- **Type / Technique / Priority:** UI/UX / EP / Low
- **Preconditions (Arrange):** Fresh session on home page
- **Test data:** none
- **Steps (Act):** 1. Click **Contact**
- **Expected result (Assert):** Modal title `New message`; labels `Contact Email:`, `Contact Name:`, `Message:`; each label is associated with its own input (`Contact Email:` → `#recipient-email`, i.e. the label has `for="recipient-email"`). **Actual (observed):** the `Contact Email:` label has `for="recipient-name"`. See BUG_DEMOBLAZE_012
- **Automation candidate:** Yes

### TC_CONTACT_008: Verify that Send message sends the message to the server
- **Type / Technique / Priority:** Integration/E2E / UC / Medium
- **Preconditions (Arrange):** Fresh session on the home page; **Contact** modal open; network traffic recorded
- **Test data:** Contact Email = `qa.explore+<unique suffix>@example.com`, Contact Name = `QA Explore`, Message = `qa_explore_<unique suffix>`
- **Steps (Act):** 1. Fill in the three fields 2. Click **Send message** 3. Accept the alert
- **Expected result (Assert):** A request that contains the message is sent and answered with a 2xx status
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_021 is fixed)

## Traceability
| Requirement / rule | Test cases |
|---|---|
| Visitor can send a message | TC_CONTACT_001, TC_CONTACT_005 |
| Form reset after send | TC_CONTACT_002 |
| Input validation | TC_CONTACT_003, TC_CONTACT_004 |
| Modal UI and accessibility | TC_CONTACT_006, TC_CONTACT_007 |
| The message leaves the browser | TC_CONTACT_008 |
