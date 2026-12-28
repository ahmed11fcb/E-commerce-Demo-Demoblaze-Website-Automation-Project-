# Exploration Report: demoblaze (PRODUCT STORE)

- **URL:** https://www.demoblaze.com/
- **Date:** 2026-12-22
- **Environment:** headless Chromium (Playwright via `.claude/explorer/explore.mjs`), viewport 1366×900, Windows 11
- **Duration:** about 20 minutes of scripted sessions (12:48–13:06), plus writing the test cases
- **Site type:** public demo store (BlazeMeter). Fake, uniquely suffixed test accounts and demo orders with fake data were used, as agreed. No real personal data, no load or security scanning.
- **Evidence:** session scripts and screenshots in `.claude/explorer/runs/demoblaze/` (git-ignored), named `s01`–`s08`.

## Feature inventory

| Feature | Entry point | Test-case file | Cases | Risk |
|---|---|---|---|---|
| Navigation (navbar, logo, footer) | Navbar on every page | `navigation.md` | 14 | Low |
| Sign up | Navbar **Sign up** → `#signInModal` | `sign-up.md` | 17 | Medium |
| Log in / Log out | Navbar **Log in** → `#logInModal`; **Log out** `#logout2` | `login-logout.md` | 19 | Medium |
| Categories | Sidebar **Phones / Laptops / Monitors** | `categories.md` | 7 | Medium |
| Product listing & pagination | Home grid `#tbodyid`, `#next2`, `#prev2`, carousel | `product-listing-pagination.md` | 13 | Medium |
| Product details | `prod.html?idp_=<1..15>` | `product-details.md` | 6 | Medium |
| Add to cart | **Add to cart** on product page | `add-to-cart.md` | 10 | High |
| Cart (view, delete, total) | Navbar **Cart** → `cart.html` | `cart.md` | 13 | High |
| Place order | **Place Order** → `#orderModal` → **Purchase** | `place-order.md` | 20 | High |
| Contact | Navbar **Contact** → `#exampleModal` | `contact.md` | 8 | Low |
| About us | Navbar **About us** → `#videoModal` | `about-us.md` | 4 | Low |
| End-to-end journeys | All of the above | `e2e.md` | 1 | High |
| **Total** | | 12 files | **132** | |

## Charters run

| # | Charter | Outcome |
|---|---|---|
| s01 | Explore the home page, all modals, categories and pagination to map the site and find listing inconsistencies | Mapped 11 features; **Previous** after **Next** shows the wrong page (BUG_005); Contact label bug (BUG_012) |
| s02/s02b | Explore Sign up with empty, duplicate, spaces, special, long and padded usernames to discover validation gaps | Exact messages recorded; whitespace-only and untrimmed usernames accepted (BUG_007, BUG_008); no max length |
| s03 | Explore Log in with the username × password decision table, Enter key, reload and logout to discover auth/session issues | Messages `Wrong password.` / `User does not exist.` / `Please fill out Username and Password.`; session persists; Enter does not submit (BUG_013) |
| s04 | Explore product details, repeated add to cart, cart delete/total and order validation | Totals correct; duplicates create rows; whitespace-only Name/Card produce an order (BUG_002) |
| s05 | Explore Contact validation, About us video, and the full order happy path with invalid month/year and an empty cart | Contact accepts anything (BUG_009); order with month 13 / year `abcd` / card `4111` and with empty cart (Amount 0) succeeds (BUG_001, BUG_003); confirmation date one month behind (BUG_004) |
| s06 | Explore all 15 product pages and invalid ids to check price consistency and error handling | All 15 prices match listing; `idp_=999` shows `undefined` and fake `Product added` (BUG_011); `idp_=abc` → API 500 (BUG_014) |
| s07 | Explore login trimming, modal close/reopen, guest vs user cart and navbar links | Username not trimmed on login; typed values kept after Close; guest cart not merged into user cart; Home/logo links OK |
| s08 | Explore category + pagination, empty cart state and category reload | **Next** ignores the selected category (BUG_006); empty cart Total blank (BUG_015); category lost on reload |

## Defects found

