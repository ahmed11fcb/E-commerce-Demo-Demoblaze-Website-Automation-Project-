# Test Cases: Product listing and pagination

**Source:** Exploratory testing of https://www.demoblaze.com/ (sessions recon, s01, s08)
**Date:** 2026-12-22

## Scope
In scope: The home page product grid (`#tbodyid`), **Next** (`#next2`) and **Previous** (`#prev2`) buttons, the hero carousel (Previous/Next arrows).
Out of scope: Category filter (categories.md); product details (product-details.md).

## Assumptions & open questions
- Observed page 1 (9 cards): Samsung galaxy s6, Nokia lumia 1520, Nexus 6, Samsung galaxy s7, Iphone 6 32gb, Sony xperia z5, HTC One M9, Sony vaio i5, Sony vaio i7.
- Observed page 2 (6 cards): Apple monitor 24, MacBook air, Dell i7 8gb, 2017 Dell 15.6 Inch, ASUS Full HD, MacBook Pro. On page 2 only **Previous** is visible.
- [ASSUMPTION] Page size is 9; total 15 products → 2 pages.
- [QUESTION] Should **Previous** be hidden on page 1? Observed: both **Previous** and **Next** visible on page 1.

## Test design notes
Boundary on page count: page 1 (first), page 2 (last), Next from last (not possible, hidden), Previous from first (visible, behaviour unclear).
State transitions: P1 --Next--> P2 --Previous--> P1 (expected identical to initial P1).

## Summary
| ID | Title | Type | Technique | Priority | Automate |
|---|---|---|---|---|---|
| TC_LIST_001 | Verify that the first page shows the first 9 products | Positive | BVA | High | Yes |
| TC_LIST_002 | Verify that Next shows the remaining 6 products | Positive | ST | High | Yes |
| TC_LIST_003 | Verify that Previous from page 2 returns the original first page | Positive | ST | High | Yes |
| TC_LIST_004 | Verify that Next is hidden on the last page | Boundary | BVA | Medium | Yes |
| TC_LIST_005 | Verify that every product appears exactly once across both pages | Positive | EP | Medium | Yes |
| TC_LIST_006 | Verify that clicking Previous on the first page keeps the first page | Boundary | BVA | Low | Yes |
| TC_LIST_007 | Verify that a product title link opens its details page | Positive | UC | High | Yes |
| TC_LIST_008 | Verify that the hero carousel moves with its arrows | UI/UX | EP | Low | No (visual check of slide images) |
| TC_LIST_009 | Verify that a product image opens its details page on the first page | Positive | EP | Medium | Yes |
| TC_LIST_010 | Verify that a product image opens its details page on the second page | Positive | EP | Medium | Yes |
| TC_LIST_011 | Verify that a carousel indicator shows its slide | UI/UX | EP | Low | Yes |
| TC_LIST_012 | Verify that the carousel changes slides by itself | UI/UX | ST | Low | Yes |

## Test cases

### TC_LIST_001: Verify that the first page shows the first 9 products
- **Type / Technique / Priority:** Positive / BVA / High
- **Preconditions (Arrange):** Fresh session
- **Test data:** expected titles = Samsung galaxy s6, Nokia lumia 1520, Nexus 6, Samsung galaxy s7, Iphone 6 32gb, Sony xperia z5, HTC One M9, Sony vaio i5, Sony vaio i7
- **Steps (Act):** 1. Open `https://www.demoblaze.com/` 2. Wait for `#tbodyid .card-title`
- **Expected result (Assert):** Exactly 9 cards whose titles equal the expected list in order
- **Automation candidate:** Yes

### TC_LIST_002: Verify that Next shows the remaining 6 products
- **Type / Technique / Priority:** Positive / ST / High
- **Preconditions (Arrange):** Fresh session on home page; page 1 loaded
- **Test data:** expected titles = Apple monitor 24, MacBook air, Dell i7 8gb, 2017 Dell 15.6 Inch, ASUS Full HD, MacBook Pro
- **Steps (Act):** 1. Click **Next** (`#next2`)
- **Expected result (Assert):** Exactly 6 cards whose titles equal the expected list
- **Automation candidate:** Yes

### TC_LIST_003: Verify that Previous from page 2 returns the original first page
- **Type / Technique / Priority:** Positive / ST / High
- **Preconditions (Arrange):** Fresh session on home page; clicked **Next** (page 2 shown)
- **Test data:** expected titles = page 1 list from TC_LIST_001
- **Steps (Act):** 1. Click **Previous** (`#prev2`)
- **Expected result (Assert):** 9 cards equal to the page 1 list, starting with `Samsung galaxy s6` and ending with `Sony vaio i7`. **Actual (observed):** list starts with `Nokia lumia 1520` and ends with `Apple monitor 24`; `Samsung galaxy s6` is missing. See BUG_DEMOBLAZE_005
- **Automation candidate:** Yes (expected to fail until fixed)

### TC_LIST_004: Verify that Next is hidden on the last page
- **Type / Technique / Priority:** Boundary / BVA / Medium
- **Preconditions (Arrange):** Fresh session on home page; clicked **Next**
- **Test data:** none
- **Steps (Act):** 1. Look at the pagination area
- **Expected result (Assert):** **Next** (`#next2`) is not visible; **Previous** (`#prev2`) is visible
- **Automation candidate:** Yes

