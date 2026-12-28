# Test Cases: Place order

**Source:** Exploratory testing of https://www.demoblaze.com/ (sessions s04, s05, s07)
**Date:** 2026-12-22

## Scope
In scope: **Place Order** button on `cart.html`, the Place order modal (`#orderModal`) with `Total: <n>`, fields **Name** (`#name`), **Country** (`#country`), **City** (`#city`), **Credit card** (`#card`), **Month** (`#month`), **Year** (`#year`), buttons **Close** and **Purchase**; the confirmation dialog (SweetAlert, not a native alert) `Thank you for your purchase!` with `Id`, `Amount`, `Card Number`, `Name`, `Date` and **OK**; cart state after purchase.
Out of scope: Real payment processing (demo site, no gateway), order history (no UI), emails.

## Assumptions & open questions
- Open the home page first in every guest case. A session that starts on a product or cart link uses a cart shared with real visitors (BUG_DEMOBLAZE_016).
- Demo site: orders with fake data only. Card number `4111 1111 1111 1111` (test card).
- Observed required-field rule: only **Name** and **Credit card** are checked; message `Please fill out Name and Creditcard.`
- Observed: after **OK** the user is redirected to `https://www.demoblaze.com/index.html` and the cart is empty.
- Decided on 2026-12-24: the order form must be empty when it is reopened. Observed: the values are kept (BUG_DEMOBLAZE_028).
- [QUESTION] Are Country, City, Month, Year meant to be required? Observed: optional.
- [QUESTION] What card, month and year formats are valid? Observed: none validated (BUG_DEMOBLAZE_003).
- [ASSUMPTION] An order must not be placed with an empty cart (BUG_DEMOBLAZE_001) or with whitespace-only Name/Card (BUG_DEMOBLAZE_002).
- [ASSUMPTION] Confirmation `Date` must equal today's date in `D/M/YYYY`; observed one month behind (BUG_DEMOBLAZE_004).

## Test design notes
Decision table for the required-field check (observed):

| Rule | Name | Credit card | Result |
|---|---|---|---|
| R1 | filled | filled | confirmation `Thank you for your purchase!` |
| R2 | empty | empty | alert `Please fill out Name and Creditcard.` |
| R3 | filled | empty | alert `Please fill out Name and Creditcard.` |
| R4 | empty | filled | alert `Please fill out Name and Creditcard.` |
| R5 | spaces | spaces | expected R2; actual confirmation with blank Name/Card (BUG_002) |

EP for card: 16 digits (valid), short `4111` (invalid), letters (invalid). EP for month: 1–12 valid, 13 invalid; BVA 0, 1, 12, 13. Year: 4 digits valid, `abcd` invalid.
Cart state classes: non-empty (valid) vs empty (invalid).

## Summary
| ID | Title | Type | Technique | Priority | Automate |
|---|---|---|---|---|---|
| TC_ORDER_001 | Verify that a guest can place an order with all fields filled | Positive | UC | High | Yes |
| TC_ORDER_002 | Verify that the confirmation shows the order amount, card number and name entered | Positive | UC | High | Yes |
| TC_ORDER_003 | Verify that the cart is emptied and the user is redirected home after OK | Positive | ST | High | Yes |
| TC_ORDER_004 | Verify that the order modal total equals the cart total | Positive | EP | High | Yes |
| TC_ORDER_005 | Verify that purchase is rejected when a required field is empty | Negative | DT | High | Yes |
| TC_ORDER_006 | Verify that an order is placed with only Name and Credit card filled | Positive | DT | Medium | Yes |
| TC_ORDER_007 | Verify that purchase is rejected when Name and Credit card contain only spaces | Negative | EG | High | Yes |
| TC_ORDER_008 | Verify that purchase is rejected for an invalid card number | Negative | EP | High | Yes |
| TC_ORDER_009 | Verify that purchase is rejected for an invalid expiry month or year | Negative | BVA/EP | Medium | Yes |
| TC_ORDER_010 | Verify that an order cannot be placed with an empty cart | Negative | ST | High | Yes |
| TC_ORDER_011 | Verify that the confirmation date equals today's date | Positive | EG | Medium | Yes |
| TC_ORDER_012 | Verify that closing the order modal keeps the cart unchanged | Positive | ST | Medium | Yes |
| TC_ORDER_013 | Verify that a logged-in user can place an order | Integration/E2E | UC | High | Yes |
| TC_ORDER_014 | Verify that special characters in Name are displayed literally in the confirmation | Security | EG | Low | Yes |
| TC_ORDER_015 | Verify that the Place order modal shows the expected fields | UI/UX | EP | Low | Yes |
| TC_ORDER_016 | Verify that clicking OK immediately after the purchase returns the user to the home page | Negative | EG | Medium | Yes |
| TC_ORDER_017 | Verify that the Name field of the order form is labelled only Name | UI/UX | EG | Low | Yes |