| ID | Title | Severity |
|---|---|---|
| BUG_DEMOBLAZE_001 | Order can be placed with an empty cart (Amount: 0 USD) | High |
| BUG_DEMOBLAZE_002 | Order accepted when Name and Credit card contain only spaces | High |
| BUG_DEMOBLAZE_003 | No validation of credit card number, month or year on Place order | High |
| BUG_DEMOBLAZE_004 | Purchase confirmation date is one month behind | Medium |
| BUG_DEMOBLAZE_005 | Previous after Next does not restore the original first page | Medium |
| BUG_DEMOBLAZE_006 | Next ignores the selected category and shows other categories' products | Medium |
| BUG_DEMOBLAZE_007 | Sign up accepts whitespace-only username and password | Medium |
| BUG_DEMOBLAZE_008 | Username is not trimmed: padded usernames create look-alike accounts | Medium |
| BUG_DEMOBLAZE_009 | Contact form sends with empty fields and an invalid email | Medium |
| BUG_DEMOBLAZE_010 | Grammar in duplicate-user message `This user already exist.` | Low |
| BUG_DEMOBLAZE_011 | Unknown product id shows `undefined` and Add to cart falsely reports `Product added` | Medium |
| BUG_DEMOBLAZE_012 | Form labels bound to the wrong inputs (Contact Email, Place order Name) | Low |
| BUG_DEMOBLAZE_013 | Pressing Enter in the Log in form does not submit | Low |
| BUG_DEMOBLAZE_014 | Non-numeric product id shows a blank page; `/view` API returns 500 | Low |
| BUG_DEMOBLAZE_015 | Empty cart shows a blank Total instead of 0 | Low |
| BUG_DEMOBLAZE_016 | Guests who enter on a product or cart link share one cart with other visitors | High |
| BUG_DEMOBLAZE_017 | Product images do nothing after Next or Previous | Medium |
| BUG_DEMOBLAZE_018 | Clicking OK quickly after a purchase leaves the user on the cart with the order form open | Medium |
| BUG_DEMOBLAZE_019 | Add-to-cart alert differs for logged-in users | Low |
| BUG_DEMOBLAZE_020 | Log in form keeps the username and password after it is closed | Medium |
| BUG_DEMOBLAZE_021 | Contact form thanks the visitor but sends nothing | High |
| BUG_DEMOBLAZE_022 | Phone menu is open on load, so the first tap on the menu button does nothing | Low |
| BUG_DEMOBLAZE_023 | Menu links are cut off on the cart page of a phone | Low |
| BUG_DEMOBLAZE_024 | Form fields run off the right edge of a phone screen | Medium |
| BUG_DEMOBLAZE_025 | Cart hides a product that fails to load and the order is confirmed with a total that is too low | High |
| BUG_DEMOBLAZE_026 | Long username is cut off in the welcome text on a phone | Low |
| BUG_DEMOBLAZE_027 | Invalid-login alert is shown twice on the cart page | Low |
| BUG_DEMOBLAZE_028 | Sign up and order forms keep their values after they are closed | Low |
| BUG_DEMOBLAZE_029 | Bought products stay in the cart if OK is clicked before the site has emptied it | Medium |

### BUG_DEMOBLAZE_001: Order can be placed with an empty cart
- **Severity:** High
- **Steps:** 1. Fresh session, cart empty (or after a completed order). 2. Open `cart.html`, click **Place Order**. 3. Name `QA Explore`, Credit card `4111`. 4. Click **Purchase**.
- **Expected:** Place Order is blocked (button disabled or message that the cart is empty); no order is created.
- **Actual:** Modal shows `Total:` (blank); confirmation `Thank you for your purchase!` with `Id: 8092717`, `Amount: 0 USD`.
- **Screenshot:** `.claude/explorer/runs/demoblaze/s05/07-order-empty-cart.png`
- **Test case:** TC_ORDER_010

### BUG_DEMOBLAZE_002: Order accepted with whitespace-only Name and Credit card
- **Severity:** High
- **Steps:** 1. Cart contains Nokia lumia 1520 and Samsung galaxy s6. 2. **Place Order**. 3. Name = 3 spaces, Credit card = 3 spaces. 4. **Purchase**.
- **Expected:** Alert `Please fill out Name and Creditcard.` (same as empty fields).
- **Actual:** Confirmation with `Amount: 1180 USD`, blank `Card Number:` and blank `Name:`.
- **Screenshot:** `.claude/explorer/runs/demoblaze/s04/06-spaces-purchase.png`
- **Test case:** TC_ORDER_007

