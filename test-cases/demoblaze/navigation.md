# Test Cases: Navigation (navbar, logo, footer)

**Source:** Exploratory testing of https://www.demoblaze.com/ (sessions recon, s01, s07)
**Date:** 2026-12-22

## Scope
In scope: Navbar links **Home** (`a.nav-link:has-text('Home')` → `index.html`), **Contact** (opens `#exampleModal`), **About us** (opens `#videoModal`), **Cart** (`#cartur` → `cart.html`), **Log in** (`#login2`), **Sign up** (`#signin2`), **Log out** (`#logout2`, logged in only), logo **PRODUCT STORE** (`#nava` → `index.html`); footer blocks "About Us", "Get in Touch", copyright.
Out of scope: Contents of each modal/page (covered in their own files); phone layout beyond the navbar and reaching the cart. Phone size = 390×844, supported (decided on 2026-12-24).

## Assumptions & open questions
- [QUESTION] Should the selected category survive a page reload? Observed: URL stays `https://www.demoblaze.com/#` and reload shows all products (no deep link to a category).
- Footer text observed: `Address: 2390 El Camino Real`, `Phone: +440 123456`, `Email: demo@blazemeter.com`, `Copyright © Product Store`.

## Test design notes
Navbar state table:

| State | Visible links |
|---|---|
| Logged out | Home, Contact, About us, Cart, Log in, Sign up |
| Logged in | Home, Contact, About us, Cart, Log out, `Welcome <user>` |

## Summary
| ID | Title | Type | Technique | Priority | Automate |
|---|---|---|---|---|---|
| TC_NAV_001 | Verify that the navbar shows the guest links when logged out | UI/UX | ST | High | Yes |
| TC_NAV_002 | Verify that the navbar shows Log out and the welcome text when logged in | UI/UX | ST | High | Yes |
| TC_NAV_003 | Verify that each navbar page link opens the correct page | Positive | EP | High | Yes |
| TC_NAV_004 | Verify that the Cart link opens the cart page | Positive | EP | High | Yes |
| TC_NAV_005 | Verify that each navbar modal link opens the correct modal | Positive | EP | Medium | Yes |
| TC_NAV_006 | Verify that the home page lists products with name, price and description | Positive | UC | High | Yes |
| TC_NAV_007 | Verify that the footer shows the contact details and copyright | UI/UX | EP | Low | Yes |
| TC_NAV_008 | Verify that the home page loads without console errors or failed requests | Integration/E2E | EG | Low | Yes |
| TC_NAV_009 | Verify that a contact message can be sent from the product page and the cart page | Integration/E2E | EP | Medium | Yes |
| TC_NAV_010 | Verify that About us opens and closes on the product page and the cart page | Integration/E2E | EP | Medium | Yes |
| TC_NAV_011 | Verify that a guest can open the menu and reach the cart on a phone-size screen | UI/UX | EP | Low | Yes |
| TC_NAV_012 | Verify that the menu button shows the menu links on a phone-size screen | UI/UX | ST | Low | Yes |
| TC_NAV_013 | Verify that the menu links fit inside the navbar of the cart page on a phone-size screen | UI/UX | EG | Low | Yes |

## Test cases

### TC_NAV_001: Verify that the navbar shows the guest links when logged out
- **Type / Technique / Priority:** UI/UX / ST / High
- **Preconditions (Arrange):** Fresh session (no cookies); user logged out
- **Test data:** none
- **Steps (Act):** 1. Open `https://www.demoblaze.com/`
- **Expected result (Assert):** Page title is `STORE`; navbar shows **Home**, **Contact**, **About us**, **Cart**, **Log in**, **Sign up**; **Log out** (`#logout2`) and `#nameofuser` are not visible
- **Automation candidate:** Yes

