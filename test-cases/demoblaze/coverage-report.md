# Coverage Report: demoblaze

## 1. Verdict

**Not full coverage.** The cases cover 116 of 121 in-scope items (95.9%). All eight gaps of the second review are closed, but this review found two High-risk items without a case (forms on a phone, and a cart that loads only in part), one Medium-risk item that is only partly covered, and two Low-risk items without a case.

- **Date:** 2026-12-24, third review (the first two were earlier the same day)
- **URL:** https://www.demoblaze.com/ (public demo store)
- **Scope:** whole site, the 124 cases in `test-cases/demoblaze/`, and the tests in `src/test/java/`
- **Environment:** headless Chromium, 1366×900 and 390×844 (phone size), Windows 11
- **Evidence:** `.claude/explorer/runs/demoblaze/coverage/` (paths below such as `c20/...` are relative to it). `c01` to `c19` are from the earlier reviews; `c20` (phone size) and `c21` (partly loaded cart, forms, invalid login) are new. In both, the replies for cart contents, emptying the cart and, for one phone check, the login were simulated in the browser, so nothing on the site was changed. The site's current scripts were also read.
- "Automated" means that a test exists, not that it passes. This review ran no tests. For context, the latest full run was reported as 176 test runs: 141 regular runs passed and 35 known-bug runs failed as expected.

Status: ✅ covered, ⚠️ partial, ❌ missing, ➖ out of scope. Covered % = ✅ / (Items − ➖).

### The three reviews

| | First | Second | Third |
|---|---|---|---|
| Items covered | 100 of 115 (87.0%) | 109 of 117 (93.2%) | 116 of 121 (95.9%) |
| ⚠️ partial / ❌ missing / ➖ out of scope | 4 / 11 / 3 | 6 / 2 / 1 | 1 / 4 / 1 |
| High-risk items covered | 30 of 35 (85.7%) | 33 of 35 (94.3%) | 35 of 37 (94.6%) |
| Cases / automated | 100 / 97 | 117 / 110 | 124 / 121 |

- Four items are new, so the percentages are not directly comparable: NAV-10, CART-11, SIGN-17 and ORDER-20. Counted on the second review's 117 items, the result is 116 of 117 (99.1%).
- LIST-09 went from ✅ to ⚠️. The site and the cases did not change; the second review listed the problem as a case quality issue, which was too lenient (see GAP_019).

### Every earlier gap

| Gap | Item | Second review | Now | Why |
|---|---|---|---|---|
| GAP_001 | ADD-09 | Partly closed | Closed | TC_ADD_010 checks that the first cart request carries the guest's own id |
| GAP_002 | CART-10 | Closed | Closed | |
| GAP_003 | SIGN-16, LOGIN-14 | Partly closed | Closed | TC_CART_011 checks that the guest's row and total are replaced by the user's |
| GAP_004 | LOGIN-05 | Closed | Closed | |
| GAP_005 | LIST-09 | Closed | Closed for its two pages | The state after **Previous** is now GAP_019 |
| GAP_006 | ORDER-18 | Closed | Closed | |
| GAP_007 | NAV-06 | Closed | Closed | |
| GAP_008 | ADD-08 | Partly closed | Closed | TC_ADD_009 has a definite result: `Product added` |
| GAP_009 | ORDER-13 | Closed | Closed | |
| GAP_010 | ORDER-17 | Closed | Closed | |
| GAP_011 | CAT-07 | Partly closed | Closed | TC_CAT_007 has a definite result: the 9 products of page 1 |
| GAP_012 | LIST-11 | Closed | Closed | |
| GAP_013 | LOGIN-15 | Partly closed | Closed | TC_LOGIN_015 has a definite result: both fields empty |
| GAP_014 | NAV-09 | Partly closed | Closed | TC_NAV_011 to TC_NAV_013 check the menu, reaching the cart and cut-off links. Phone checks outside the menu are GAP_017 |
| GAP_015 | LOGIN-16 | Missing | Closed | TC_LOGIN_016 (invalid login) and TC_LOGIN_017 (expired login). Two product questions remain, see section 4 |
| GAP_016 | CONTACT-08 | Missing | Closed | TC_CONTACT_008 requires a request that contains the message and a 2xx answer |

### What phone support means for coverage

Desktop cases are not repeated for phones. All pages were checked at 390×844, and an item was added only where the layout can block or mislead a customer. The product list, product page, cart rows, **Delete**, **Place Order** and the purchase confirmation all fit the screen (`c20/01` to `c20/08`). The forms do not, which gives one new item (NAV-10).

`navigation.md` puts "phone layout beyond the navbar and reaching the cart" out of scope without a reason. That doesn't fit the decision that phones are supported, so it is counted as a gap.

## 2. Coverage by feature

| Feature | Items | ✅ | ⚠️ | ❌ | ➖ | Covered % | Cases | Automated |
|---|---|---|---|---|---|---|---|---|
| Navigation, footer, layout | 10 | 9 | 0 | 1 | 0 | 90.0% | 13 | 13 |
| Sign up | 17 | 16 | 0 | 1 | 0 | 94.1% | 16 | 16 |
| Log in / Log out | 18 | 18 | 0 | 0 | 0 | 100.0% | 19 | 19 |
| Categories | 7 | 7 | 0 | 0 | 0 | 100.0% | 7 | 7 |
| Listing, pagination, carousel | 11 | 10 | 1 | 0 | 0 | 90.9% | 12 | 11 |
| Product details | 6 | 6 | 0 | 0 | 0 | 100.0% | 6 | 6 |
| Add to cart | 9 | 9 | 0 | 0 | 0 | 100.0% | 10 | 10 |
| Cart | 11 | 10 | 0 | 1 | 0 | 90.9% | 11 | 11 |
| Place order | 20 | 18 | 0 | 1 | 1 | 94.7% | 17 | 17 |
| Contact | 8 | 8 | 0 | 0 | 0 | 100.0% | 8 | 8 |
| About us | 4 | 4 | 0 | 0 | 0 | 100.0% | 4 | 2 |
| End-to-end journey | 1 | 1 | 0 | 0 | 0 | 100.0% | 1 | 1 |
| **Total** | 122 | 116 | 1 | 4 | 1 | 95.9% | 124 | 121 |