### BUG_DEMOBLAZE_003: No validation of card number, month or year
- **Severity:** High
- **Steps:** 1. Cart contains Sony vaio i7. 2. **Place Order**. 3. Name `QA Explore`, Country `Testland`, City `Testcity`, Card `4111 1111 1111 1111`, Month `13`, Year `abcd`. 4. **Purchase**. (Also: Card = `4111` with an empty cart.)
- **Expected:** Validation messages for invalid month (1–12), non-numeric year and an invalid/short card number; no order.
- **Actual:** Order confirmed (`Amount: 790 USD`); card `4111` also accepted.
- **Screenshot:** `.claude/explorer/runs/demoblaze/s05/04-order-confirm.png`, `.claude/explorer/runs/demoblaze/s05/07-order-empty-cart.png`
- **Test cases:** TC_ORDER_008, TC_ORDER_009

### BUG_DEMOBLAZE_004: Confirmation date is one month behind
- **Severity:** Medium
- **Steps:** Place any order on 22/12/2026.
- **Expected:** `Date: 22/12/2026`.
- **Actual:** `Date: 22/11/2026`. Root cause confirmed in `js/cart.js` `purchaseOrder()`: `date.getMonth()` (zero-based) is used without `+ 1`.
- **Screenshot:** `.claude/explorer/runs/demoblaze/s05/04-order-confirm.png`
- **Test case:** TC_ORDER_011

### BUG_DEMOBLAZE_005: Previous after Next does not restore the first page
- **Severity:** Medium
- **Steps:** 1. Open home page (first card `Samsung galaxy s6`, last `Sony vaio i7`). 2. Click **Next**. 3. Click **Previous**.
- **Expected:** Same 9 products as the initial page 1.
- **Actual:** Grid shows `Nokia lumia 1520` … `Apple monitor 24`; `Samsung galaxy s6` is missing and `Apple monitor 24` (a page-2 item) appears.
- **Also:** clicking **Previous** directly on page 1 shows the same shifted list (found by the automated test for TC_LIST_006).
- **Screenshot:** `.claude/explorer/runs/demoblaze/s01/09-page1-again.png`
- **Test cases:** TC_LIST_003, TC_LIST_006

### BUG_DEMOBLAZE_006: Next ignores the selected category
- **Severity:** Medium
- **Steps:** 1. Home page. 2. Click **Phones** (7 phones). 3. Click **Next**.
- **Expected:** Only phones (or Next hidden because all phones fit one page).
- **Actual:** Shows Apple monitor 24, MacBook air, Dell i7 8gb, 2017 Dell 15.6 Inch, ASUS Full HD, MacBook Pro.
- **Screenshot:** `.claude/explorer/runs/demoblaze/s08/01-phones-next.png`
- **Test case:** TC_CAT_004

### BUG_DEMOBLAZE_007: Sign up accepts whitespace-only username and password
- **Severity:** Medium
- **Steps:** A) Sign up with username = 3 spaces, password = 3 spaces. B) Sign up with username `qa_pw_<suffix>`, password = 3 spaces.
- **Expected:** `Please fill out Username and Password.` in both cases.
- **Actual:** A) `This user already exist.` (a whitespace-only account already exists). B) `Sign up successful.`
- **Screenshot:** `.claude/explorer/runs/demoblaze/s02b/01-spaces.png` (alerts are native; texts captured in the run log)
- **Test cases:** TC_SIGNUP_005, TC_SIGNUP_006

### BUG_DEMOBLAZE_008: Username not trimmed (look-alike accounts)
- **Severity:** Medium
- **Steps:** 1. Sign up `qa_trim_<suffix>` / `p`. 2. Sign up ` qa_trim_<suffix> ` (leading/trailing space) / `p`. 3. Log in with ` fady123 ` / `123`.
- **Expected:** Step 2 rejected as `This user already exist.`; step 3 logs in (or both consistently trim).
- **Actual:** Step 2 `Sign up successful.` (second account); step 3 `User does not exist.`
- **Screenshot:** `.claude/explorer/runs/demoblaze/s02b/03-final.png`, `.claude/explorer/runs/demoblaze/s07/01-login-trim.png`
- **Test cases:** TC_SIGNUP_007, TC_LOGIN_005

