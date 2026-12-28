# Test Cases: Add to cart

**Source:** Exploratory testing of https://www.demoblaze.com/ (sessions s04, s05, s06, s07)
**Date:** 2026-12-22

## Scope
In scope: **Add to cart** button on the product page (`a:has-text('Add to cart')`), the native alert `Product added`, the resulting rows on `cart.html`, adding as guest and as logged-in user, repeat adds.
Out of scope: Cart delete and total (cart.md), checkout (place-order.md).

## Assumptions & open questions
- The cart is stored server-side per browser cookie (guest) or per user (logged in). A fresh browser session starts with an empty guest cart, so guest cases are parallel-safe.
- Logged-in cart cases must NOT use the shared `fady123` account (its cart is shared by every parallel test). Use a user created in the test: `qa_cart_<unique suffix>` / `Qa12345`.
- [QUESTION] Repeated adds create a new row each time; there is no quantity column. Is that the intended design?
- [QUESTION] Should a guest cart be merged into the user's cart after login? Observed: not merged; guest cart reappears after logout.
- A guest cart is private only after the home page has been opened, because only `index.js` creates the `user` cookie (BUG_DEMOBLAZE_016). Every other guest case here needs the home page opened first; the automated tests do this in `Base.SetUp()`.
- Decided on 2026-12-24: guests and logged-in users must see the same alert, `Product added`. Observed for logged-in users: `Product added.` (BUG_DEMOBLAZE_019).

## Test design notes
State transitions: Cart empty --add P--> 1 row --add P again--> 2 rows of P --add Q--> 3 rows.

## Summary
| ID | Title | Type | Technique | Priority | Automate |
|---|---|---|---|---|---|
| TC_ADD_001 | Verify that a guest can add a product to the cart | Positive | UC | High | Yes |
| TC_ADD_002 | Verify that adding a product shows the Product added alert | UI/UX | EP | High | Yes |
| TC_ADD_003 | Verify that adding the same product twice creates two cart rows | Positive | ST | Medium | Yes |
| TC_ADD_004 | Verify that products from different categories can be added together | Positive | EP | Medium | Yes |
| TC_ADD_005 | Verify that a logged-in user can add a product to their cart | Positive | UC | High | Yes |
| TC_ADD_006 | Verify that the cart row shows the same name and price as the product page | Positive | EP | High | Yes |
| TC_ADD_007 | Verify that the guest cart is kept separate from the user cart | Integration/E2E | ST | Medium | Yes |
| TC_ADD_008 | Verify that a guest who enters on a product or cart link gets their own cart | Security | ST | High | Yes |
| TC_ADD_009 | Verify that a logged-in user sees the product added alert | UI/UX | EP | Low | Yes |
| TC_ADD_010 | Verify that a guest who opens the cart link directly loads their own cart | Security | ST | High | Yes |

## Test cases

### TC_ADD_001: Verify that a guest can add a product to the cart
- **Type / Technique / Priority:** Positive / UC / High
- **Preconditions (Arrange):** Fresh session; user logged out; cart empty; product page `prod.html?idp_=3` (Nexus 6) open
- **Test data:** product = `Nexus 6`, price = `650`
- **Steps (Act):**
  1. Click **Add to cart**
  2. Accept the alert
  3. Click **Cart**
- **Expected result (Assert):** Cart table has exactly 1 row: title `Nexus 6`, price `650`; Total (`#totalp`) is `650`
- **Automation candidate:** Yes

### TC_ADD_002: Verify that adding a product shows the Product added alert
- **Type / Technique / Priority:** UI/UX / EP / High
- **Preconditions (Arrange):** Fresh session; product page `prod.html?idp_=1` open
- **Test data:** product = `Samsung galaxy s6`
- **Steps (Act):** 1. Click **Add to cart**
- **Expected result (Assert):** A native alert appears with text exactly `Product added`; URL stays `prod.html?idp_=1`
- **Automation candidate:** Yes

### TC_ADD_003: Verify that adding the same product twice creates two cart rows
- **Type / Technique / Priority:** Positive / ST / Medium
- **Preconditions (Arrange):** Fresh session; cart empty; product page `prod.html?idp_=1` open
- **Test data:** product = `Samsung galaxy s6`, price = `360`
- **Steps (Act):**
  1. Click **Add to cart**, wait for and accept `Product added`
  2. Click **Add to cart** again, accept `Product added`
  3. Open **Cart**
- **Expected result (Assert):** 2 rows titled `Samsung galaxy s6`, each `360`; Total `720`
- **Automation candidate:** Yes

### TC_ADD_004: Verify that products from different categories can be added together
- **Type / Technique / Priority:** Positive / EP / Medium
- **Preconditions (Arrange):** Fresh session; cart empty
- **Test data:**
  | product | id | price |
  |---|---|---|
  | Samsung galaxy s6 (phone) | 1 | 360 |
  | MacBook air (laptop) | 11 | 700 |
  | ASUS Full HD (monitor) | 14 | 230 |
