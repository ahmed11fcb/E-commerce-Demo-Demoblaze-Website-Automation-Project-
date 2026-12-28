# Test Cases: Cart (view, delete, total)

**Source:** Exploratory testing of https://www.demoblaze.com/ (sessions s03, s04, s07, s08)
**Date:** 2026-12-22

## Scope
In scope: `cart.html`: table (`#tbodyid`, rows `tr.success`) with columns `Pic`, `Title`, `Price`, `x` (**Delete** link), **Total** (`#totalp`), **Place Order** button; persistence across reload and login state.
Out of scope: Order form (place-order.md).

## Assumptions & open questions
- Open the home page first in every guest case. A session that starts on a product or cart link uses a cart shared with real visitors (BUG_DEMOBLAZE_016).
- Prices in the cart are shown without `$` (for example `820`); Total is the plain sum.
- Each test uses a fresh browser session (empty guest cart) or a user created in the test; never the shared `fady123` cart.
- [QUESTION] Empty cart shows a blank Total instead of `0` (BUG_DEMOBLAZE_015, Low). Should an empty-cart message be shown and **Place Order** be disabled? Related to BUG_DEMOBLAZE_001.
- Decided on 2026-12-24: when a cart product cannot be loaded, the cart must show an error and block the order until every product has loaded. Observed: the product is hidden and the order is confirmed with a total that is too low (BUG_DEMOBLAZE_025).
- Deleting one of two identical rows removes only that row (observed).

## Test design notes
Total calculation: Total = Σ row prices. Boundaries: 0 items, 1 item, n items, delete last item.
State transitions: n rows --Delete--> n-1 rows --reload--> n-1 rows.

## Summary
| ID | Title | Type | Technique | Priority | Automate |
|---|---|---|---|---|---|
| TC_CART_001 | Verify that the cart lists added products with title and price | Positive | UC | High | Yes |
| TC_CART_002 | Verify that the cart total equals the sum of the row prices | Positive | EP | High | Yes |
| TC_CART_003 | Verify that deleting a product removes its row and updates the total | Positive | ST | High | Yes |
| TC_CART_004 | Verify that deleting one of two identical products removes only one row | Positive | EG | Medium | Yes |
| TC_CART_005 | Verify that deleting the last product empties the cart | Boundary | BVA | Medium | Yes |
| TC_CART_006 | Verify that the cart contents persist after reload | Positive | ST | High | Yes |
| TC_CART_007 | Verify that an empty cart shows no rows and a total of 0 | Boundary | BVA | Low | Yes |
| TC_CART_008 | Verify that a logged-in user's cart persists after logging out and in again | Integration/E2E | ST | Medium | Yes |
| TC_CART_009 | Verify that the cart page shows the expected headings and columns | UI/UX | EP | Low | Yes |
| TC_CART_010 | Verify that a logged-in user can delete a product from their cart | Positive | ST | High | Yes |
| TC_CART_011 | Verify that logging in on the cart page replaces the guest cart with the user's cart | Integration/E2E | ST | High | Yes |

## Test cases

### TC_CART_001: Verify that the cart lists added products with title and price
- **Type / Technique / Priority:** Positive / UC / High
- **Preconditions (Arrange):** Fresh session; guest cart contains `Samsung galaxy s6` and `Nokia lumia 1520` (added via their product pages in this test)
- **Test data:** expected rows = `Samsung galaxy s6` / `360`, `Nokia lumia 1520` / `820`
- **Steps (Act):** 1. Click **Cart**
- **Expected result (Assert):** Table has exactly the 2 expected rows, each with an image and a **Delete** link
- **Automation candidate:** Yes

### TC_CART_002: Verify that the cart total equals the sum of the row prices
- **Type / Technique / Priority:** Positive / EP / High
- **Preconditions (Arrange):** Fresh session; guest cart contains the products of the row (added in this test)
- **Test data:**
  | products in cart | expected total |
  |---|---|
  | ASUS Full HD | 230 |
  | Samsung galaxy s6, Nokia lumia 1520, Samsung galaxy s6 | 1540 |
  | MacBook Pro, Apple monitor 24 | 1500 |