By risk:

| Risk | Items | ✅ | ⚠️ | ❌ | ➖ | Covered % |
|---|---|---|---|---|---|---|
| High | 37 | 35 | 0 | 2 | 0 | 94.6% |
| Medium | 48 | 46 | 1 | 0 | 1 | 97.9% |
| Low | 37 | 35 | 0 | 2 | 0 | 94.6% |

## 3. Gaps

| Gap | Item | Risk | Status | What is missing |
|---|---|---|---|---|
| GAP_017 | NAV-10 | High | ❌ | The order, Log in, Sign up and Contact forms on a phone-size screen |
| GAP_018 | CART-11 | High | ❌ | The cart and the order amount when a product can't be loaded |
| GAP_019 | LIST-09 | Medium | ⚠️ | Product images after **Previous** |
| GAP_020 | SIGN-17, ORDER-20 | Low | ❌ | What the Sign up and order forms keep after closing |

### GAP_017: Forms on a phone-size screen
- **Item / Risk:** NAV-10 / High, because it includes the order form
- **Missing now:** The three phone cases check the menu and that the cart page can be reached. None opens a form.
- **Failure it could let through:** Customers on a phone can't see all of what they type, for example the end of a card number. This is already broken today.
- **Evidence:** `c20/05-order-form.png`, `c20/09-modal-logInModal.png`, `c20/10-modal-signInModal.png`, `c20/11-modal-exampleModal.png`. The order fields end at 476 px on a 390 px wide screen, outside the form (380 px). The buttons are visible and the order can be submitted.
- **Proposed case:** Verify that the form fields fit inside the form on a phone-size screen
  - Type / Technique / Priority: UI/UX / EP / High
  - Preconditions: Viewport 390×844; home page opened first; for the order form, the guest cart contains `ASUS Full HD`
  - Test data: form = Place order \| Log in \| Sign up \| Contact
  - Steps: 1. Open the form
  - Expected result: Every text field ends inside the form; the submit and **Close** buttons are fully visible. Fails today
  - Target file: `navigation.md`

### GAP_018: The cart when a product can't be loaded
- **Item / Risk:** CART-11 / High
- **Missing now:** The cart loads every product with its own request. No case covers one of them failing. `CartPage.waitForNumberOfProducts` reloads the cart when rows are missing, and its comment says that this happens under parallel load, so the tests work around the problem without reporting it.
- **Failure it could let through:** The customer sees fewer products and a total that is too low, with no warning, and orders for that amount.
- **Evidence:** Simulated in `c21` by letting the request for one of two products fail. `c21/01-cart-one-product-failed.png`: only `Nexus 6`, Total `650`; `MacBook Pro` (1100) is missing. `c21/03-order-confirmed.png`: the order is confirmed with `Amount: 650 USD`, and the site asks the server to empty the whole cart.
- **Proposed case:** Verify that an order cannot be placed with a wrong total when a cart product fails to load
  - Type / Technique / Priority: Negative / EG / High
  - Preconditions: Home page opened first; guest cart contains `Nexus 6` (650) and `MacBook Pro` (1100); the `/view` reply for `MacBook Pro` is replaced with status 500
  - Test data: Name = `QA Explore`, Credit card = `4111 1111 1111 1111`
  - Steps: 1. Open **Cart** 2. Click **Place Order**, enter Name and Credit card, click **Purchase**
  - Expected result: [ASSUMPTION] No order is confirmed with `Amount: 650 USD`. Fails today. [QUESTION] Should the cart show an error, try again, or block **Place Order**?
  - Target file: `cart.md`

### GAP_019: Product images after Previous
- **Item / Risk:** LIST-09 / Medium
- **Covered now:** TC_LIST_009 (page 1 on opening) and TC_LIST_010 (after **Next**).
- **Missing now:** **Next** and **Previous** draw the list with separate code. BUG_DEMOBLAZE_017 names both, but no case uses an image after **Previous**.
- **Failure it could let through:** Only the **Next** code is fixed. TC_LIST_010 passes, the bug is closed, and images still do nothing after **Previous**.
- **Evidence:** `c19/05-image-after-previous.png`; confirmed again in `c21.out.json` (the image link is `#`).
- **Proposed case:** Verify that a product image opens its details page after going back to the first page
  - Type / Technique / Priority: Positive / ST / Medium
  - Preconditions: Fresh session on the home page; **Next** clicked, then **Previous**
  - Test data: product = `Nexus 6`, id = 3 (shown even while BUG_DEMOBLAZE_005 exists)
  - Steps: 1. Click the image of the product
  - Expected result: URL is `prod.html?idp_=3`; the product heading is `Nexus 6`. Fails until BUG_DEMOBLAZE_017 is fixed
  - Target file: `product-listing-pagination.md`