### TC_LIST_005: Verify that every product appears exactly once across both pages
- **Type / Technique / Priority:** Positive / EP / Medium
- **Preconditions (Arrange):** Fresh session on home page
- **Test data:** 15 catalogue products (see categories.md)
- **Steps (Act):** 1. Collect titles on page 1 2. Click **Next** 3. Collect titles on page 2
- **Expected result (Assert):** Union of both lists has 15 distinct titles; no title appears on both pages
- **Automation candidate:** Yes

### TC_LIST_006: Verify that clicking Previous on the first page keeps the first page
- **Type / Technique / Priority:** Boundary / BVA / Low
- **Preconditions (Arrange):** Fresh session on home page (page 1)
- **Test data:** none
- **Steps (Act):** 1. Click **Previous**
- **Expected result (Assert):** [ASSUMPTION] Grid still shows the 9 page-1 products starting with `Samsung galaxy s6` (or Previous is hidden). **Actual (found by the automated run):** grid shows `Nokia lumia 1520` … `Apple monitor 24`; `Samsung galaxy s6` disappears. See BUG_DEMOBLAZE_005
- **Automation candidate:** Yes (expected to fail until fixed)

### TC_LIST_007: Verify that a product title link opens its details page
- **Type / Technique / Priority:** Positive / UC / High
- **Preconditions (Arrange):** Fresh session on home page
- **Test data:** product = `Nokia lumia 1520`, id = 2
- **Steps (Act):** 1. Click the card title `Nokia lumia 1520`
- **Expected result (Assert):** URL is `https://www.demoblaze.com/prod.html?idp_=2`; heading `Nokia lumia 1520`; price `$820 *includes tax`
- **Automation candidate:** Yes

### TC_LIST_008: Verify that the hero carousel moves with its arrows
- **Type / Technique / Priority:** UI/UX / EP / Low
- **Preconditions (Arrange):** Fresh session on home page
- **Test data:** none
- **Steps (Act):** 1. Click the carousel right arrow 2. Click the carousel left arrow
- **Expected result (Assert):** Slide image changes on each click; page product grid is unaffected
- **Automation candidate:** No (visual check; slides also auto-rotate)

### TC_LIST_009: Verify that a product image opens its details page on the first page
- **Type / Technique / Priority:** Positive / EP / Medium
- **Preconditions (Arrange):** Fresh session on the home page; 9 cards shown
- **Test data:** product = `Samsung galaxy s6`, id = 1
- **Steps (Act):** 1. Click the image of the product
- **Expected result (Assert):** URL is `prod.html?idp_=1`; the product heading is `Samsung galaxy s6`
- **Automation candidate:** Yes

### TC_LIST_010: Verify that a product image opens its details page on the second page
- **Type / Technique / Priority:** Positive / EP / Medium
- **Preconditions (Arrange):** Fresh session on the home page; **Next** clicked; 6 cards shown
- **Test data:** product = `Apple monitor 24`, id = 10
- **Steps (Act):** 1. Click the image of the product
- **Expected result (Assert):** URL is `prod.html?idp_=10`; the product heading is `Apple monitor 24`
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_017 is fixed)

### TC_LIST_011: Verify that a carousel indicator shows its slide
- **Type / Technique / Priority:** UI/UX / EP / Low
- **Preconditions (Arrange):** Fresh session on the home page; the start slide is shown
- **Test data:** 
  | start slide | indicator to click |
  | --- | --- |
  | 1 | 2 |
  | 2 | 3 |
  | 3 | 1 |
- **Steps (Act):** 1. Click the indicator
- **Expected result (Assert):** The slide with the number of the indicator is active
- **Automation candidate:** Yes

### TC_LIST_012: Verify that the carousel changes slides by itself
- **Type / Technique / Priority:** UI/UX / ST / Low
- **Preconditions (Arrange):** Fresh session on the home page; note the active slide
- **Test data:** maximum wait = 10 seconds
- **Steps (Act):** 1. Move the mouse away from the carousel and wait
- **Expected result (Assert):** A different slide becomes active within 10 seconds
- **Automation candidate:** Yes

### TC_LIST_013: Verify that a product image opens its details page after going back to the first page
- **Type / Technique / Priority:** Positive / ST / Medium
- **Preconditions (Arrange):** Fresh session on the home page; **Next** clicked, then **Previous**
- **Test data:** product = `Nexus 6`, id = 3 (shown even while BUG_DEMOBLAZE_005 exists)
- **Steps (Act):** 1. Click the image of the product
- **Expected result (Assert):** URL is `prod.html?idp_=3`; the product heading is `Nexus 6`
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_017 is fixed)

## Traceability
| Requirement / rule | Test cases |
|---|---|
| Listing shows all products split into pages | TC_LIST_001, TC_LIST_002, TC_LIST_005 |
| Pagination navigation is consistent | TC_LIST_003, TC_LIST_004, TC_LIST_006 |
| Listing links to details | TC_LIST_007 |
| Carousel | TC_LIST_008 |
| Product images link to details | TC_LIST_009, TC_LIST_010 |
| Carousel indicators and rotation | TC_LIST_011, TC_LIST_012 |
| Product images after **Previous** | TC_LIST_013 |
