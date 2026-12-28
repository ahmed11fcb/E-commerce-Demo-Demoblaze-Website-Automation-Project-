# Test Cases: Product details

**Source:** Exploratory testing of https://www.demoblaze.com/ (sessions s04, s06)
**Date:** 2026-12-22

## Scope
In scope: Product page `prod.html?idp_=<id>`: title (`.name`), price (`.price-container`, format `$<n> *includes tax`), image, `Product description`, **Add to cart** button; consistency with the listing; invalid ids.
Out of scope: Add to cart outcome in the cart (add-to-cart.md, cart.md).

## Assumptions & open questions
- Open the home page first in every guest case. A session that starts on a product or cart link uses a cart shared with real visitors (BUG_DEMOBLAZE_016).
- Valid ids observed: 1–15. Prices on details pages equal listing prices for all 15 products (checked in s06).
- [QUESTION] What should an unknown id show? Observed: `idp_=999` shows `undefined` / `$undefined` and a broken image request (`404 GET /undefined`); `idp_=abc` shows an empty product area and the API `POST https://api.demoblaze.com/view` returns 500 (BUG_DEMOBLAZE_011, BUG_DEMOBLAZE_014).

## Test design notes
EP on `idp_`: valid id (1–15) | numeric id out of range (0, 16, 999) | non-numeric (`abc`).
BVA on id: 1 (min), 15 (max), 16 (max+1); 0 (min-1) was not executed.

## Summary
| ID | Title | Type | Technique | Priority | Automate |
|---|---|---|---|---|---|
| TC_PROD_001 | Verify that the product page shows the name, price, description and Add to cart | Positive | UC | High | Yes |
| TC_PROD_002 | Verify that the price on the details page matches the listing price | Positive | EP | High | Yes |
| TC_PROD_003 | Verify that the first and last product ids open valid product pages | Boundary | BVA | Medium | Yes |
| TC_PROD_004 | Verify that an out-of-range product id shows a not-found state | Negative | BVA/EP | Medium | Yes |
| TC_PROD_005 | Verify that a non-numeric product id shows a not-found state | Negative | EP | Low | Yes |
| TC_PROD_006 | Verify that browser back from a product page returns to the listing | Positive | ST | Low | Yes |

## Test cases

### TC_PROD_001: Verify that the product page shows the name, price, description and Add to cart
- **Type / Technique / Priority:** Positive / UC / High
- **Preconditions (Arrange):** Fresh session
- **Test data:** url = `https://www.demoblaze.com/prod.html?idp_=1`
- **Steps (Act):** 1. Open the url 2. Wait for `.price-container`
- **Expected result (Assert):** Title `Samsung galaxy s6`; price text `$360 *includes tax`; heading `Product description` followed by text starting `The Samsung Galaxy S6 is powered by 1.5GHz octa-core`; product image visible; **Add to cart** button visible and enabled
- **Automation candidate:** Yes

### TC_PROD_002: Verify that the price on the details page matches the listing price
- **Type / Technique / Priority:** Positive / EP / High
- **Preconditions (Arrange):** Fresh session on home page (or category page for the product)
- **Test data:**
  | product | id | price |
  |---|---|---|
  | Samsung galaxy s6 | 1 | $360 |
  | Nokia lumia 1520 | 2 | $820 |
  | Sony vaio i7 | 9 | $790 |
  | Apple monitor 24 | 10 | $400 |
  | ASUS Full HD | 14 | $230 |
  | MacBook Pro | 15 | $1100 |
- **Steps (Act):** 1. Read the price on the listing card 2. Click the product title 3. Read the price on the details page
- **Expected result (Assert):** Listing price equals the row price; details price starts with the same `$<n>` followed by `*includes tax`
- **Automation candidate:** Yes

### TC_PROD_003: Verify that the first and last product ids open valid product pages
- **Type / Technique / Priority:** Boundary / BVA / Medium
- **Preconditions (Arrange):** Fresh session
- **Test data:**
  | id | title | price |
  |---|---|---|
  | 1 | Samsung galaxy s6 | $360 |
  | 15 | MacBook Pro | $1100 |
- **Steps (Act):** 1. Open `https://www.demoblaze.com/prod.html?idp_=<id>`
- **Expected result (Assert):** Title and price equal the row values; no console errors
- **Automation candidate:** Yes

### TC_PROD_004: Verify that an out-of-range product id shows a not-found state
- **Type / Technique / Priority:** Negative / BVA, EP / Medium
- **Preconditions (Arrange):** Fresh session
- **Test data:**
  | id |
  |---|
  | 16 |
  | 999 |
- **Steps (Act):** 1. Open `https://www.demoblaze.com/prod.html?idp_=<id>` 2. Click **Add to cart**
- **Expected result (Assert):** [ASSUMPTION] A "product not found" message is shown and nothing can be added. **Actual (observed for 999):** title `undefined`, price `$undefined *includes tax`, `404 GET https://www.demoblaze.com/undefined`, and **Add to cart** shows alert `Product added` while the cart stays empty. See BUG_DEMOBLAZE_011
- **Automation candidate:** Yes (expected to fail until fixed)

### TC_PROD_005: Verify that a non-numeric product id shows a not-found state
- **Type / Technique / Priority:** Negative / EP / Low
- **Preconditions (Arrange):** Fresh session
- **Test data:** id = `abc`
- **Steps (Act):** 1. Open `https://www.demoblaze.com/prod.html?idp_=abc`
- **Expected result (Assert):** [ASSUMPTION] A "product not found" message. **Actual (observed):** empty product area, no message; `POST https://api.demoblaze.com/view` returns 500. See BUG_DEMOBLAZE_014
- **Automation candidate:** Yes (expected to fail until fixed)

### TC_PROD_006: Verify that browser back from a product page returns to the listing
- **Type / Technique / Priority:** Positive / ST / Low
- **Preconditions (Arrange):** Fresh session on home page; clicked `Nexus 6` (details page open)
- **Test data:** none
- **Steps (Act):** 1. Click browser **Back**
- **Expected result (Assert):** URL is `https://www.demoblaze.com/`; product grid shows 9 cards including `Nexus 6`
- **Automation candidate:** Yes

## Traceability
| Requirement / rule | Test cases |
|---|---|
| Details page shows product information | TC_PROD_001, TC_PROD_003 |
| Price consistency listing vs details | TC_PROD_002 |
| Invalid product handling | TC_PROD_004, TC_PROD_005 |
| Navigation | TC_PROD_006 |
