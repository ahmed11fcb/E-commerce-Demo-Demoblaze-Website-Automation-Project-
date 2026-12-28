# Test Cases: Categories

**Source:** Exploratory testing of https://www.demoblaze.com/ (sessions s01, s08)
**Date:** 2026-12-22

## Scope
In scope: The **CATEGORIES** list on the home page: **Phones**, **Laptops**, **Monitors** (links with `onclick="byCat('phone'|'notebook'|'monitor')"`), the filtered product grid (`#tbodyid`), and interaction with pagination and reload.
Out of scope: Pagination on its own (see product-listing-pagination.md).

## Assumptions & open questions
- Observed catalogue (15 products):
  - Phones (7): Samsung galaxy s6 $360, Nokia lumia 1520 $820, Nexus 6 $650, Samsung galaxy s7 $800, Iphone 6 32gb $790, Sony xperia z5 $320, HTC One M9 $700
  - Laptops (6): Sony vaio i5 $790, Sony vaio i7 $790, MacBook air $700, Dell i7 8gb $700, 2017 Dell 15.6 Inch $700, MacBook Pro $1100
  - Monitors (2): Apple monitor 24 $400, ASUS Full HD $230
- [ASSUMPTION] The catalogue above is stable test data; if the shop changes it, update the data tables.
- [QUESTION] Should **Next**/**Previous** be hidden or scoped to the category when a category is selected? Observed: they stay visible and **Next** shows page 2 of ALL products (BUG_DEMOBLAZE_006).
- [QUESTION] Should a category be bookmarkable / survive reload? Observed: URL is `/#`, reload shows all products.
- [QUESTION] There is no visual indicator of the selected category. Intended?

## Test design notes
Equivalence classes: one per category (3 valid classes). State transitions: All products → category A → category B → reload (→ All).

## Summary
| ID | Title | Type | Technique | Priority | Automate |
|---|---|---|---|---|---|
| TC_CAT_001 | Verify that selecting a category shows only that category's products | Positive | EP | High | Yes |
| TC_CAT_002 | Verify that switching between categories replaces the product list | Positive | ST | Medium | Yes |
| TC_CAT_003 | Verify that product prices in a category match the catalogue | Positive | EP | Medium | Yes |
| TC_CAT_004 | Verify that Next does not show products from other categories while a category is selected | Negative | ST | Medium | Yes |
| TC_CAT_005 | Verify that reloading the page after selecting a category shows all products | Positive | ST | Low | Yes |
| TC_CAT_006 | Verify that the categories list shows the three categories | UI/UX | EP | Low | Yes |
| TC_CAT_007 | Verify that clicking CATEGORIES shows all products again | Positive | ST | Low | Yes |

## Test cases

### TC_CAT_001: Verify that selecting a category shows only that category's products
- **Type / Technique / Priority:** Positive / EP / High
- **Preconditions (Arrange):** Fresh session on home page; product grid loaded
- **Test data:**
  | category | expected products (in order) |
  |---|---|
  | Phones | Samsung galaxy s6, Nokia lumia 1520, Nexus 6, Samsung galaxy s7, Iphone 6 32gb, Sony xperia z5, HTC One M9 |
  | Laptops | Sony vaio i5, Sony vaio i7, MacBook air, Dell i7 8gb, 2017 Dell 15.6 Inch, MacBook Pro |
  | Monitors | Apple monitor 24, ASUS Full HD |
- **Steps (Act):** 1. Click the category link for the row 2. Wait for the grid to refresh
- **Expected result (Assert):** Product card titles equal the expected list exactly (same count, no product from another category)
- **Automation candidate:** Yes

### TC_CAT_002: Verify that switching between categories replaces the product list
- **Type / Technique / Priority:** Positive / ST / Medium
- **Preconditions (Arrange):** Fresh session on home page; **Laptops** selected (6 laptop cards shown)
- **Test data:** target category = `Monitors`
- **Steps (Act):** 1. Click **Monitors**
- **Expected result (Assert):** Exactly 2 cards: `Apple monitor 24` and `ASUS Full HD`; no laptop titles remain
- **Automation candidate:** Yes

### TC_CAT_003: Verify that product prices in a category match the catalogue
- **Type / Technique / Priority:** Positive / EP / Medium
- **Preconditions (Arrange):** Fresh session on home page
- **Test data:**
  | category | product | price |
  |---|---|---|
  | Monitors | Apple monitor 24 | $400 |
  | Monitors | ASUS Full HD | $230 |
  | Laptops | MacBook Pro | $1100 |
  | Phones | Sony xperia z5 | $320 |
- **Steps (Act):** 1. Click the category 2. Read the price on the product card
- **Expected result (Assert):** Card price text equals the row's price
- **Automation candidate:** Yes

### TC_CAT_004: Verify that Next does not show products from other categories while a category is selected
- **Type / Technique / Priority:** Negative / ST / Medium
- **Preconditions (Arrange):** Fresh session on home page; **Phones** selected
- **Test data:** none
- **Steps (Act):** 1. Click **Next** (`#next2`)
- **Expected result (Assert):** [ASSUMPTION] Only phone products are shown (or Next is hidden/disabled when the category fits on one page). **Actual (observed):** grid shows Apple monitor 24, MacBook air, Dell i7 8gb, 2017 Dell 15.6 Inch, ASUS Full HD, MacBook Pro. See BUG_DEMOBLAZE_006
- **Automation candidate:** Yes (expected to fail until fixed)

### TC_CAT_005: Verify that reloading the page after selecting a category shows all products
- **Type / Technique / Priority:** Positive / ST / Low
- **Preconditions (Arrange):** Fresh session on home page; **Laptops** selected
- **Test data:** none
- **Steps (Act):** 1. Reload the page
- **Expected result (Assert):** Observed behaviour: URL is `https://www.demoblaze.com/#`; the unfiltered first page is shown (first card `Samsung galaxy s6`, 9 cards). [QUESTION] whether the category should be kept
- **Automation candidate:** Yes

### TC_CAT_006: Verify that the categories list shows the three categories
- **Type / Technique / Priority:** UI/UX / EP / Low
- **Preconditions (Arrange):** Fresh session on home page
- **Test data:** none
- **Steps (Act):** 1. Look at the left sidebar
- **Expected result (Assert):** Header `CATEGORIES` followed by links `Phones`, `Laptops`, `Monitors` in that order
- **Automation candidate:** Yes

### TC_CAT_007: Verify that clicking CATEGORIES shows all products again
- **Type / Technique / Priority:** Positive / ST / Low
- **Preconditions (Arrange):** Fresh session on the home page; **Monitors** selected (2 cards)
- **Test data:** none
- **Steps (Act):** 1. Click **CATEGORIES** (`#cat`)
- **Expected result (Assert):** The grid shows the 9 products of page 1 again, starting with `Samsung galaxy s6`
- **Automation candidate:** Yes
- **Note:** expected behaviour decided on 2026-12-24.

## Traceability
| Requirement / rule | Test cases |
|---|---|
| Category filter shows only matching products | TC_CAT_001, TC_CAT_002, TC_CAT_004 |
| Prices consistent with catalogue | TC_CAT_003 |
| Filter state | TC_CAT_005 |
| UI | TC_CAT_006 |
| Category filter can be removed | TC_CAT_007 |