### TC_NAV_002: Verify that the navbar shows Log out and the welcome text when logged in
- **Type / Technique / Priority:** UI/UX / ST / High
- **Preconditions (Arrange):** Fresh session; logged in as `fady123` / `123`
- **Test data:** none
- **Steps (Act):** 1. Open `https://www.demoblaze.com/`
- **Expected result (Assert):** Navbar shows **Log out** and `Welcome fady123`; **Log in** and **Sign up** are hidden
- **Automation candidate:** Yes

### TC_NAV_003: Verify that each navbar page link opens the correct page
- **Type / Technique / Priority:** Positive / EP / High
- **Preconditions (Arrange):** Fresh session; start page `https://www.demoblaze.com/cart.html`
- **Test data:**
  | link | expected URL | expected content |
  |---|---|---|
  | **Home** | https://www.demoblaze.com/index.html | product grid with category list `Phones`, `Laptops`, `Monitors` |
  | Logo **PRODUCT STORE** (`#nava`) | https://www.demoblaze.com/index.html | product grid with category list |
- **Steps (Act):** 1. Click the link for the row
- **Expected result (Assert):** URL equals the expected URL and the expected content is visible
- **Automation candidate:** Yes
- **Note:** Cart link is covered in TC_NAV_004 because its expected content differs.

### TC_NAV_004: Verify that the Cart link opens the cart page
- **Type / Technique / Priority:** Positive / EP / High
- **Preconditions (Arrange):** Fresh session on home page
- **Test data:** none
- **Steps (Act):** 1. Click **Cart** (`#cartur`)
- **Expected result (Assert):** URL is `https://www.demoblaze.com/cart.html`; headings `Products` and `Total` visible; table headers `Pic`, `Title`, `Price`, `x`; **Place Order** button visible
- **Automation candidate:** Yes

### TC_NAV_005: Verify that each navbar modal link opens the correct modal
- **Type / Technique / Priority:** Positive / EP / Medium
- **Preconditions (Arrange):** Fresh session on home page; user logged out
- **Test data:**
  | link | expected modal title |
  |---|---|
  | **Contact** | New message |
  | **About us** | About us |
  | **Log in** | Log in |
  | **Sign up** | Sign up |
- **Steps (Act):** 1. Click the navbar link for the row
- **Expected result (Assert):** A modal with the expected title is visible; URL stays `https://www.demoblaze.com/`
- **Automation candidate:** Yes

### TC_NAV_006: Verify that the home page lists products with name, price and description
- **Type / Technique / Priority:** Positive / UC / High
- **Preconditions (Arrange):** Fresh session
- **Test data:** first card = `Samsung galaxy s6`, price `$360`
- **Steps (Act):** 1. Open `https://www.demoblaze.com/` 2. Wait for the product cards (`#tbodyid .card`)
- **Expected result (Assert):** 9 product cards are shown; the first card title is `Samsung galaxy s6` with price `$360`; every card has an image, title link to `prod.html?idp_=<id>`, a price starting with `$`, and a description
- **Automation candidate:** Yes

### TC_NAV_007: Verify that the footer shows the contact details and copyright
- **Type / Technique / Priority:** UI/UX / EP / Low
- **Preconditions (Arrange):** Fresh session on home page
- **Test data:** none
- **Steps (Act):** 1. Scroll to the footer
- **Expected result (Assert):** Footer shows heading `About Us`, heading `Get in Touch`, `Address: 2390 El Camino Real`, `Phone: +440 123456`, `Email: demo@blazemeter.com` and `Copyright © Product Store`
- **Automation candidate:** Yes

### TC_NAV_008: Verify that the home page loads without console errors or failed requests
- **Type / Technique / Priority:** Integration/E2E / EG / Low
- **Preconditions (Arrange):** Fresh session; console and network listeners attached
- **Test data:** none
- **Steps (Act):** 1. Open `https://www.demoblaze.com/` 2. Wait for network idle
- **Expected result (Assert):** No console errors and no HTTP responses with status ≥ 400 (excluding the About us video stream, see about-us.md)
- **Automation candidate:** Yes