- **Steps (Act):** 1. Open **Cart** 2. Wait for the rows to load
- **Expected result (Assert):** `#totalp` text equals the expected total and equals the sum of the Price column
- **Automation candidate:** Yes

### TC_CART_003: Verify that deleting a product removes its row and updates the total
- **Type / Technique / Priority:** Positive / ST / High
- **Preconditions (Arrange):** Fresh session; guest cart contains `Nokia lumia 1520` (820) and `Nexus 6` (650); cart page open (Total `1470`)
- **Test data:** product to delete = `Nokia lumia 1520`
- **Steps (Act):** 1. Click **Delete** on the `Nokia lumia 1520` row
- **Expected result (Assert):** Row `Nokia lumia 1520` disappears; 1 row `Nexus 6` remains; Total is `650`
- **Automation candidate:** Yes

### TC_CART_004: Verify that deleting one of two identical products removes only one row
- **Type / Technique / Priority:** Positive / EG / Medium
- **Preconditions (Arrange):** Fresh session; guest cart contains `Samsung galaxy s6` twice and `Nokia lumia 1520` once; cart page open (Total `1540`)
- **Test data:** delete the first `Samsung galaxy s6` row
- **Steps (Act):** 1. Click **Delete** on the first `Samsung galaxy s6` row
- **Expected result (Assert):** 2 rows remain (`Nokia lumia 1520`, `Samsung galaxy s6`); Total `1180`
- **Automation candidate:** Yes

### TC_CART_005: Verify that deleting the last product empties the cart
- **Type / Technique / Priority:** Boundary / BVA / Medium
- **Preconditions (Arrange):** Fresh session; guest cart contains only `ASUS Full HD`; cart page open
- **Test data:** none
- **Steps (Act):** 1. Click **Delete** on `ASUS Full HD`
- **Expected result (Assert):** No rows in `#tbodyid`; Total value is empty (observed); see TC_CART_007 for the expected `0`
- **Automation candidate:** Yes

### TC_CART_006: Verify that the cart contents persist after reload
- **Type / Technique / Priority:** Positive / ST / High
- **Preconditions (Arrange):** Fresh session; guest cart contains `Nokia lumia 1520` and `Samsung galaxy s6`; cart page open
- **Test data:** none
- **Steps (Act):** 1. Reload the page
- **Expected result (Assert):** Same 2 rows are shown; Total `1180`
- **Automation candidate:** Yes

### TC_CART_007: Verify that an empty cart shows no rows and a total of 0
- **Type / Technique / Priority:** Boundary / BVA / Low
- **Preconditions (Arrange):** Fresh session (nothing added)
- **Test data:** none
- **Steps (Act):** 1. Open `https://www.demoblaze.com/cart.html`
- **Expected result (Assert):** No product rows. [ASSUMPTION] Total shows `0`. **Actual (observed):** Total heading is empty. See BUG_DEMOBLAZE_015
- **Automation candidate:** Yes (total assertion expected to fail until fixed)

### TC_CART_008: Verify that a logged-in user's cart persists after logging out and in again
- **Type / Technique / Priority:** Integration/E2E / ST / Medium
- **Preconditions (Arrange):** Fresh session; user `qa_cart_<unique suffix>` / `Qa12345` signed up and logged in within this test; user cart contains `Sony xperia z5` (320)
- **Test data:** user = `qa_cart_<unique suffix>` / `Qa12345`
- **Steps (Act):** 1. Click **Log out** 2. Log in again as the same user 3. Open **Cart**
- **Expected result (Assert):** Cart shows 1 row `Sony xperia z5` / `320`; Total `320`
- **Automation candidate:** Yes
- **Note:** not executed end to end during exploration ([ASSUMPTION] based on cart being user-scoped, observed in s07).