### GAP_020: What the Sign up and order forms keep after closing
- **Items / Risk:** SIGN-17 and ORDER-20 / Low
- **Missing now:** It was decided that the Log in form must be empty when reopened (BUG_DEMOBLAZE_020). The Sign up and order forms behave the same way, but have no decision and no case. TC_ORDER_012 checks only that the cart is unchanged.
- **Failure it could let through:** On a shared computer, the next person can read the card number. The password is masked but still filled in. A page reload clears both forms.
- **Evidence:** `c21/02-order-form-reopened.png` (name and card kept), `c21/04-signup-form-reopened.png` (username and password kept).
- **Proposed case:** Verify that the Sign up and order forms are empty when they are reopened
  - Type / Technique / Priority: Security / ST / Low
  - Preconditions: Home page opened first; for the order form, the guest cart contains `Nexus 6`; the form is open
  - Test data: Sign up: `qa_x` / `Secret123` \| Place order: `QA Explore` / `4111 1111 1111 1111`
  - Steps: 1. Fill in the two fields 2. Click **Close** 3. Open the form again
  - Expected result: [QUESTION] Does the decision for the Log in form apply here too? If so, both fields are empty
  - Target files: `sign-up.md`, `place-order.md`

### Defects seen that are not in the defect list

| Defect | Suggested severity | Evidence |
|---|---|---|
| Form fields run off the right edge of a phone screen (order, Log in, Sign up, Contact) | Medium | GAP_017 |
| If one cart product fails to load, the cart hides it, and the order is confirmed with a total that is too low | High | GAP_018 (failure simulated) |
| On a phone, a long username is cut off in the welcome text | Low | `c20/13-home-logged-in.png` (login simulated) |
| On the cart page, an invalid login shows the same alert twice in a row | Low | `c21.out.json`; part of the open question in `login-logout.md` |

## 4. Case quality issues

Fixed since the second review: the note about opening the home page first is now in `cart.md`, `place-order.md` and `product-details.md`, and `navigation.md` no longer excludes the whole mobile layout.

| Cases | Issue | Fix | Since |
|---|---|---|---|
| Notes in `add-to-cart.md` | The first note still says that a fresh session starts with an empty guest cart. A later note and BUG_DEMOBLAZE_016 say otherwise. A tester who follows the first one can add to the cart of real visitors. | Correct the first note. | First review, partly fixed |
| TC_CART_005 and TC_CART_007 | They contradict each other: one expects an empty Total, the other `0`. TC_CART_005 will fail when BUG_DEMOBLAZE_015 is fixed. | Remove the Total from TC_CART_005. | Second review, open |
| TC_LOGIN_004 | The title still promises letter case, which TC_LOGIN_014 tests. | Rename it to "whitespace sensitive". | First review, open |
| TC_NAV_004 and TC_CART_009 | Duplicate: same click, headings, columns and button. | Keep the link and URL in TC_NAV_004, and the rest in TC_CART_009. | First review, open |
| TC_LIST_008 | Marked not automatable, although TC_LIST_011 already reads the active slide. | Change it to an automation candidate. | First review, open |
| TC_SIGNUP_009, 010, 015, TC_LOGIN_005, TC_CAT_005 | They assert what the site does today, with the rule still a `[QUESTION]`. | Get an answer, then fix the expected result. | First review, open |
| TC_LOGIN_016 | It accepts an alert but doesn't say which text is right. Two questions in `login-logout.md` are open: the text for a damaged login, and whether the alert may come back on every page. | Get an answer, then add the text. | New |
| `about-us.md` notes | They say **Close** could not be clicked after starting the video. It worked in the first review (`c08/03-about-closed.png`). | Update the note after a headed check. | First review, open |
| `exploration-report.md` | It lists 16 methods for `SignupPageTests` (there are 18), still lists session expiry and phone layouts as not covered, and BUG_DEMOBLAZE_016 doesn't mention TC_ADD_010. | Update the three places. | Partly new |

No obsolete cases: the 15 product names and prices on the live site match the cases (`c21.out.json`). All 23 `BUG_*` defects have at least one case. BUG_DEMOBLAZE_010 is linked to TC_SIGNUP_003, which asserts the current wrong grammar on purpose, so no test will show when it is fixed.

## 5. Automation gaps

All test methods and page objects were read, including the tests of all 49 High-priority cases.

- **Automation candidates with no test:** none. All 121 have one.
- **Manual only:** TC_LIST_008, TC_ABOUT_002, TC_ABOUT_004.
- **Tests whose ID has no manual case:** none. Four older framework tests (3 in `CartPageTests`, 1 in `HomePageTests`) have no case of their own; their comments say which case they overlap.
- **The tests added for the earlier gaps** check the expected results of their cases.

Tests that check less than their case, or would fail wrongly once a bug is fixed. The first eight are unchanged from the earlier reviews:

| Case | Difference |
|---|---|
| TC_PROD_004 | The case clicks **Add to cart** and expects that nothing can be added. The test never clicks it, so the false `Product added` part of BUG_DEMOBLAZE_011 is unchecked. |
| TC_ORDER_010 | The case accepts a disabled **Place Order** button. The test needs to click it and get an alert, so that fix would fail the test. |
| TC_LIST_006, TC_CAT_004 | The cases accept a hidden **Previous** or **Next**. The tests must click it, so that fix would fail them. |
| TC_CONTACT_003, TC_CONTACT_004 | The tests wait for a native alert. A fix with inline messages would time out. |
| TC_ADD_007 | The price `650` in the restored guest cart is not checked. |
| TC_ORDER_001 | "No native alert" is not checked. |
| TC_NAV_006 | Only the first card's link is checked; the case requires every card's. |
| TC_CART_005 | The test requires an empty Total, so it would fail once BUG_DEMOBLAZE_015 is fixed. |
| TC_NAV_011 | The sideways-scroll check can't see content that is cut off: the page reports no scrolling even when the welcome text ends at 447 px on a 390 px screen (new). |