### BUG_DEMOBLAZE_009: Contact form has no validation
- **Severity:** Medium
- **Steps:** A) Open **Contact**, click **Send message** with all fields empty. B) Email `not-an-email`, Name `QA <b>Explore</b> é漢`, Message `qa_explore test message`, **Send message**.
- **Expected:** Required-field and email-format messages; nothing sent.
- **Actual:** Both show `Thanks for the message!!` and close the modal.
- **Screenshot:** `.claude/explorer/runs/demoblaze/s05/01-contact-empty-sent.png`
- **Test cases:** TC_CONTACT_003, TC_CONTACT_004

### BUG_DEMOBLAZE_010: Grammar in duplicate-user message
- **Severity:** Low
- **Steps:** Sign up with username `fady123`.
- **Expected:** `This user already exists.`
- **Actual:** `This user already exist.`
- **Screenshot:** n/a (native alert; text in run log of s02)
- **Test case:** TC_SIGNUP_003

### BUG_DEMOBLAZE_011: Unknown product id shows undefined and fake "Product added"
- **Severity:** Medium
- **Steps:** 1. Open `https://www.demoblaze.com/prod.html?idp_=999`. 2. Click **Add to cart**. 3. Open **Cart**.
- **Expected:** "Product not found" state; Add to cart unavailable.
- **Actual:** Title `undefined`, price `$undefined *includes tax`, `404 GET https://www.demoblaze.com/undefined`; alert `Product added`, but the cart is empty.
- **Screenshot:** `.claude/explorer/runs/demoblaze/s06/16-prod999.png`, `.claude/explorer/runs/demoblaze/s06/18-cart-after-invalid-add.png`
- **Test case:** TC_PROD_004

### BUG_DEMOBLAZE_012: Form labels bound to the wrong inputs
- **Severity:** Low (accessibility)
- **Steps:** Inspect the Contact modal and the Place order modal.
- **Expected:** `Contact Email:` labels `#recipient-email`; `Name:` labels `#name`.
- **Actual:** the `Contact Email:` label has `for="recipient-name"` (so `#recipient-email` has no label); the `Total: <n>` text (`#totalm`) is a `<label for="name">`, so `#name` gets two labels.
- **Screenshot:** `.claude/explorer/runs/demoblaze/s01/03-contact-modal.png`, `.claude/explorer/runs/demoblaze/s04/05-order-modal.png`
- **Test cases:** TC_CONTACT_007, TC_ORDER_017

### BUG_DEMOBLAZE_013: Enter does not submit the Log in form
- **Severity:** Low
- **Steps:** Open **Log in**, enter `fady123` / `123`, press Enter in Password.
- **Expected:** Login is submitted.
- **Actual:** Nothing happens; modal stays open.
- **Screenshot:** `.claude/explorer/runs/demoblaze/s03/02-enter-key-and-spaces.png`
- **Test case:** TC_LOGIN_010

### BUG_DEMOBLAZE_014: Non-numeric product id shows a blank page and API 500
- **Severity:** Low
- **Steps:** Open `https://www.demoblaze.com/prod.html?idp_=abc`.
- **Expected:** "Product not found" message.
- **Actual:** Empty product area; `500 POST https://api.demoblaze.com/view`.
- **Screenshot:** `.claude/explorer/runs/demoblaze/s06/17-prodabc.png`
- **Test case:** TC_PROD_005

### BUG_DEMOBLAZE_015: Empty cart shows a blank Total
- **Severity:** Low
- **Steps:** Add ASUS Full HD, open Cart, click **Delete**.
- **Expected:** Total `0` (and ideally an empty-cart message).
- **Actual:** `Total` heading with no value.
- **Screenshot:** `.claude/explorer/runs/demoblaze/s08/03-cart-emptied.png`
- **Test cases:** TC_CART_005, TC_CART_007

### BUG_DEMOBLAZE_016: Guests who enter on a product or cart link share one cart
- **Severity:** High
- **Steps:** 1. In a new browser session open `https://www.demoblaze.com/cart.html` directly (not the home page).
- **Expected:** An empty cart that belongs only to this guest.
- **Actual:** The cart shows products other visitors added (19 on 2026-12-24), and they can be deleted. Cause: only `js/index.js` creates the `user` cookie; `prod.js` and `cart.js` send an empty cookie, which is one shared cart.
- **Screenshot:** `.claude/explorer/runs/demoblaze/coverage/c12/01-direct-cart.png`
- **Test case:** TC_ADD_008