### TC_CART_009: Verify that the cart page shows the expected headings and columns
- **Type / Technique / Priority:** UI/UX / EP / Low
- **Preconditions (Arrange):** Fresh session
- **Test data:** none
- **Steps (Act):** 1. Open **Cart**
- **Expected result (Assert):** Headings `Products` and `Total`; table header cells `Pic`, `Title`, `Price`, `x`; green **Place Order** button visible
- **Automation candidate:** Yes

### TC_CART_010: Verify that a logged-in user can delete a product from their cart
- **Type / Technique / Priority:** Positive / ST / High
- **Preconditions (Arrange):** User `qa_cart_<unique suffix>` / `Qa12345` created and logged in within this test; cart contains `Iphone 6 32gb` (790) and `Sony xperia z5` (320); cart page open
- **Test data:** product to delete = `Iphone 6 32gb`
- **Steps (Act):** 1. Click **Delete** on the `Iphone 6 32gb` row 2. Click **Log out** 3. Log in again as the same user and open **Cart**
- **Expected result (Assert):** After step 1 the cart shows only `Sony xperia z5`, Total `320`; after step 3 it shows the same row and total
- **Automation candidate:** Yes

### TC_CART_011: Verify that logging in on the cart page replaces the guest cart with the user's cart
- **Type / Technique / Priority:** Integration/E2E / ST / High
- **Preconditions (Arrange):** Home page opened first; user `qa_cart_<unique suffix>` / `Qa12345` created in this test with `Sony xperia z5` (320) in their cart, then logged out; guest cart contains `Nexus 6` (650); cart page open
- **Test data:** the user above
- **Steps (Act):** 1. Click **Log in** 2. Enter the credentials 3. Click **Log in**
- **Expected result (Assert):** URL is still `cart.html`; exactly 1 row, `Sony xperia z5`; Total `320`; `Nexus 6` is not shown
- **Automation candidate:** Yes

### TC_CART_012: Verify that the cart shows an error when a product cannot be loaded
- **Type / Technique / Priority:** Negative / EG / High
- **Preconditions (Arrange):** Home page opened first; guest cart contains `Nexus 6` (650) and `MacBook Pro` (1100); the `/view` reply for `MacBook Pro` (id 15) is replaced with status 500
- **Test data:** none
- **Steps (Act):** 1. Open **Cart**
- **Expected result (Assert):** An error message (on the page or in an alert) tells the user that the cart could not be loaded completely
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_025 is fixed)
- **Note:** the failure is simulated by replacing one server reply, because it cannot be caused on demand; this checks the page, not the server. The exact text is not decided, so the automated test accepts any visible error wording.

### TC_CART_013: Verify that an order cannot be placed while a cart product cannot be loaded
- **Type / Technique / Priority:** Negative / EG / High
- **Preconditions (Arrange):** Home page opened first; guest cart contains `Nexus 6` (650) and `MacBook Pro` (1100); the `/view` reply for `MacBook Pro` (id 15) is replaced with status 500; cart page opened
- **Test data:** Name = `QA Explore`, Credit card = `4111 1111 1111 1111`
- **Steps (Act):** 1. Click **Place Order**, enter Name and Credit card, click **Purchase** (stop where the site blocks the order)
- **Expected result (Assert):** No order is confirmed
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_025 is fixed)
- **Note:** the failure is simulated by replacing one server reply, because it cannot be caused on demand; this checks the page, not the server.

## Traceability
| Requirement / rule | Test cases |
|---|---|
| Cart lists added products | TC_CART_001, TC_CART_009 |
| Total = sum of prices | TC_CART_002, TC_CART_003, TC_CART_004 |
| Delete removes items | TC_CART_003, TC_CART_004, TC_CART_005 |
| Cart persistence | TC_CART_006, TC_CART_008 |
| Empty cart state | TC_CART_005, TC_CART_007 |
| Delete from a logged-in user's cart | TC_CART_010 |
| Login on the cart page switches the cart | TC_CART_011 |
| Cart when a product cannot be loaded | TC_CART_012, TC_CART_013 |