## Test cases

### TC_ORDER_001: Verify that a guest can place an order with all fields filled
- **Type / Technique / Priority:** Positive / UC (R1) / High
- **Preconditions (Arrange):** Fresh session; guest cart contains `Sony vaio i7` (790); cart page open; Place order modal open (**Place Order**)
- **Test data:** Name = `QA Explore <unique suffix>`, Country = `Testland`, City = `Testcity`, Credit card = `4111 1111 1111 1111`, Month = `12`, Year = `2027`
- **Steps (Act):**
  1. Enter Name, Country, City, Credit card, Month, Year
  2. Click **Purchase**
- **Expected result (Assert):** Confirmation dialog shows heading `Thank you for your purchase!` and an **OK** button; no native alert
- **Automation candidate:** Yes

### TC_ORDER_002: Verify that the confirmation shows the order amount, card number and name entered
- **Type / Technique / Priority:** Positive / UC / High
- **Preconditions (Arrange):** Fresh session; guest cart contains `Sony vaio i7` (790); Place order modal open
- **Test data:** Name = `QA Explore <unique suffix>`, Credit card = `4111 1111 1111 1111`
- **Steps (Act):** 1. Enter Name and Credit card 2. Click **Purchase**
- **Expected result (Assert):** Confirmation text contains `Id: <number>`, `Amount: 790 USD`, `Card Number: 4111 1111 1111 1111`, `Name: QA Explore <unique suffix>`
- **Automation candidate:** Yes

### TC_ORDER_003: Verify that the cart is emptied and the user is redirected home after OK
- **Type / Technique / Priority:** Positive / ST / High
- **Preconditions (Arrange):** Fresh session; guest cart contains `Sony vaio i7`; an order was submitted in this test and the confirmation is shown
- **Test data:** none
- **Steps (Act):** 1. Click **OK** 2. Open **Cart**
- **Expected result (Assert):** After step 1 the URL is `https://www.demoblaze.com/index.html`; after step 2 the cart has no rows
- **Automation candidate:** Yes

### TC_ORDER_004: Verify that the order modal total equals the cart total
- **Type / Technique / Priority:** Positive / EP / High
- **Preconditions (Arrange):** Fresh session; guest cart contains `Nokia lumia 1520` (820) and `Samsung galaxy s6` (360); cart page open showing Total `1180`
- **Test data:** none
- **Steps (Act):** 1. Click **Place Order**
- **Expected result (Assert):** Modal shows `Total: 1180`, equal to `#totalp`
- **Automation candidate:** Yes

### TC_ORDER_005: Verify that purchase is rejected when a required field is empty
- **Type / Technique / Priority:** Negative / DT (R2, R3, R4) / High
- **Preconditions (Arrange):** Fresh session; guest cart contains `Nexus 6`; Place order modal open
- **Test data:**
  | Name | Credit card |
  |---|---|
  | (empty) | (empty) |
  | QA Explore | (empty) |
  | (empty) | 4111 1111 1111 1111 |