## 6. Traceability matrix

| Item | Description | Risk | Source | Test cases | Automated test | Status |
|---|---|---|---|---|---|---|
| NAV-01 | Guest navbar shows Home, Contact, About us, Cart, Log in, Sign up and no Log out | Medium | observed | TC_NAV_001 | `HomePageTests#VerifyThatNavbarShowsGuestLinksWhenLoggedOut` | ✅ |
| NAV-02 | Logged-in navbar shows Log out and the welcome text | Medium | observed | TC_NAV_002, TC_LOGIN_001 | `HomePageTests#VerifyThatNavbarShowsLogoutAndWelcomeTextWhenLoggedIn`<br>`LoginPageTests#VerifyThatUserCanLoginWithValidCredentials` | ✅ |
| NAV-03 | Home link and logo open index.html | Medium | observed | TC_NAV_003 | `HomePageTests#VerifyThatNavbarPageLinkOpensHomePage` | ✅ |
| NAV-04 | Cart link opens the cart | High | observed | TC_NAV_004 | `HomePageTests#VerifyThatCartLinkOpensCartPage` | ✅ |
| NAV-05 | Contact, About us, Log in, Sign up open their modal from the home page | Medium | observed | TC_NAV_005 | `HomePageTests#VerifyThatNavbarModalLinkOpensTheCorrectModal` | ✅ |
| NAV-06 | Contact and About us work from the product and cart pages | Medium | observed | TC_NAV_009, TC_NAV_010 | `HomePageTests#VerifyThatContactMessageCanBeSentFromProductAndCartPages`<br>`HomePageTests#VerifyThatAboutUsOpensAndClosesOnProductAndCartPages` | ✅ |
| NAV-07 | Footer contact details and copyright | Low | observed | TC_NAV_007 | `HomePageTests#VerifyThatFooterShowsContactDetailsAndCopyright` | ✅ |
| NAV-08 | Home page loads without console errors or failed requests | Low | observed | TC_NAV_008 | `HomePageTests#VerifyThatHomePageLoadsWithoutConsoleErrorsOrFailedRequests` | ✅ |
| NAV-09 | Small-screen layout and the navbar toggle button | Low | observed | TC_NAV_011, TC_NAV_012, TC_NAV_013 | `HomePageTests#VerifyThatGuestCanReachTheCartOnPhoneSizeScreen`<br>`HomePageTests#VerifyThatMenuButtonShowsTheMenuLinksOnPhoneSizeScreen`<br>`HomePageTests#VerifyThatMenuLinksFitInsideTheNavbarOfTheCartPageOnPhoneSizeScreen` | ✅ |
| NAV-10 | Order, Log in, Sign up and Contact forms fit a phone-size screen (new) | High | observed | none | none | ❌ GAP_017 |
| SIGN-01 | New unique user is accepted | High | observed | TC_SIGNUP_001 | `SignupPageTests#VerifyThatGuestCanSignUpWithNewUniqueUsernameAndPassword` | ✅ |
| SIGN-02 | New account can log in | High | observed | TC_SIGNUP_002 | `SignupPageTests#VerifyThatNewlySignedUpUserCanLogInWithSameCredentials` | ✅ |
| SIGN-03 | Duplicate username rejected, existing password unchanged | High | observed | TC_SIGNUP_003 | `SignupPageTests#VerifyThatSignUpIsRejectedWhenUsernameAlreadyExists`<br>`SignupPageTests#VerifyThatRejectedSignUpDoesNotChangeExistingUserPassword` | ✅ |
| SIGN-04 | Empty username and/or password rejected | High | observed | TC_SIGNUP_004 | `SignupPageTests#VerifyThatSignUpIsRejectedWhenRequiredFieldIsEmpty`<br>`SignupPageTests#VerifyThatSignUpRejectedForEmptyPasswordCreatesNoAccount` | ✅ |
| SIGN-05 | Whitespace-only username and password | Medium | documented | TC_SIGNUP_005 | `SignupPageTests#VerifyThatSignUpIsRejectedWhenUsernameAndPasswordContainOnlySpaces` | ✅ |
| SIGN-06 | Whitespace-only password | Medium | documented | TC_SIGNUP_006 | `SignupPageTests#VerifyThatSignUpIsRejectedWhenPasswordContainsOnlySpaces` | ✅ |
| SIGN-07 | Leading/trailing spaces in username | Medium | documented | TC_SIGNUP_007 | `SignupPageTests#VerifyThatLeadingAndTrailingSpacesInUsernameAreTrimmedOnSignUp` | ✅ |
| SIGN-08 | Special characters and Unicode in username | Medium | documented | TC_SIGNUP_008 | `SignupPageTests#VerifyThatUsernameWithSpecialCharactersAndUnicodeIsDisplayedLiterally` | ✅ |
| SIGN-09 | Minimum password length | Low | documented | TC_SIGNUP_009 | `SignupPageTests#VerifyThatOneCharacterPasswordIsAccepted` | ✅ |
| SIGN-10 | Very long username | Low | documented | TC_SIGNUP_010 | `SignupPageTests#VerifyThatVeryLongUsernameIsHandled` | ✅ |
| SIGN-11 | Sign up does not log the user in | Medium | observed | TC_SIGNUP_011 | `SignupPageTests#VerifyThatSignUpDoesNotLogTheUserInAutomatically` | ✅ |
| SIGN-12 | Modal fields and buttons | Low | observed | TC_SIGNUP_012 | `SignupPageTests#VerifyThatSignUpModalShowsExpectedFieldsAndButtons` | ✅ |
| SIGN-13 | Password is masked | Medium | observed | TC_SIGNUP_013 | `SignupPageTests#VerifyThatSignUpPasswordFieldIsMasked` | ✅ |
| SIGN-14 | Close and x close the modal | Low | documented | TC_SIGNUP_014 | `SignupPageTests#VerifyThatSignUpModalClosesWithCloseControl` | ✅ |
| SIGN-15 | Username differing only by letter case | Low | documented | TC_SIGNUP_015 | `SignupPageTests#VerifyThatUsernameDifferingOnlyByCaseIsHandled` | ✅ |
| SIGN-16 | Sign up from the product and cart pages | High | observed | TC_SIGNUP_016 | `SignupPageTests#VerifyThatGuestCanSignUpFromProductAndCartPages` | ✅ |
| SIGN-17 | Typed username and password after closing the modal (new) | Low | observed | none | none | ❌ GAP_020 |
| LOGIN-01 | Valid credentials | High | observed | TC_LOGIN_001 | `LoginPageTests#VerifyThatUserCanLoginWithValidCredentials` | ✅ |
| LOGIN-02 | Wrong password / unknown user messages | High | observed | TC_LOGIN_002 | `LoginPageTests#VerifyThatUserCannotLoginWithInvalidCredentials` | ✅ |
| LOGIN-03 | Empty username and/or password | High | observed | TC_LOGIN_003 | `LoginPageTests#VerifyThatLoginIsRejectedWhenRequiredFieldIsEmpty` | ✅ |
| LOGIN-04 | Leading/trailing space in password | Medium | documented | TC_LOGIN_004 | `LoginPageTests#VerifyThatPasswordIsWhitespaceSensitive` | ✅ |
| LOGIN-05 | Password letter case matters | High | observed | TC_LOGIN_014 | `LoginPageTests#VerifyThatLoginIsRejectedWhenPasswordDiffersOnlyByLetterCase` | ✅ |
| LOGIN-06 | Leading/trailing spaces in username | Low | documented | TC_LOGIN_005 | `LoginPageTests#VerifyThatUsernameWithLeadingAndTrailingSpacesIsNotFound` | ✅ |
| LOGIN-07 | Injection-like input treated as text | Medium | documented | TC_LOGIN_006 | `LoginPageTests#VerifyThatInjectionLikeInputIsTreatedAsPlainText` | ✅ |
| LOGIN-08 | Session persists after reload | High | observed | TC_LOGIN_007 | `LoginPageTests#VerifyThatLoginSessionPersistsAfterPageReload` | ✅ |
| LOGIN-09 | Session persists on the cart page | Medium | observed | TC_LOGIN_008 | `LoginPageTests#VerifyThatLoginSessionPersistsWhenNavigatingToCartPage` | ✅ |
| LOGIN-10 | Password is masked | Medium | observed | TC_LOGIN_009 | `LoginPageTests#VerifyThatLoginPasswordFieldIsMasked` | ✅ |
| LOGIN-11 | Enter submits the form | Low | documented | TC_LOGIN_010 | `LoginPageTests#VerifyThatPressingEnterInPasswordFieldSubmitsTheLogin` | ✅ |
| LOGIN-12 | Close and x close the modal | Low | observed | TC_LOGIN_011 | `LoginPageTests#VerifyThatLoginModalClosesWithCloseControl` | ✅ |
| LOGIN-13 | Modal fields and buttons | Low | observed | TC_LOGIN_012 | `LoginPageTests#VerifyThatLoginModalShowsExpectedFieldsAndButtons` | ✅ |
| LOGIN-14 | Log in from the product and cart pages keeps the page and loads the user's state | High | observed | TC_LOGIN_013, TC_CART_011 | `LoginPageTests#VerifyThatUserCanLogInFromProductAndCartPages`<br>`CartPageTests#VerifyThatLoggingInOnCartPageReplacesGuestCartWithUserCart` | ✅ |
| LOGIN-15 | Typed username and password after closing the modal | Low | observed | TC_LOGIN_015 | `LoginPageTests#VerifyThatLoginModalIsEmptyWhenReopened` | ✅ |
| LOGIN-16 | Handling of an expired or invalid login token | Medium | observed | TC_LOGIN_016, TC_LOGIN_017 | `LoginPageTests#VerifyThatUserWithInvalidSavedLoginCanLogInAgain`<br>`LoginPageTests#VerifyThatUserWithExpiredLoginIsAskedToLogInAgain` | ✅ |
| LOGIN-17 | Log out returns to the guest state | High | observed | TC_LOGOUT_001 | `LoginPageTests#VerifyThatLoggedInUserCanLogOut` | ✅ |
| LOGIN-18 | Still logged out after Back and reload | Medium | documented | TC_LOGOUT_002 | `LoginPageTests#VerifyThatUserStaysLoggedOutAfterBrowserBackAndReload` | ✅ |
| CAT-01 | Each category shows only its products | Medium | observed | TC_CAT_001 | `HomePageTests#VerifyThatSelectingCategoryShowsOnlyThatCategoryProducts` | ✅ |
| CAT-02 | Switching category replaces the list | Medium | observed | TC_CAT_002 | `HomePageTests#VerifyThatSwitchingCategoriesReplacesTheProductList` | ✅ |
| CAT-03 | Prices inside a category | Medium | observed | TC_CAT_003 | `HomePageTests#VerifyThatProductPriceInCategoryMatchesCatalogue` | ✅ |
| CAT-04 | Next while a category is selected | Medium | observed | TC_CAT_004 | `HomePageTests#VerifyThatNextDoesNotShowOtherCategoriesWhileCategoryIsSelected` | ✅ |
| CAT-05 | Reload clears the category | Low | documented | TC_CAT_005 | `HomePageTests#VerifyThatReloadAfterSelectingCategoryShowsAllProducts` | ✅ |
| CAT-06 | Sidebar shows the three categories | Low | observed | TC_CAT_006 | `HomePageTests#VerifyThatCategoriesListShowsThreeCategories` | ✅ |
| CAT-07 | Clicking the CATEGORIES header shows all products again | Low | observed | TC_CAT_007 | `HomePageTests#VerifyThatClickingCategoriesHeaderShowsAllProductsAgain` | ✅ |
| LIST-01 | First page shows the first 9 products | Medium | observed | TC_LIST_001, TC_NAV_006 | `HomePageTests#VerifyThatFirstPageShowsFirstNineProducts`<br>`HomePageTests#VerifyThatHomePageListsProductsWithNamePriceAndDescription` | ✅ |
| LIST-02 | Card shows image, title link, price and description | Medium | observed | TC_NAV_006 | `HomePageTests#VerifyThatHomePageListsProductsWithNamePriceAndDescription` | ✅ |
| LIST-03 | Next shows the other 6 products | Medium | observed | TC_LIST_002 | `HomePageTests#VerifyThatNextShowsTheRemainingSixProducts` | ✅ |
| LIST-04 | Previous restores page 1 | Medium | observed | TC_LIST_003 | `HomePageTests#VerifyThatPreviousFromSecondPageReturnsTheOriginalFirstPage` | ✅ |
| LIST-05 | Next hidden on the last page | Medium | observed | TC_LIST_004 | `HomePageTests#VerifyThatNextIsHiddenOnTheLastPage` | ✅ |
| LIST-06 | Every product appears once | Medium | observed | TC_LIST_005 | `HomePageTests#VerifyThatEveryProductAppearsExactlyOnceAcrossBothPages` | ✅ |
| LIST-07 | Previous on page 1 | Low | documented | TC_LIST_006 | `HomePageTests#VerifyThatPreviousOnTheFirstPageKeepsTheFirstPage` | ✅ |
| LIST-08 | Product title opens the details page | Medium | observed | TC_LIST_007 | `HomePageTests#VerifyThatProductTitleLinkOpensItsDetailsPage` | ✅ |
| LIST-09 | Product image opens the details page: on opening, after Next and after Previous | Medium | observed | TC_LIST_009, TC_LIST_010 | `HomePageTests#VerifyThatProductImageOpensItsDetailsPageOnTheFirstPage`<br>`HomePageTests#VerifyThatProductImageOpensItsDetailsPageOnTheSecondPage` | ⚠️ GAP_019 |
| LIST-10 | Carousel arrows change the slide | Low | observed | TC_LIST_008 | none | ✅ |
| LIST-11 | Carousel indicators and automatic rotation | Low | observed | TC_LIST_011, TC_LIST_012 | `HomePageTests#VerifyThatCarouselIndicatorShowsItsSlide`<br>`HomePageTests#VerifyThatCarouselChangesSlidesByItself` | ✅ |
| PROD-01 | Name, price, description, image, Add to cart | Medium | observed | TC_PROD_001 | `ProductPageTests#VerifyThatProductPageShowsNamePriceDescriptionAndAddToCart` | ✅ |
| PROD-02 | Details price equals listing price | High | observed | TC_PROD_002 | `ProductPageTests#VerifyThatDetailsPriceMatchesListingPrice` | ✅ |
| PROD-03 | First and last valid ids | Medium | documented | TC_PROD_003 | `ProductPageTests#VerifyThatFirstAndLastProductIdsOpenValidProductPages` | ✅ |
| PROD-04 | Unknown numeric id | Medium | observed | TC_PROD_004 | `ProductPageTests#VerifyThatOutOfRangeProductIdShowsNotFoundState` | ✅ |
| PROD-05 | Non-numeric id | Low | documented | TC_PROD_005 | `ProductPageTests#VerifyThatNonNumericProductIdShowsNotFoundState` | ✅ |
| PROD-06 | Back returns to the listing | Low | observed | TC_PROD_006 | `ProductPageTests#VerifyThatBrowserBackFromProductPageReturnsToListing` | ✅ |
| ADD-01 | Guest adds a product | High | observed | TC_ADD_001 | `CartPageTests#VerifyThatGuestCanAddProductToTheCart` | ✅ |
| ADD-02 | Guest sees the alert `Product added` | Medium | observed | TC_ADD_002 | `CartPageTests#VerifyThatAddingProductShowsProductAddedAlert` | ✅ |
| ADD-03 | Same product twice gives two rows | Medium | observed | TC_ADD_003 | `CartPageTests#VerifyThatAddingSameProductTwiceCreatesTwoCartRows` | ✅ |
| ADD-04 | Products of different categories together | Medium | documented | TC_ADD_004 | `CartPageTests#VerifyThatProductsFromDifferentCategoriesCanBeAddedTogether` | ✅ |
| ADD-05 | Logged-in user adds a product | High | observed | TC_ADD_005 | `CartPageTests#VerifyThatLoggedInUserCanAddProductToTheirCart` | ✅ |
| ADD-06 | Cart name and price equal the product page | High | observed | TC_ADD_006 | `CartPageTests#VerifyThatCartRowShowsSameNameAndPriceAsProductPage` | ✅ |
| ADD-07 | Guest cart and user cart stay separate | High | observed | TC_ADD_007 | `CartPageTests#VerifyThatGuestCartIsKeptSeparateFromUserCart` | ✅ |
| ADD-08 | Logged-in alert text (`Product added.`) | Low | observed | TC_ADD_009 | `CartPageTests#VerifyThatLoggedInUserSeesTheSameProductAddedAlertAsGuests` | ✅ |
| ADD-09 | A guest who enters on a product or cart link has a private cart | High | observed | TC_ADD_008, TC_ADD_010 | `CartPageTests#VerifyThatGuestEnteringOnProductOrCartLinkGetsTheirOwnCart`<br>`CartPageTests#VerifyThatGuestOpeningCartLinkDirectlyLoadsTheirOwnCart` | ✅ |
| CART-01 | Cart lists the added products | High | observed | TC_CART_001 | `CartPageTests#VerifyThatCartListsAddedProductsWithTitleAndPrice` | ✅ |
| CART-02 | Total equals the sum of rows | High | observed | TC_CART_002 | `CartPageTests#VerifyThatCartTotalEqualsSumOfRowPrices` | ✅ |
| CART-03 | Guest deletes a product, total updated | High | observed | TC_CART_003 | `CartPageTests#VerifyThatDeletingProductRemovesItsRowAndUpdatesTotal` | ✅ |
| CART-04 | Delete one of two identical rows | Medium | observed | TC_CART_004 | `CartPageTests#VerifyThatDeletingOneOfTwoIdenticalProductsRemovesOnlyOneRow` | ✅ |
| CART-05 | Delete the last product | Medium | documented | TC_CART_005 | `CartPageTests#VerifyThatDeletingTheLastProductEmptiesTheCart` | ✅ |
| CART-06 | Guest cart persists after reload | High | observed | TC_CART_006 | `CartPageTests#VerifyThatCartContentsPersistAfterReload` | ✅ |
| CART-07 | Empty cart state | Low | observed | TC_CART_007 | `CartPageTests#VerifyThatEmptyCartShowsNoRowsAndTotalZero` | ✅ |
| CART-08 | User cart persists after logout and login | High | observed | TC_CART_008 | `CartPageTests#VerifyThatLoggedInUserCartPersistsAfterLoggingOutAndInAgain` | ✅ |
| CART-09 | Headings and columns | Low | observed | TC_CART_009 | `CartPageTests#VerifyThatCartPageShowsExpectedHeadingsAndColumns` | ✅ |
| CART-10 | Logged-in user deletes a product | High | observed | TC_CART_010 | `CartPageTests#VerifyThatLoggedInUserCanDeleteProductFromTheirCart` | ✅ |
| CART-11 | Cart and order amount when a product can't be loaded (new) | High | observed | none | none | ❌ GAP_018 |
| ORDER-01 | Guest places an order | High | observed | TC_ORDER_001 | `PlaceOrderPageTests#VerifyThatGuestCanPlaceOrderWithAllFieldsFilled` | ✅ |
| ORDER-02 | Confirmation shows id, amount, card and name | High | observed | TC_ORDER_002 | `PlaceOrderPageTests#VerifyThatConfirmationShowsOrderAmountCardNumberAndName` | ✅ |
| ORDER-03 | Cart emptied and redirect home after OK | High | observed | TC_ORDER_003 | `PlaceOrderPageTests#VerifyThatCartIsEmptiedAndUserIsRedirectedHomeAfterOk` | ✅ |
| ORDER-04 | Modal total equals cart total | High | observed | TC_ORDER_004 | `PlaceOrderPageTests#VerifyThatOrderModalTotalEqualsCartTotal` | ✅ |
| ORDER-05 | Empty Name and/or Credit card rejected | High | observed | TC_ORDER_005 | `PlaceOrderPageTests#VerifyThatPurchaseIsRejectedWhenRequiredFieldIsEmpty` | ✅ |
| ORDER-06 | Country, City, Month, Year are optional | Medium | observed | TC_ORDER_006 | `PlaceOrderPageTests#VerifyThatOrderIsPlacedWithOnlyNameAndCreditCardFilled` | ✅ |
| ORDER-07 | Whitespace-only Name and card | High | documented | TC_ORDER_007 | `PlaceOrderPageTests#VerifyThatPurchaseIsRejectedWhenNameAndCreditCardContainOnlySpaces` | ✅ |
| ORDER-08 | Invalid card number | High | observed | TC_ORDER_008 | `PlaceOrderPageTests#VerifyThatPurchaseIsRejectedForInvalidCardNumber` | ✅ |
| ORDER-09 | Invalid month or year | Medium | observed | TC_ORDER_009 | `PlaceOrderPageTests#VerifyThatPurchaseIsRejectedForInvalidExpiryMonthOrYear` | ✅ |
| ORDER-10 | Order with an empty cart | High | observed | TC_ORDER_010 | `PlaceOrderPageTests#VerifyThatOrderCannotBePlacedWithEmptyCart` | ✅ |
| ORDER-11 | Confirmation date is today | Medium | observed | TC_ORDER_011 | `PlaceOrderPageTests#VerifyThatConfirmationDateEqualsTodaysDate` | ✅ |
| ORDER-12 | Close keeps the cart unchanged | Medium | documented | TC_ORDER_012 | `PlaceOrderPageTests#VerifyThatClosingOrderModalKeepsCartUnchanged` | ✅ |
| ORDER-13 | x icon closes the modal and keeps the cart | Low | observed | TC_ORDER_012 | `PlaceOrderPageTests#VerifyThatClosingOrderModalKeepsCartUnchanged` | ✅ |
| ORDER-14 | Logged-in user places an order | High | observed | TC_ORDER_013 | `PlaceOrderPageTests#VerifyThatLoggedInUserCanPlaceOrder` | ✅ |
| ORDER-15 | Special characters in Name shown as text | Low | documented | TC_ORDER_014 | `PlaceOrderPageTests#VerifyThatSpecialCharactersInNameAreDisplayedLiterallyInConfirmation` | ✅ |
| ORDER-16 | Modal fields and buttons | Low | observed | TC_ORDER_015 | `PlaceOrderPageTests#VerifyThatPlaceOrderModalShowsExpectedFields` | ✅ |
| ORDER-17 | Total text must not be a label of the Name field | Low | observed | TC_ORDER_017 | `PlaceOrderPageTests#VerifyThatOrderNameFieldIsLabelledOnlyName` | ✅ |
| ORDER-18 | OK clicked as soon as the confirmation appears | Medium | observed | TC_ORDER_016 | `PlaceOrderPageTests#VerifyThatClickingOkImmediatelyAfterPurchaseReturnsToHomePage` | ✅ |
| ORDER-19 | Payment processing, order history, emails | Medium | documented | none | none | ➖ `place-order.md`: "Real payment processing (demo site, no gateway), order history (no UI), emails" |
| ORDER-20 | Typed name and card number after closing the modal (new) | Low | observed | none | none | ❌ GAP_020 |
| CONTACT-01 | Message with all fields filled is sent | Medium | documented | TC_CONTACT_001 | `ContactPageTests#VerifyThatMessageWithAllFieldsFilledIsSent` | ✅ |
| CONTACT-02 | Form is cleared after sending | Low | documented | TC_CONTACT_002 | `ContactPageTests#VerifyThatContactFormIsClearedAfterSending` | ✅ |
| CONTACT-03 | All fields empty | Medium | observed | TC_CONTACT_003 | `ContactPageTests#VerifyThatSendingWithAllFieldsEmptyIsRejected` | ✅ |
| CONTACT-04 | Invalid email format | Medium | documented | TC_CONTACT_004 | `ContactPageTests#VerifyThatInvalidEmailFormatIsRejected` | ✅ |
| CONTACT-05 | Special characters and Unicode | Low | documented | TC_CONTACT_005 | `ContactPageTests#VerifyThatSpecialCharactersAndUnicodeAreAcceptedInNameAndMessage` | ✅ |
| CONTACT-06 | Close and x do not send | Low | observed | TC_CONTACT_006 | `ContactPageTests#VerifyThatContactModalClosesWithoutSending` | ✅ |
| CONTACT-07 | Labelled fields | Low | observed | TC_CONTACT_007 | `ContactPageTests#VerifyThatContactModalShowsExpectedLabelledFields` | ✅ |
| CONTACT-08 | The message is sent to the server | Medium | documented | TC_CONTACT_008 | `ContactPageTests#VerifyThatContactMessageIsSentToTheServer` | ✅ |
| ABOUT-01 | Modal opens with a video player | Medium | observed | TC_ABOUT_001 | `AboutUsPageTests#VerifyThatAboutUsOpensModalWithVideoPlayer` | ✅ |
| ABOUT-02 | Video plays | Low | observed | TC_ABOUT_002 | none | ✅ |
| ABOUT-03 | Close and x close the modal | Low | observed | TC_ABOUT_003 | `AboutUsPageTests#VerifyThatAboutUsModalClosesWithCloseControl` | ✅ |
| ABOUT-04 | Video stops when the modal closes | Low | documented | TC_ABOUT_004 | none | ✅ |
| E2E-01 | New user signs up, logs in, buys from every category, logs out | High | documented | TC_E2E_001 | `EndToEndTests#VerifyThatNewUserCanSignUpBuyProductsFromEveryCategoryAndLogOut` | ✅ |

## 7. Not verified

- **How often a cart product fails to load for real visitors:** the failure in GAP_018 was simulated. That it happens under parallel load comes from a comment in `CartPage`.
- **Real phones, touch, the on-screen keyboard, landscape and other sizes:** only a 390×844 desktop Chromium window was used.
- **Other browsers:** only Chromium was used.
- **A login that really expires:** the reply for an expired login was read in the scripts. The invalid login was tried on all three pages.
- **Contact request:** that nothing is sent was read again in the scripts. BUG_DEMOBLAZE_021 says it was checked on the network; this review did not repeat that.
- **Video playback and sound:** the player started, but showed `Loaded: 0.00%` in headless mode. Needs a headed check.
- **The shared guest cart:** not opened, changed or ordered from. BUG_DEMOBLAZE_016 relies on the first review's evidence and on the current scripts.
- **Whether the tests pass:** no test was run for this review.
- **`documented` items in the matrix:** taken from the project's documents and not repeated on the site.

Data created in this review: none. No account, cart item, order or contact message was created, and `fady123` was not used.