### BUG_DEMOBLAZE_017: Product images do nothing after Next or Previous
- **Severity:** Medium
- **Steps:** 1. Home page. 2. Click **Next**. 3. Click the image of `Apple monitor 24`.
- **Expected:** `prod.html?idp_=10` opens.
- **Actual:** The URL becomes `/#` and the list stays. `js/index.js` draws the image link as `<a href="#">` in the Next and Previous handlers, and the same happens after **Previous** (seen in the second coverage review).
- **Screenshot:** `.claude/explorer/runs/demoblaze/coverage/c11/01-p2-image-click.png`
- **Test case:** TC_LIST_010

### BUG_DEMOBLAZE_018: Clicking OK quickly after a purchase does not finish the order flow
- **Severity:** Medium
- **Steps:** 1. Add a product, open **Cart**, click **Place Order**, fill in Name and Credit card. 2. Click **Purchase**. 3. Click **OK** before its animation ends (about 0.6 s).
- **Expected:** The user is redirected to `index.html`.
- **Actual:** The user stays on `cart.html` with the order form still open and the old total, as if the order had failed.
- **Screenshot:** `.claude/explorer/runs/demoblaze/coverage/c14/02-fast-ok.png`
- **Test case:** TC_ORDER_016

### BUG_DEMOBLAZE_019: Add-to-cart alert differs for logged-in users
- **Severity:** Low
- **Steps:** Log in, open a product, click **Add to cart**.
- **Expected:** Alert `Product added`, as for guests.
- **Actual:** Alert `Product added.` with a full stop.
- **Test case:** TC_ADD_009

### BUG_DEMOBLAZE_020: Log in form keeps the username and password after it is closed
- **Severity:** Medium
- **Steps:** Open **Log in**, enter `qa_x` / `Secret123`, click **Close**, open **Log in** again.
- **Expected:** Both fields are empty.
- **Actual:** Both keep their values, so the next person on a shared computer could log in.
- **Test case:** TC_LOGIN_015

### BUG_DEMOBLAZE_021: Contact form thanks the visitor but sends nothing
- **Severity:** High
- **Steps:** Open **Contact**, fill in the fields, click **Send message** and watch the network.
- **Expected:** The message is sent to the server.
- **Actual:** Alert `Thanks for the message!!`, but no request is sent (checked on the network on 2026-12-24); the message is lost.
- **Test case:** TC_CONTACT_008

### BUG_DEMOBLAZE_022: Phone menu is open on load, so the first tap on the menu button does nothing
- **Severity:** Low
- **Steps:** Open the home page at 390×844 and tap the menu button.
- **Expected:** The links are hidden until the button is tapped.
- **Actual:** The links are always shown and fill the top 350 px. The first tap changes nothing, the second hides them. The button icon is almost invisible.
- **Test case:** TC_NAV_012

### BUG_DEMOBLAZE_023: Menu links are cut off on the cart page of a phone
- **Severity:** Low
- **Steps:** Open **Cart** at 390×844.
- **Expected:** All link texts are readable.
- **Actual:** The navbar is only 90 px high and every link extends below it. The second line of `About us`, `Log in` and `Sign up` is hidden completely.
- **Test case:** TC_NAV_013

### BUG_DEMOBLAZE_024: Form fields run off the right edge of a phone screen
- **Severity:** Medium
- **Steps:** At 390×844, open the Contact, Log in, Sign up or Place order form.
- **Expected:** Every field is inside the form.
- **Actual:** The fields end outside the form and the screen (order form: at 476 px on a 390 px wide screen), so the user can't see all of what they type. The buttons are visible.
- **Test cases:** TC_NAV_014, TC_ORDER_018

### BUG_DEMOBLAZE_025: Cart hides a product that fails to load and the order is confirmed with a total that is too low
- **Severity:** High
- **Steps:** Put `Nexus 6` (650) and `MacBook Pro` (1100) in the cart. Make the `/view` request for `MacBook Pro` fail. Open **Cart** and place an order.
- **Expected:** The cart shows an error and blocks the order until every product has loaded.
- **Actual:** Only `Nexus 6` is listed, with no message. The order is confirmed with `Amount: 650 USD` instead of 1750, and the whole cart is emptied.
- **Note:** The failure was simulated. How often it happens to real users is unknown.
- **Test cases:** TC_CART_012, TC_CART_013