- **Steps (Act):** 1. Enter Name (if any) 2. Enter Credit card (if any) 3. Click **Purchase**
- **Expected result (Assert):** Native alert text is exactly `Please fill out Name and Creditcard.`; modal stays open; no confirmation dialog; cart still contains `Nexus 6`
- **Automation candidate:** Yes

### TC_ORDER_006: Verify that an order is placed with only Name and Credit card filled
- **Type / Technique / Priority:** Positive / DT / Medium
- **Preconditions (Arrange):** Fresh session; guest cart contains `Nexus 6` (650); Place order modal open
- **Test data:** Name = `QA Explore <unique suffix>`, Credit card = `4111 1111 1111 1111`; Country, City, Month, Year empty
- **Steps (Act):** 1. Enter Name and Credit card 2. Click **Purchase**
- **Expected result (Assert):** Confirmation `Thank you for your purchase!` with `Amount: 650 USD`. [QUESTION] if Country/City/Month/Year become required, this case becomes negative
- **Automation candidate:** Yes

### TC_ORDER_007: Verify that purchase is rejected when Name and Credit card contain only spaces
- **Type / Technique / Priority:** Negative / EG (R5) / High
- **Preconditions (Arrange):** Fresh session; guest cart contains `Nokia lumia 1520`; Place order modal open
- **Test data:** Name = `   `, Credit card = `   `
- **Steps (Act):** 1. Enter Name 2. Enter Credit card 3. Click **Purchase**
- **Expected result (Assert):** [ASSUMPTION] Alert `Please fill out Name and Creditcard.`; no order. **Actual (observed):** confirmation `Thank you for your purchase!` with blank `Card Number:` and `Name:`. See BUG_DEMOBLAZE_002
- **Automation candidate:** Yes (expected to fail until fixed)

### TC_ORDER_008: Verify that purchase is rejected for an invalid card number
- **Type / Technique / Priority:** Negative / EP / High
- **Preconditions (Arrange):** Fresh session; guest cart contains `Nexus 6`; Place order modal open
- **Test data:**
  | Credit card |
  |---|
  | 4111 |
  | abcd efgh ijkl mnop |
- **Steps (Act):** 1. Enter Name `QA Explore` 2. Enter Credit card from the row 3. Click **Purchase**
- **Expected result (Assert):** [ASSUMPTION] A card validation message; no order. **Actual (observed for `4111`):** order confirmed. See BUG_DEMOBLAZE_003
- **Automation candidate:** Yes (expected to fail until fixed)

### TC_ORDER_009: Verify that purchase is rejected for an invalid expiry month or year
- **Type / Technique / Priority:** Negative / BVA, EP / Medium
- **Preconditions (Arrange):** Fresh session; guest cart contains `Nexus 6`; Place order modal open
- **Test data:**
  | Month | Year |
  |---|---|
  | 13 | 2027 |
  | 0 | 2027 |
  | 12 | abcd |
  | 01 | 2000 |
- **Steps (Act):** 1. Enter Name `QA Explore` and Credit card `4111 1111 1111 1111` 2. Enter Month and Year from the row 3. Click **Purchase**
- **Expected result (Assert):** [ASSUMPTION] A month/year validation message; no order. **Actual (observed for 13 / abcd):** order confirmed. See BUG_DEMOBLAZE_003
- **Automation candidate:** Yes (expected to fail until fixed)

### TC_ORDER_010: Verify that an order cannot be placed with an empty cart
- **Type / Technique / Priority:** Negative / ST / High
- **Preconditions (Arrange):** Fresh session; cart empty; cart page open
- **Test data:** Name = `QA Explore`, Credit card = `4111 1111 1111 1111`
- **Steps (Act):** 1. Click **Place Order** 2. Enter Name and Credit card 3. Click **Purchase**
- **Expected result (Assert):** [ASSUMPTION] **Place Order** is disabled or a message says the cart is empty; no order. **Actual (observed):** modal shows `Total:` (blank) and the order is confirmed with `Amount: 0 USD`. See BUG_DEMOBLAZE_001
- **Automation candidate:** Yes (expected to fail until fixed)