- **Steps (Act):** 1. For each row open `prod.html?idp_=<id>`, click **Add to cart**, accept the alert 2. Open **Cart**
- **Expected result (Assert):** 3 rows with the three titles and prices; Total `1290`
- **Automation candidate:** Yes

### TC_ADD_005: Verify that a logged-in user can add a product to their cart
- **Type / Technique / Priority:** Positive / UC / High
- **Preconditions (Arrange):** Fresh session; user `qa_cart_<unique suffix>` / `Qa12345` signed up and logged in within this test (navbar `Welcome qa_cart_<unique suffix>`); product page `prod.html?idp_=2` open
- **Test data:** product = `Nokia lumia 1520`, price = `820`
- **Steps (Act):** 1. Click **Add to cart** 2. Accept the alert 3. Click **Cart**
- **Expected result (Assert):** Cart shows 1 row `Nokia lumia 1520` / `820`; Total `820`; navbar still shows the welcome text
- **Automation candidate:** Yes

### TC_ADD_006: Verify that the cart row shows the same name and price as the product page
- **Type / Technique / Priority:** Positive / EP / High
- **Preconditions (Arrange):** Fresh session; cart empty
- **Test data:**
  | id | product | details price | cart price |
  |---|---|---|---|
  | 9 | Sony vaio i7 | $790 | 790 |
  | 15 | MacBook Pro | $1100 | 1100 |
- **Steps (Act):** 1. Open `prod.html?idp_=<id>` and read title and price 2. Click **Add to cart**, accept 3. Open **Cart**
- **Expected result (Assert):** Cart row title equals the details title; cart price equals the details price without `$`
- **Automation candidate:** Yes

### TC_ADD_007: Verify that the guest cart is kept separate from the user cart
- **Type / Technique / Priority:** Integration/E2E / ST / Medium
- **Preconditions (Arrange):** Fresh session; user `qa_cart_<unique suffix>` signed up in this test (cart empty), currently logged out; guest cart contains `Nexus 6`
- **Test data:** user = `qa_cart_<unique suffix>` / `Qa12345`
- **Steps (Act):** 1. Log in as the user 2. Open **Cart** 3. Log out 4. Open **Cart**
- **Expected result (Assert):** Step 2: cart is empty (guest item not merged). Step 4: guest cart again shows `Nexus 6` / `650`. [QUESTION] confirm that not merging is intended
- **Automation candidate:** Yes

### TC_ADD_008: Verify that a guest who enters on a product or cart link gets their own cart
- **Type / Technique / Priority:** Security / ST / High
- **Preconditions (Arrange):** New browser session; the home page has not been opened
- **Test data:** 
  | entry page |
  | --- |
  | `prod.html?idp_=13` |
  | `cart.html` |
- **Steps (Act):** 1. Open the entry page directly 2. Read the cookies of `www.demoblaze.com`
- **Expected result (Assert):** The session has its own non-empty `user` cookie, which is the id of the guest cart
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_016 is fixed)
- **Note:** without the cookie the guest uses one cart shared with every such visitor. Do not click **Add to cart** or **Delete** here: that would change the cart of real visitors.

### TC_ADD_009: Verify that a logged-in user sees the product added alert
- **Type / Technique / Priority:** UI/UX / EP / Low
- **Preconditions (Arrange):** User `qa_cart_<unique suffix>` / `Qa12345` created and logged in within this test; `prod.html?idp_=2` open
- **Test data:** product = `Nokia lumia 1520`
- **Steps (Act):** 1. Click **Add to cart**
- **Expected result (Assert):** Alert `Product added`, the same text guests see
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_019 is fixed)
- **Note:** expected behaviour decided on 2026-12-24.

### TC_ADD_010: Verify that a guest who opens the cart link directly loads their own cart
- **Type / Technique / Priority:** Security / ST / High
- **Preconditions (Arrange):** New browser session; the home page has not been opened
- **Test data:** entry page = `cart.html`
- **Steps (Act):** 1. Open the entry page directly 2. Read the `/viewcart` request
- **Expected result (Assert):** The request carries the guest's own non-empty `user` id, so no products of other visitors are loaded
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_016 is fixed)
- **Note:** TC_ADD_008 checks that the id exists; this case checks that the first cart shown uses it. Read-only: do not add or delete anything.

## Traceability
| Requirement / rule | Test cases |
|---|---|
| Products can be added as guest | TC_ADD_001, TC_ADD_002, TC_ADD_003, TC_ADD_004 |
| Products can be added as logged-in user | TC_ADD_005 |
| Cart data equals product data | TC_ADD_006 |
| Cart ownership (guest vs user) | TC_ADD_007 |
| Every guest has a private cart | TC_ADD_008 |
| Alert text for logged-in users | TC_ADD_009 |
| The first cart shown is the guest's own | TC_ADD_010 |