### BUG_DEMOBLAZE_026: Long username is cut off in the welcome text on a phone
- **Severity:** Low
- **Steps:** Open the home page at 390×844 while logged in with a long username.
- **Expected:** The welcome text is readable.
- **Actual:** The end of the username is cut off. Seen with a simulated login.
- **Test case:** none yet

### BUG_DEMOBLAZE_027: Invalid-login alert is shown twice on the cart page
- **Severity:** Low
- **Steps:** Open the cart page with a saved login that the server doesn't accept.
- **Expected:** At most one alert per page.
- **Actual:** The same alert is shown twice in a row.
- **Test case:** none yet; whether the alert may come back on every page is still open (question 21)

### BUG_DEMOBLAZE_028: Sign up and order forms keep their values after they are closed
- **Severity:** Low
- **Steps:** Open **Sign up** or **Place Order**, fill in the form, click **Close**, open it again.
- **Expected:** All fields are empty, as decided for the Log in form (BUG_DEMOBLAZE_020).
- **Actual:** All values are kept, including the password and the card number, so the next person on a shared computer can use or read them.
- **Test cases:** TC_SIGNUP_017, TC_ORDER_019

### BUG_DEMOBLAZE_029: Bought products stay in the cart if OK is clicked before the site has emptied it
- **Severity:** Medium
- **Steps:** On a slow connection, place an order, click **OK** as soon as the confirmation is ready, open **Cart**.
- **Expected:** The cart is empty.
- **Actual:** The bought product is still in the cart and stays there, so it can be ordered again by mistake. `purchaseOrder()` in `js/cart.js` shows the confirmation without waiting for `/deletecart`, and **OK** leaves the page, which cancels a request that has not been sent yet.
- **Evidence (2026-12-24):** with the request delayed by 3 s, the product stayed in 2 of 2 orders; without a delay, 0 of 10. It also happened once without a delay in the automated suite.
- **Test case:** TC_ORDER_020

## Observations and questions for the product owner

1. Are usernames meant to be case-sensitive? `FADY123` could be registered although `fady123` exists.
2. Is there a maximum username length? A 300-character username was accepted; no `maxLength` on any field.
3. Is a 1-character password acceptable (no password policy)?
4. Sign up does not log the user in. Intended?
5. Should the guest cart be merged into the user cart on login? Today it is not; it comes back after logout.
6. Repeated adds of the same product create separate rows; no quantity control. Intended?
7. Which Place order fields are required (Country, City, Month, Year are optional today), and which formats are valid?
8. Should Contact require all three fields and a valid email?
9. Should a selected category survive reload or be linkable (URL stays `/#`)?
10. Decided on 2026-12-24: the Log in modal must clear after Close (BUG_DEMOBLAZE_020).
11. Should **Previous** be hidden on page 1?
12. The About us video showed `Loaded: 0.00%` and, in one run, `VIDEOJS: ERROR: (CODE:4 MEDIA_ERR_SRC_NOT_SUPPORTED)` with `ERR_BLOCKED_BY_ORB` on `https://hls.demoblaze.com/about_demo_hls_600k00000.ts`; in that run the Close button could not be clicked after play. Possibly a headless codec limitation. Needs a headed check before logging a defect.
13. Data left on the shared demo backend by this session: accounts `qa_explore_*`, `qa_trim_*`, ` qa_trim_* `, `qa_pw_*`, `qa_long_*`, the special-character account, and `FADY123` (created while probing case sensitivity), plus `qa_su_*`, `qa_cart_*`, `qa_order_*` accounts created by the automated suite. Orders are not stored at all (see 15).
14. Prices show `$<n> *includes tax` on details but plain numbers in the cart and modal (no currency). The confirmation says `USD`.
15. `js/cart.js` `purchaseOrder()` shows the order Id as a client-side random number and only calls `/deletecart`; no order is sent to the server. All order validation is the single client-side check `name == "" || creditcard == ""` (explains BUG_001 to BUG_003). [QUESTION] Is a real order API expected?
16. Clicking **OK** on the purchase confirmation before its show animation finishes (about 0.6 s) closes the dialog without redirecting to `index.html`; the user stays on `cart.html` with an empty cart. Logged as BUG_DEMOBLAZE_018; the other automated tests wait for `.sweet-alert.visible`.
17. Decided on 2026-12-24: guests and logged-in users must see the same add-to-cart alert (BUG_DEMOBLAZE_019).
18. Decided on 2026-12-24: the **CATEGORIES** header shows all products again (TC_CAT_007).
19. Decided on 2026-12-24: phone-size screens are supported (TC_NAV_011 to TC_NAV_014, TC_ORDER_018).
20. On the product and cart pages the About us title has the id of the Log in title (`logInModalLabel`), so that id is used twice on the page. Small markup defect.
21. Should a user whose login is no longer valid be told only once? The alert comes back on every page until the next login, and a damaged login shows the technical text `Bad parameter, token malformed.`
22. Decided on 2026-12-24: when a cart product cannot be loaded, the cart must show an error and block the order (BUG_DEMOBLAZE_025).
23. Decided on 2026-12-24: the Sign up and order forms must also clear after Close (BUG_DEMOBLAZE_028).