### TC_ORDER_011: Verify that the confirmation date equals today's date
- **Type / Technique / Priority:** Positive / EG / Medium
- **Preconditions (Arrange):** Fresh session; guest cart contains `Nexus 6`; Place order modal open
- **Test data:** Name = `QA Explore`, Credit card = `4111 1111 1111 1111`; today's date (for example 22/12/2026)
- **Steps (Act):** 1. Enter Name and Credit card 2. Click **Purchase**
- **Expected result (Assert):** Confirmation shows `Date: <today D/M/YYYY>`, for example `Date: 22/12/2026`. **Actual (observed on 22/12/2026):** `Date: 22/11/2026`. See BUG_DEMOBLAZE_004
- **Automation candidate:** Yes (expected to fail until fixed)

### TC_ORDER_012: Verify that closing the order modal keeps the cart unchanged
- **Type / Technique / Priority:** Positive / ST / Medium
- **Preconditions (Arrange):** Fresh session; guest cart contains `Nexus 6` (650); Place order modal open
- **Test data:** Name = `QA X`;
  | close control |
  | --- |
  | **Close** button |
  | x icon (`#orderModal .close`) |
- **Steps (Act):** 1. Enter Name 2. Click the close control
- **Expected result (Assert):** Modal is hidden; no confirmation; cart still shows `Nexus 6` / `650`, Total `650`
- **Automation candidate:** Yes

### TC_ORDER_013: Verify that a logged-in user can place an order
- **Type / Technique / Priority:** Integration/E2E / UC / High
- **Preconditions (Arrange):** Fresh session; user `qa_order_<unique suffix>` / `Qa12345` signed up and logged in within this test; user cart contains `MacBook air` (700); Place order modal open
- **Test data:** Name = `QA Order <unique suffix>`, Credit card = `4111 1111 1111 1111`
- **Steps (Act):** 1. Enter Name and Credit card 2. Click **Purchase** 3. Click **OK** 4. Open **Cart**
- **Expected result (Assert):** Confirmation shows `Amount: 700 USD`; after OK the user is still logged in (`Welcome qa_order_<unique suffix>`) and the cart is empty
- **Automation candidate:** Yes
- **Note:** logged-in purchase was not executed during exploration ([ASSUMPTION] same as guest flow).

### TC_ORDER_014: Verify that special characters in Name are displayed literally in the confirmation
- **Type / Technique / Priority:** Security / EG / Low
- **Preconditions (Arrange):** Fresh session; guest cart contains `Nexus 6`; Place order modal open
- **Test data:** Name = `QA <b>Explore</b> é漢`, Credit card = `4111 1111 1111 1111`
- **Steps (Act):** 1. Enter Name and Credit card 2. Click **Purchase**
- **Expected result (Assert):** Confirmation shows `Name: QA <b>Explore</b> é漢` as plain text (no bold element rendered)
- **Automation candidate:** Yes
- **Note:** not executed during exploration.

### TC_ORDER_015: Verify that the Place order modal shows the expected fields
- **Type / Technique / Priority:** UI/UX / EP / Low
- **Preconditions (Arrange):** Fresh session; guest cart contains `Nexus 6`; cart page open
- **Test data:** none
- **Steps (Act):** 1. Click **Place Order**
- **Expected result (Assert):** Modal title `Place order`; text `Total: 650`; labels `Name:`, `Country:`, `City:`, `Credit card:`, `Month:`, `Year:` each with an empty input; buttons **Close** and **Purchase**. Note: the `Name` input is programmatically labelled `Total: 650` (BUG_DEMOBLAZE_012)
- **Automation candidate:** Yes