### TC_NAV_009: Verify that a contact message can be sent from the product page and the cart page
- **Type / Technique / Priority:** Integration/E2E / EP / Medium
- **Preconditions (Arrange):** Fresh session; home page opened once, then the start page
- **Test data:** Contact Email = `qa.explore+<unique suffix>@example.com`, Contact Name = `QA Explore`, Message = `hello`;
  | start page |
  | --- |
  | `prod.html?idp_=1` |
  | `cart.html` |
- **Steps (Act):** 1. Click **Contact** 2. Fill in the three fields 3. Click **Send message**
- **Expected result (Assert):** Alert `Thanks for the message!!`; the URL is still the start page
- **Automation candidate:** Yes

### TC_NAV_010: Verify that About us opens and closes on the product page and the cart page
- **Type / Technique / Priority:** Integration/E2E / EP / Medium
- **Preconditions (Arrange):** Fresh session; home page opened once, then the start page
- **Test data:** 
  | start page |
  | --- |
  | `prod.html?idp_=1` |
  | `cart.html` |
- **Steps (Act):** 1. Click **About us** 2. Click **Close**
- **Expected result (Assert):** After step 1 the modal `About us` is shown with a video player; after step 2 it is hidden; the URL is still the start page
- **Automation candidate:** Yes

### TC_NAV_011: Verify that a guest can open the menu and reach the cart on a phone-size screen
- **Type / Technique / Priority:** UI/UX / EP / Low
- **Preconditions (Arrange):** Fresh session; viewport 390×844; home page open
- **Test data:** none
- **Steps (Act):** 1. Look at the navbar links (open the menu if they are hidden) 2. Click **Cart**
- **Expected result (Assert):** The menu links are visible; the cart page opens; neither page scrolls sideways
- **Automation candidate:** Yes
- **Note:** expected behaviour decided on 2026-12-24.

### TC_NAV_012: Verify that the menu button shows the menu links on a phone-size screen
- **Type / Technique / Priority:** UI/UX / ST / Low
- **Preconditions (Arrange):** Viewport 390×844; home page open
- **Test data:** none
- **Steps (Act):** 1. Look at the navbar 2. Click the menu button
- **Expected result (Assert):** The links are hidden before the click and visible after it
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_022 is fixed)

### TC_NAV_013: Verify that the menu links fit inside the navbar of the cart page on a phone-size screen
- **Type / Technique / Priority:** UI/UX / EG / Low
- **Preconditions (Arrange):** Viewport 390×844; home page opened first
- **Test data:** none
- **Steps (Act):** 1. Open **Cart**
- **Expected result (Assert):** No menu link extends below the navbar, so all link texts are readable
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_023 is fixed)

### TC_NAV_014: Verify that the Contact, Log in and Sign up forms fit on a phone-size screen
- **Type / Technique / Priority:** UI/UX / EP / Medium
- **Preconditions (Arrange):** Viewport 390×844; home page opened
- **Test data:** form = Contact \| Log in \| Sign up
- **Steps (Act):** 1. Click the navbar link of the form
- **Expected result (Assert):** Every text field and button of the form is inside the form and the screen, from the left edge to the right edge
- **Automation candidate:** Yes (expected to fail until BUG_DEMOBLAZE_024 is fixed)

## Traceability
| Requirement / rule | Test cases |
|---|---|
| Navbar reflects login state | TC_NAV_001, TC_NAV_002 |
| Navbar links reach their target | TC_NAV_003, TC_NAV_004, TC_NAV_005 |
| Home page content | TC_NAV_006, TC_NAV_007, TC_NAV_008 |
| Navbar modals work from every page | TC_NAV_009, TC_NAV_010 |
| Small-screen layout | TC_NAV_011 |
| Phone-size menu | TC_NAV_012, TC_NAV_013 |
| Forms on a phone-size screen | TC_NAV_014 (order form: TC_ORDER_018) |