## Notes for automation (parallel suite)

- Every case starts from a fresh browser context; guest carts are cookie-scoped, so guest cart cases are parallel-safe.
- Do not add to the cart of the shared `fady123` account in parallel tests. Cases that need a logged-in cart create their own user (`qa_cart_<unique suffix>`, `qa_order_<unique suffix>`).
- `fady123` / `123` is safe for read-only login checks.
- Alerts are native dialogs (handle with a dialog listener); the order confirmation is a SweetAlert DOM dialog (`.sweet-alert`).
- Cases marked "expected to fail until fixed" (35) assert the correct behaviour and are linked to the defects above.

## Automation coverage

All 129 automation candidates are automated in `src/test/java/` (Playwright Java + TestNG, POM, AAA, parallel-safe). Each test method has a `/** TC_xxx */` comment that links it to its case; test-case data tables are TestNG `@DataProvider(parallel = true)` rows.

| Test-case file | Test class | Methods |
|---|---|---|
| navigation.md, categories.md, product-listing-pagination.md | `HomePageTests` | 33 (+1 existing) |
| sign-up.md | `SignupPageTests` | 19 |
| login-logout.md | `LoginPageTests` | 19 |
| product-details.md | `ProductPageTests` | 6 |
| add-to-cart.md, cart.md | `CartPageTests` | 23 (+3 existing) |
| place-order.md | `PlaceOrderPageTests` | 20 |
| contact.md | `ContactPageTests` | 8 |
| about-us.md | `AboutUsPageTests` | 2 (TC_ABOUT_002/004 stay manual) |
| e2e.md | `EndToEndTests` | 1 |

- 36 methods that check behaviour broken by a known defect are tagged `@Test(groups = "knownBug", description = "BUG_DEMOBLAZE_xxx ...")`. They assert the correct behaviour and fail until the bug is fixed.
- Green run: `mvn test -Dheadless=true -DexcludedGroups=knownBug`. Defect check: `mvn test -Dheadless=true -Dgroups=knownBug`.
- New page objects: `SignupPage`, `ContactPage`, `AboutUsPage`; `PlaceOrderPage` filled in; `HomePage`, `LoginPage`, `ProductPage`, `CartPage`, `BasePage` extended (generic `getAlertMessageAfter`). `Base` raises the web-first assertion timeout to 10 s for this slow demo site.

## Areas not covered and why

- **Real payment gateway**: none exists; the demo only shows a confirmation.
- **Order history / email confirmation**: no UI, no inbox.
- **Session expiry and account lockout**: would need long waits or brute-force attempts (out of scope).
- **Responsive / mobile layouts and other browsers**: only Chromium at 1366×900.
- **Video playback**: unreliable in headless Chromium (see observation 12).
- **Security testing beyond basic input probes**: out of scope by the rules (no scanning or exploit payloads).
- **Not executed but written as cases** (marked in the files): Previous on page 1, product id 16 and 0, empty-username login row, logged-in purchase, special characters in order Name, user cart persistence across logout/login.