### TC_ORDER_016: Verify that clicking OK immediately after the purchase returns the user to the home page
- **Type / Technique / Priority:** Negative / EG / Medium
- **Preconditions (Arrange):** Fresh session; guest cart contains `Samsung galaxy s6`; Place order modal open with Name = `QA Explore` and Credit card = `4111 1111 1111 1111`
- **Test data:** none
- **Steps (Act):** 1. Click **Purchase** 2. Click **OK** as soon as it appears, without waiting for the animation
- **Expected result (Assert):** URL is `index.html`
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_018 is fixed)
- **Note:** emptying of the cart after an order is covered by TC_ORDER_003.

### TC_ORDER_017: Verify that the Name field of the order form is labelled only Name
- **Type / Technique / Priority:** UI/UX / EG / Low
- **Preconditions (Arrange):** Fresh session; guest cart contains `Nexus 6`
- **Test data:** none
- **Steps (Act):** 1. Click **Place Order** 2. Read the labels bound to `#name`
- **Expected result (Assert):** Exactly one label, `Name:`; the `Total:` text is not a label of `#name`
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_012 is fixed)

### TC_ORDER_018: Verify that the order form fits on a phone-size screen
- **Type / Technique / Priority:** UI/UX / EP / High
- **Preconditions (Arrange):** Viewport 390×844; home page opened first; guest cart contains `Nexus 6`; cart page opened
- **Test data:** none
- **Steps (Act):** 1. Click **Place Order**
- **Expected result (Assert):** Every text field and button of the form is inside the form and the screen, from the left edge to the right edge
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_024 is fixed)

### TC_ORDER_019: Verify that the order form is empty when it is reopened
- **Type / Technique / Priority:** Security / ST / Low
- **Preconditions (Arrange):** Home page opened first; guest cart contains `Nexus 6`; order form open and filled in
- **Test data:** Name = `QA Explore`, Country = `Egypt`, City = `Cairo`, Credit card = `4111 1111 1111 1111`, Month = `12`, Year = `2027`
- **Steps (Act):** 1. Click **Close** 2. Click **Place Order**
- **Expected result (Assert):** All six fields are empty
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_028 is fixed)

### TC_ORDER_020: Verify that the cart is emptied when the user clicks OK before the site has emptied it
- **Type / Technique / Priority:** Negative / ST / High
- **Preconditions (Arrange):** Home page opened first; guest cart contains `Sony vaio i7`; order form open with Name and Credit card filled in; slow connection: the `/deletecart` request leaves the browser 3 seconds late
- **Test data:** Name = `QA Explore`, Credit card = `4111 1111 1111 1111`
- **Steps (Act):** 1. Click **Purchase** 2. Click **OK** as soon as the confirmation is ready 3. Open the cart
- **Expected result (Assert):** The server has 0 items saved in the cart
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_029 is fixed)
- **Note:** TC_ORDER_003 waits until the cart has been emptied before clicking **OK**, so it does not cover this.

## Traceability
| Requirement / rule | Test cases |
|---|---|
| R1 Order with required fields succeeds | TC_ORDER_001, TC_ORDER_006, TC_ORDER_013 |
| Confirmation content | TC_ORDER_002, TC_ORDER_011, TC_ORDER_014 |
| Post-order state | TC_ORDER_003, TC_ORDER_013 |
| Total consistency cart vs order | TC_ORDER_004 |
| R2-R5 Required fields | TC_ORDER_005, TC_ORDER_007 |
| Card / expiry validation | TC_ORDER_008, TC_ORDER_009 |
| No order with empty cart | TC_ORDER_010 |
| Cancel | TC_ORDER_012 |
| UI | TC_ORDER_015 |
| OK works as soon as it is shown | TC_ORDER_016 |
| Field labels (accessibility) | TC_ORDER_017 |
| Order form on a phone-size screen | TC_ORDER_018 |
| Form state after closing | TC_ORDER_019 |
| Cart emptied on a slow connection | TC_ORDER_020 |
