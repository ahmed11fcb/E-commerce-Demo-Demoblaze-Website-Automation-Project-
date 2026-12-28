# Execution Priority: demoblaze

## 1. Summary

- **Date:** 2026-12-24
- **Scope:** whole site, all 132 cases in `test-cases/demoblaze/`
- **Change given:** none, so this is a general regression ranking. Naming the changed features will sharpen it.
- **Time budget given:** none
- **Earlier version of this report:** 2026-12-24, before BUG_DEMOBLAZE_029 was logged. Changes since then:
  - No case changed tier. TC_ORDER_003 went from score 16 to 12, because its earlier failure is now a logged, open bug. It stays in P1 by user decision (section 9) and moves from rank 1 to rank 10.
  - TC_ORDER_020 is new and is listed under known defects.
  - BUG_DEMOBLAZE_029 changes no other score: place order already had its point for open defects.

| Tier | Use | Cases | Automated | Manual |
|---|---|---|---|---|
| P1 | First, on every build. A failure stops the release | 13 | 13 | 0 |
| P2 | Every release candidate | 19 | 19 | 0 |
| P3 | Full regression | 32 | 32 | 0 |
| P4 | When time allows | 32 | 29 | 3 |
| Known defects | After a fix, as a retest | 36 | 36 | 0 |
| **Total** | | **132** | **129** | **3** |

**A green P1 run doesn't mean the shop is safe to take orders.** Open defects already let through empty orders, orders without valid payment details, shared guest carts and totals that are too low (section 4, impact 5).

| Evidence | Date | Used for |
|---|---|---|
| Test-case files | 2026-12-22 to 2026-12-24 | Expected results, impact |
| `exploration-report.md` | 2026-12-22, defects added until 2026-12-24 | Open defects |
| `coverage-report.md` | 2026-12-24, older than 8 of the cases | Tests that check less than their case. Its gaps GAP_017 to GAP_020 now have cases |
| Test source | read 2026-12-24 | Links between cases and tests |
| Full run plus a rerun of `SignupPageTests` | 2026-12-24, 15:49 to 15:55 | Results and test times in this report. Every case in P1 to P4 with a test passed; all known-bug tests that existed then failed. These results were recorded for the previous ranking and are no longer in `target/allure-results` |
| P1 run | 2026-12-24, 16:52 to 16:53 | 17 runs, 0 failures. The only run now in `target/allure-results` |
| Allure history | 2026-12-22 to 2026-12-24 | Earlier failures |

**How to read the scores:** risk = impact × likelihood, both 1 to 5. With no change given, likelihood never gets the +2 for changed features. Almost every feature has an open defect, so impact and complexity decide most of the order.

## 2. Risk by feature

Bug numbers are short for `BUG_DEMOBLAZE_<number>`.

| Feature | Highest score | Open defects | Main reason |
|---|---|---|---|
| End-to-end journey | 15 | none of its own; the order step has BUG_001 to 004 | One failure here means a new customer can't sign up, buy or log out |
| Place order | 15 | BUG_001 to 004, 012, 018, 024, 028, 029 | Money: amount, total and required details; also has the most open defects |
| Cart | 15 | BUG_015, 025 | The cart total becomes the order amount |
| Add to cart | 15 | BUG_016, 019 | Price carried into the cart, and whose cart it is |
| Sign up | 15 | BUG_007, 008, 010, 028 | Existing accounts must not be overwritten |
| Log in / Log out | 12 | BUG_013, 020, 027 | Access to accounts and to the user's cart |
| Product details | 12 | BUG_011, 014 | Price shown to the customer |
| Navigation | 9 | BUG_022 to 024, 026 | Reaching the products and the cart |
| Product listing | 8 | BUG_005, 017 | Reaching the product page |
| Categories | 6 | BUG_006 | Finding products; Home and the full list are a workaround |
| Contact | 4 | BUG_009, 012, 021 | The form is not sent at all today, so its passing tests say little |
| About us | 2 | none | Information only, no open defect |

## 3. Execution order

Known-bug cases are in section 4. Bold text names a rule that overrides the score.

| Rank | Test case | Title | Impact | Likelihood | Score | Tier | Reason | Automated test |
|---|---|---|---|---|---|---|---|---|
| 1 | TC_E2E_001 | Verify that a new user can sign up, buy one product from every category and log out | 5 | 3 | 15 | P1 | Buys as a new user; checks cart rows, total 1550, amount and logout. Likelihood: +1 BUG_001 to 004 in its order step; +1 complex (every flow in one journey). **Core path: end-to-end journey.** | `EndToEndTests#VerifyThatNewUserCanSignUpBuyProductsFromEveryCategoryAndLogOut` |
| 2 | TC_ORDER_002 | Verify that the confirmation shows the order amount, card number and name entered | 5 | 3 | 15 | P1 | Confirmed amount, card and name are the customer's order. Likelihood: +1 BUG_001 to 004, 012, 018, 024, 028, 029; +1 complex (cart total plus cart-emptying request). **Core path: purchase.** | `PlaceOrderPageTests#VerifyThatConfirmationShowsOrderAmountCardNumberAndName` |
| 3 | TC_ORDER_004 | Verify that the order modal total equals the cart total | 5 | 3 | 15 | P1 | Customer would be shown a wrong order total. Likelihood: +1 BUG_001 to 004, 012, 018, 024, 028, 029; +1 complex (sum of two products carried from cart to form). | `PlaceOrderPageTests#VerifyThatOrderModalTotalEqualsCartTotal` |
| 4 | TC_ORDER_013 | Verify that a logged-in user can place an order | 5 | 3 | 15 | P1 | Logged-in users could not buy, or their cart would not empty. Likelihood: +1 BUG_001 to 004, 012, 018, 024, 028, 029; +1 complex (login combined with cart and order). | `PlaceOrderPageTests#VerifyThatLoggedInUserCanPlaceOrder` |
| 5 | TC_CART_002 | Verify that the cart total equals the sum of the row prices | 5 | 3 | 15 | P1 | The total is what the customer orders for. Likelihood: +1 BUG_015, 025; +1 complex (calculation over several rows). **Core path: cart total.** | `CartPageTests#VerifyThatCartTotalEqualsSumOfRowPrices` |
| 6 | TC_CART_003 | Verify that deleting a product removes its row and updates the total | 5 | 3 | 15 | P1 | A wrong total after a delete goes into the order. Likelihood: +1 BUG_015, 025; +1 complex (delete, saved cart and new total). | `CartPageTests#VerifyThatDeletingProductRemovesItsRowAndUpdatesTotal` |
| 7 | TC_CART_011 | Verify that logging in on the cart page replaces the guest cart with the user's cart | 5 | 3 | 15 | P1 | Wrong person's products and total would be shown and ordered. Likelihood: +1 BUG_015, 025; +1 complex (login combined with cart). | `CartPageTests#VerifyThatLoggingInOnCartPageReplacesGuestCartWithUserCart` |
| 8 | TC_ADD_006 | Verify that the cart row shows the same name and price as the product page | 5 | 3 | 15 | P1 | Customer would be charged another price than shown. Likelihood: +1 BUG_016, 019; +1 complex (price carried from product page to cart). | `CartPageTests#VerifyThatCartRowShowsSameNameAndPriceAsProductPage` |
| 9 | TC_SIGNUP_003 | Verify that sign up is rejected when the username already exists | 5 | 3 | 15 | P1 | An existing account could be taken over by overwriting its password. Likelihood: +1 BUG_007, 008, 010, 028; +1 complex (sign up combined with login). | `SignupPageTests#VerifyThatSignUpIsRejectedWhenUsernameAlreadyExists`<br>`SignupPageTests#VerifyThatRejectedSignUpDoesNotChangeExistingUserPassword` |
| 10 | TC_ORDER_003 | Verify that the cart is emptied and the user is redirected home after OK | 4 | 3 | 12 | P1 | Bought items left in the cart can be ordered twice. Likelihood: +1 BUG_001 to 004, 012, 018, 024, 028, 029; +1 complex (order, redirect and saved cart). **User decision (2026-12-24): stays in P1; the score alone gives P2.** | `PlaceOrderPageTests#VerifyThatCartIsEmptiedAndUserIsRedirectedHomeAfterOk` |
| 11 | TC_ADD_001 | Verify that a guest can add a product to the cart | 4 | 3 | 12 | P1 | Guests cannot fill a cart. Likelihood: +1 BUG_016, 019; +1 complex (product page, saved cart and total). **Core path: add to cart.** | `CartPageTests#VerifyThatGuestCanAddProductToTheCart` |
| 12 | TC_LOGIN_001 | Verify that user can log in with valid credentials | 4 | 3 | 12 | P1 | Nobody can log in. Likelihood: +1 BUG_013, 020; +1 complex (login request plus saved login). **Core path: log in.** | `LoginPageTests#VerifyThatUserCanLoginWithValidCredentials` |
| 13 | TC_SIGNUP_001 | Verify that a guest can sign up with a new unique username and password | 4 | 2 | 8 | P1 | No new accounts. Likelihood: +1 BUG_007, 008, 010, 028. **Core path: sign up.** | `SignupPageTests#VerifyThatGuestCanSignUpWithNewUniqueUsernameAndPassword` |
| 14 | TC_ORDER_001 | Verify that a guest can place an order with all fields filled | 5 | 3 | 15 | P2 | A guest cannot buy if it breaks. Likelihood: +1 BUG_001 to 004, 012, 018, 024, 028, 029; +1 complex (cart total plus cart-emptying request). **Moved down one tier: TC_ORDER_002 makes the same purchase and also checks the amount.** | `PlaceOrderPageTests#VerifyThatGuestCanPlaceOrderWithAllFieldsFilled` |
| 15 | TC_ORDER_006 | Verify that an order is placed with only Name and Credit card filled | 5 | 3 | 15 | P2 | Required-fields-only purchase and its amount. Likelihood: +1 BUG_001 to 004, 012, 018, 024, 028, 029; +1 complex (cart total plus cart-emptying request). **Moved down one tier: TC_ORDER_002 fills in the same two fields and checks more.** | `PlaceOrderPageTests#VerifyThatOrderIsPlacedWithOnlyNameAndCreditCardFilled` |
| 16 | TC_ADD_007 | Verify that the guest cart is kept separate from the user cart | 5 | 3 | 15 | P2 | Guest products would end up in a user's cart. Likelihood: +1 BUG_016, 019; +1 complex (login combined with cart). **Moved down one tier: TC_CART_011 checks the same separation with products in both carts, plus the total.** | `CartPageTests#VerifyThatGuestCartIsKeptSeparateFromUserCart` |
| 17 | TC_CART_001 | Verify that the cart lists added products with title and price | 4 | 3 | 12 | P2 | Products missing or listed with a wrong price. Likelihood: +1 BUG_015, 025; +1 complex (one request per product). | `CartPageTests#VerifyThatCartListsAddedProductsWithTitleAndPrice` |
| 18 | TC_CART_006 | Verify that the cart contents persist after reload | 4 | 3 | 12 | P2 | Customers lose their cart on reload. Likelihood: +1 BUG_015, 025; +1 complex (saved cart). | `CartPageTests#VerifyThatCartContentsPersistAfterReload` |
| 19 | TC_CART_008 | Verify that a logged-in user's cart persists after logging out and in again | 4 | 3 | 12 | P2 | Users lose their cart after logging in again. Likelihood: +1 BUG_015, 025; +1 complex (login combined with saved cart). | `CartPageTests#VerifyThatLoggedInUserCartPersistsAfterLoggingOutAndInAgain` |
| 20 | TC_CART_010 | Verify that a logged-in user can delete a product from their cart | 4 | 3 | 12 | P2 | Logged-in users cannot remove products for good. Likelihood: +1 BUG_015, 025; +1 complex (login combined with cart delete). | `CartPageTests#VerifyThatLoggedInUserCanDeleteProductFromTheirCart` |
| 21 | TC_ADD_005 | Verify that a logged-in user can add a product to their cart | 4 | 3 | 12 | P2 | Logged-in users cannot fill a cart. Likelihood: +1 BUG_016, 019; +1 complex (login combined with cart). | `CartPageTests#VerifyThatLoggedInUserCanAddProductToTheirCart` |
| 22 | TC_LOGIN_007 | Verify that the login session persists after page reload | 4 | 3 | 12 | P2 | Users are logged out on every page load. Likelihood: +1 BUG_013, 020; +1 complex (saved login). | `LoginPageTests#VerifyThatLoginSessionPersistsAfterPageReload` |
| 23 | TC_LOGIN_008 | Verify that the login session persists when navigating to the cart page | 4 | 3 | 12 | P2 | User would be a guest on the cart page. Likelihood: +1 BUG_013, 020; +1 complex (saved login across pages). | `LoginPageTests#VerifyThatLoginSessionPersistsWhenNavigatingToCartPage` |
| 24 | TC_LOGIN_013 | Verify that a user can log in from the product page and the cart page | 4 | 3 | 12 | P2 | Customers cannot log in where they buy; those pages have their own copy of the code. Likelihood: +1 BUG_013, 020; +1 complex (login on two other pages, saved login). | `LoginPageTests#VerifyThatUserCanLogInFromProductAndCartPages` |
| 25 | TC_LOGOUT_001 | Verify that a logged-in user can log out | 4 | 3 | 12 | P2 | Account stays open on a shared computer. Likelihood: +1 BUG_013, 020; +1 complex (saved login removed). | `LoginPageTests#VerifyThatLoggedInUserCanLogOut` |
| 26 | TC_LOGOUT_002 | Verify that the user stays logged out after browser back and reload | 4 | 3 | 12 | P2 | Account reopens with Back on a shared computer. Likelihood: +1 BUG_013, 020; +1 complex (saved login across pages). | `LoginPageTests#VerifyThatUserStaysLoggedOutAfterBrowserBackAndReload` |
| 27 | TC_SIGNUP_002 | Verify that a newly signed-up user can log in with the same credentials | 4 | 3 | 12 | P2 | New accounts cannot be used. Likelihood: +1 BUG_007, 008, 010, 028; +1 complex (sign up combined with login). | `SignupPageTests#VerifyThatNewlySignedUpUserCanLogInWithSameCredentials` |
| 28 | TC_SIGNUP_016 | Verify that a guest can sign up from the product page and the cart page | 4 | 3 | 12 | P2 | Customers cannot sign up where they buy; those pages have their own copy of the code. Likelihood: +1 BUG_007, 008, 010, 028; +1 complex (sign up on two other pages). | `SignupPageTests#VerifyThatGuestCanSignUpFromProductAndCartPages` |
| 29 | TC_PROD_002 | Verify that the price on the details page matches the listing price | 4 | 3 | 12 | P2 | Listed price differs from the product page for all customers. Likelihood: +1 BUG_011, 014; +1 complex (price compared across two pages). | `ProductPageTests#VerifyThatDetailsPriceMatchesListingPrice` |
| 30 | TC_ORDER_005 | Verify that purchase is rejected when a required field is empty | 5 | 2 | 10 | P2 | An order without a name or card would be accepted. Likelihood: +1 BUG_001 to 004, 012, 018, 024, 028, 029. | `PlaceOrderPageTests#VerifyThatPurchaseIsRejectedWhenRequiredFieldIsEmpty` |
| 31 | TC_LOGIN_002 | Verify that login is rejected with invalid credentials | 5 | 2 | 10 | P2 | Login bypass: wrong password or unknown user let in. Likelihood: +1 BUG_013, 020. | `LoginPageTests#VerifyThatUserCannotLoginWithInvalidCredentials` |
| 32 | TC_LOGIN_006 | Verify that injection-like input is treated as plain text | 5 | 2 | 10 | P2 | Login bypass through injected text. Likelihood: +1 BUG_013, 020. | `LoginPageTests#VerifyThatInjectionLikeInputIsTreatedAsPlainText` |
| 33 | TC_ADD_004 | Verify that products from different categories can be added together | 4 | 3 | 12 | P3 | Products from several categories in one cart. Likelihood: +1 BUG_016, 019; +1 complex (several products, saved cart and total). **Moved down one tier: TC_CART_002 also mixes categories (MacBook Pro, Apple monitor 24) and checks the total.** | `CartPageTests#VerifyThatProductsFromDifferentCategoriesCanBeAddedTogether` |
| 34 | TC_CART_004 | Verify that deleting one of two identical products removes only one row | 3 | 3 | 9 | P3 | Delete fails in a rare case: two identical rows. Likelihood: +1 BUG_015, 025; +1 complex (delete, saved cart and new total). | `CartPageTests#VerifyThatDeletingOneOfTwoIdenticalProductsRemovesOnlyOneRow` |
| 35 | TC_CART_005 | Verify that deleting the last product empties the cart | 3 | 3 | 9 | P3 | Delete fails in a rare case: the last row. Likelihood: +1 BUG_015, 025; +1 complex (delete and saved cart). | `CartPageTests#VerifyThatDeletingTheLastProductEmptiesTheCart` |
| 36 | TC_ADD_003 | Verify that adding the same product twice creates two cart rows | 3 | 3 | 9 | P3 | Add fails in a rarer case: same product twice. Likelihood: +1 BUG_016, 019; +1 complex (saved cart and total). | `CartPageTests#VerifyThatAddingSameProductTwiceCreatesTwoCartRows` |
| 37 | TC_LOGIN_016 | Verify that a user whose saved login is invalid can log in again | 3 | 3 | 9 | P3 | Rare case: user with a damaged login is locked out. Likelihood: +1 BUG_013, 020; +1 complex (saved login). | `LoginPageTests#VerifyThatUserWithInvalidSavedLoginCanLogInAgain` |
| 38 | TC_LOGIN_017 | Verify that a user whose login has expired is asked to log in again | 3 | 3 | 9 | P3 | Rare case: expired login; the server reply is simulated. Likelihood: +1 BUG_013, 020; +1 complex (saved login). | `LoginPageTests#VerifyThatUserWithExpiredLoginIsAskedToLogInAgain` |
| 39 | TC_SIGNUP_008 | Verify that a username with special characters and Unicode is stored and displayed literally | 3 | 3 | 9 | P3 | Typed HTML would be rendered in the navbar. Likelihood: +1 BUG_007, 008, 010, 028; +1 complex (stored at sign up, shown after login). | `SignupPageTests#VerifyThatUsernameWithSpecialCharactersAndUnicodeIsDisplayedLiterally` |
| 40 | TC_PROD_001 | Verify that the product page shows the name, price, description and Add to cart | 4 | 2 | 8 | P3 | No price or Add to cart button to buy with. Likelihood: +1 BUG_011, 014. | `ProductPageTests#VerifyThatProductPageShowsNamePriceDescriptionAndAddToCart` |
| 41 | TC_NAV_004 | Verify that the Cart link opens the cart page | 4 | 2 | 8 | P3 | The normal way to the cart is lost. Likelihood: +1 BUG_022 to 024. | `HomePageTests#VerifyThatCartLinkOpensCartPage` |
| 42 | TC_NAV_006 | Verify that the home page lists products with name, price and description | 4 | 2 | 8 | P3 | Nothing to buy on the home page. Likelihood: +1 BUG_022 to 024. | `HomePageTests#VerifyThatHomePageListsProductsWithNamePriceAndDescription` |
| 43 | TC_NAV_011 | Verify that a guest can open the menu and reach the cart on a phone-size screen | 4 | 2 | 8 | P3 | Phone users cannot reach the cart. Likelihood: +1 BUG_022 to 024. | `HomePageTests#VerifyThatGuestCanReachTheCartOnPhoneSizeScreen` |
| 44 | TC_LIST_007 | Verify that a product title link opens its details page | 4 | 2 | 8 | P3 | The title link is the main way to a product. Likelihood: +1 BUG_005, 017. | `HomePageTests#VerifyThatProductTitleLinkOpensItsDetailsPage` |
| 45 | TC_ORDER_012 | Verify that closing the order modal keeps the cart unchanged | 3 | 2 | 6 | P3 | Cancelling the order must not order or change the cart. Likelihood: +1 BUG_001 to 004, 012, 018, 024, 028, 029. | `PlaceOrderPageTests#VerifyThatClosingOrderModalKeepsCartUnchanged` |
| 46 | TC_ORDER_014 | Verify that special characters in Name are displayed literally in the confirmation | 3 | 2 | 6 | P3 | Typed HTML would be rendered in the confirmation. Likelihood: +1 BUG_001 to 004, 012, 018, 024, 028, 029. | `PlaceOrderPageTests#VerifyThatSpecialCharactersInNameAreDisplayedLiterallyInConfirmation` |
| 47 | TC_ADD_002 | Verify that adding a product shows the Product added alert | 3 | 2 | 6 | P3 | Only the alert text; the add itself is TC_ADD_001. Likelihood: +1 BUG_016, 019. | `CartPageTests#VerifyThatAddingProductShowsProductAddedAlert` |
| 48 | TC_LOGIN_003 | Verify that login is rejected when a required field is empty | 3 | 2 | 6 | P3 | Validation message for empty fields. Likelihood: +1 BUG_013, 020. | `LoginPageTests#VerifyThatLoginIsRejectedWhenRequiredFieldIsEmpty` |
| 49 | TC_LOGIN_004 | Verify that the password is case and whitespace sensitive | 3 | 2 | 6 | P3 | Password with an extra space accepted; a really wrong one is TC_LOGIN_002. Likelihood: +1 BUG_013, 020. | `LoginPageTests#VerifyThatPasswordIsWhitespaceSensitive` |
| 50 | TC_LOGIN_009 | Verify that the password field is masked | 3 | 2 | 6 | P3 | Password readable on the screen. Likelihood: +1 BUG_013, 020. | `LoginPageTests#VerifyThatLoginPasswordFieldIsMasked` |
| 51 | TC_LOGIN_014 | Verify that login is rejected when the password differs only by letter case | 3 | 2 | 6 | P3 | Password accepted in the wrong letter case; a really wrong one is TC_LOGIN_002. Likelihood: +1 BUG_013, 020. | `LoginPageTests#VerifyThatLoginIsRejectedWhenPasswordDiffersOnlyByLetterCase` |
| 52 | TC_SIGNUP_004 | Verify that sign up is rejected when a required field is empty | 3 | 2 | 6 | P3 | Validation message; account without a password. Likelihood: +1 BUG_007, 008, 010, 028. | `SignupPageTests#VerifyThatSignUpIsRejectedWhenRequiredFieldIsEmpty`<br>`SignupPageTests#VerifyThatSignUpRejectedForEmptyPasswordCreatesNoAccount` |
| 53 | TC_SIGNUP_013 | Verify that the password field is masked | 3 | 2 | 6 | P3 | Password readable on the screen. Likelihood: +1 BUG_007, 008, 010, 028. | `SignupPageTests#VerifyThatSignUpPasswordFieldIsMasked` |
| 54 | TC_PROD_003 | Verify that the first and last product ids open valid product pages | 3 | 2 | 6 | P3 | First and last product page fail. Likelihood: +1 BUG_011, 014. | `ProductPageTests#VerifyThatFirstAndLastProductIdsOpenValidProductPages` |
| 55 | TC_NAV_001 | Verify that the navbar shows the guest links when logged out | 3 | 2 | 6 | P3 | Guests cannot see Log in, Sign up or Cart. Likelihood: +1 BUG_022 to 024. | `HomePageTests#VerifyThatNavbarShowsGuestLinksWhenLoggedOut` |
| 56 | TC_NAV_003 | Verify that each navbar page link opens the correct page | 3 | 2 | 6 | P3 | Home and logo links fail. Likelihood: +1 BUG_022 to 024. | `HomePageTests#VerifyThatNavbarPageLinkOpensHomePage` |
| 57 | TC_NAV_005 | Verify that each navbar modal link opens the correct modal | 3 | 2 | 6 | P3 | A navbar form does not open. Likelihood: +1 BUG_022 to 024. | `HomePageTests#VerifyThatNavbarModalLinkOpensTheCorrectModal` |
| 58 | TC_LIST_001 | Verify that the first page shows the first 9 products | 3 | 2 | 6 | P3 | Wrong products on page 1; empty page is TC_NAV_006. Likelihood: +1 BUG_005, 017. | `HomePageTests#VerifyThatFirstPageShowsFirstNineProducts` |
| 59 | TC_LIST_002 | Verify that Next shows the remaining 6 products | 3 | 2 | 6 | P3 | 6 of 15 products reachable only by category. Likelihood: +1 BUG_005, 017. | `HomePageTests#VerifyThatNextShowsTheRemainingSixProducts` |
| 60 | TC_CAT_001 | Verify that selecting a category shows only that category's products | 3 | 2 | 6 | P3 | Category filter shows wrong products. Likelihood: +1 BUG_006. | `HomePageTests#VerifyThatSelectingCategoryShowsOnlyThatCategoryProducts` |
| 61 | TC_CAT_002 | Verify that switching between categories replaces the product list | 3 | 2 | 6 | P3 | Old products stay after a category change. Likelihood: +1 BUG_006. | `HomePageTests#VerifyThatSwitchingCategoriesReplacesTheProductList` |
| 62 | TC_CAT_003 | Verify that product prices in a category match the catalogue | 3 | 2 | 6 | P3 | Wrong price on a card; the cart price is TC_ADD_006. Likelihood: +1 BUG_006. | `HomePageTests#VerifyThatProductPriceInCategoryMatchesCatalogue` |
| 63 | TC_NAV_009 | Verify that a contact message can be sent from the product page and the cart page | 2 | 3 | 6 | P3 | Checks only the alert; BUG_021 says nothing is sent anyway. Likelihood: +1 BUG_022 to 024; +1 complex (contact form on two other pages). | `HomePageTests#VerifyThatContactMessageCanBeSentFromProductAndCartPages` |
| 64 | TC_NAV_010 | Verify that About us opens and closes on the product page and the cart page | 2 | 3 | 6 | P3 | Company video on other pages. Likelihood: +1 BUG_022 to 024; +1 complex (About us on two other pages). | `HomePageTests#VerifyThatAboutUsOpensAndClosesOnProductAndCartPages` |
| 65 | TC_NAV_002 | Verify that the navbar shows Log out and the welcome text when logged in | 3 | 3 | 9 | P4 | Navbar shows the wrong login state. Likelihood: +1 BUG_022 to 024; +1 complex (saved login). **Moved down one tier: TC_LOGIN_007 checks the welcome text and Log out after a reload, TC_LOGIN_001 the hidden links.** | `HomePageTests#VerifyThatNavbarShowsLogoutAndWelcomeTextWhenLoggedIn` |
| 66 | TC_LIST_005 | Verify that every product appears exactly once across both pages | 3 | 2 | 6 | P4 | A product is missing or doubled. Likelihood: +1 BUG_005, 017. **Moved down one tier: TC_LIST_001 and TC_LIST_002 check both lists exactly.** | `HomePageTests#VerifyThatEveryProductAppearsExactlyOnceAcrossBothPages` |
| 67 | TC_ORDER_015 | Verify that the Place order modal shows the expected fields | 2 | 2 | 4 | P4 | Checks titles, labels and empty fields; buying is covered by TC_ORDER_002. Likelihood: +1 BUG_001 to 004, 012, 018, 024, 028, 029. | `PlaceOrderPageTests#VerifyThatPlaceOrderModalShowsExpectedFields` |
| 68 | TC_LOGIN_005 | Verify that leading and trailing spaces in username are handled on login | 2 | 2 | 4 | P4 | Records today's answer to a padded username; the rule is still a [QUESTION]. Likelihood: +1 BUG_013, 020. | `LoginPageTests#VerifyThatUsernameWithLeadingAndTrailingSpacesIsNotFound` |
| 69 | TC_LOGIN_011 | Verify that the Log in modal closes with Close and with the x icon | 2 | 2 | 4 | P4 | Closing a form; reload is a workaround. Likelihood: +1 BUG_013, 020. | `LoginPageTests#VerifyThatLoginModalClosesWithCloseControl` |
| 70 | TC_LOGIN_012 | Verify that the Log in modal shows the expected fields and buttons | 2 | 2 | 4 | P4 | Labels and empty fields; login itself is TC_LOGIN_001. Likelihood: +1 BUG_013, 020. | `LoginPageTests#VerifyThatLoginModalShowsExpectedFieldsAndButtons` |
| 71 | TC_SIGNUP_009 | Verify that a 1-character password is accepted | 2 | 2 | 4 | P4 | Records today's password policy; still a [QUESTION]. Likelihood: +1 BUG_007, 008, 010, 028. | `SignupPageTests#VerifyThatOneCharacterPasswordIsAccepted` |
| 72 | TC_SIGNUP_010 | Verify that a very long username is handled | 2 | 2 | 4 | P4 | Records today's length limit; still a [QUESTION]. Likelihood: +1 BUG_007, 008, 010, 028. | `SignupPageTests#VerifyThatVeryLongUsernameIsHandled` |
| 73 | TC_SIGNUP_011 | Verify that sign up does not log the user in automatically | 2 | 2 | 4 | P4 | User state after sign up; easy to work around. Likelihood: +1 BUG_007, 008, 010, 028. | `SignupPageTests#VerifyThatSignUpDoesNotLogTheUserInAutomatically` |
| 74 | TC_SIGNUP_012 | Verify that the Sign up modal shows the expected fields and buttons | 2 | 2 | 4 | P4 | Labels and empty fields; sign up itself is TC_SIGNUP_001. Likelihood: +1 BUG_007, 008, 010, 028. | `SignupPageTests#VerifyThatSignUpModalShowsExpectedFieldsAndButtons` |
| 75 | TC_SIGNUP_014 | Verify that the Sign up modal closes with Close and with the x icon | 2 | 2 | 4 | P4 | Closing a form; reload is a workaround. Likelihood: +1 BUG_007, 008, 010, 028. | `SignupPageTests#VerifyThatSignUpModalClosesWithCloseControl` |
| 76 | TC_SIGNUP_015 | Verify that a username differing only by letter case from an existing one is handled | 2 | 2 | 4 | P4 | Records today's letter-case rule; still a [QUESTION]. Likelihood: +1 BUG_007, 008, 010, 028. | `SignupPageTests#VerifyThatUsernameDifferingOnlyByCaseIsHandled` |
| 77 | TC_PROD_006 | Verify that browser back from a product page returns to the listing | 2 | 2 | 4 | P4 | Browser Back; Home is a workaround. Likelihood: +1 BUG_011, 014. | `ProductPageTests#VerifyThatBrowserBackFromProductPageReturnsToListing` |
| 78 | TC_NAV_008 | Verify that the home page loads without console errors or failed requests | 2 | 2 | 4 | P4 | Hidden errors; visible effects have their own cases. Likelihood: +1 BUG_022 to 024. | `HomePageTests#VerifyThatHomePageLoadsWithoutConsoleErrorsOrFailedRequests` |
| 79 | TC_LIST_004 | Verify that Next is hidden on the last page | 2 | 2 | 4 | P4 | A useless Next button. Likelihood: +1 BUG_005, 017. | `HomePageTests#VerifyThatNextIsHiddenOnTheLastPage` |
| 80 | TC_LIST_009 | Verify that a product image opens its details page on the first page | 2 | 2 | 4 | P4 | Image link; the title link (TC_LIST_007) still works. Likelihood: +1 BUG_005, 017. | `HomePageTests#VerifyThatProductImageOpensItsDetailsPageOnTheFirstPage` |
| 81 | TC_LIST_011 | Verify that a carousel indicator shows its slide | 2 | 2 | 4 | P4 | Carousel indicators. Likelihood: +1 BUG_005, 017. | `HomePageTests#VerifyThatCarouselIndicatorShowsItsSlide` |
| 82 | TC_LIST_012 | Verify that the carousel changes slides by itself | 2 | 2 | 4 | P4 | Carousel rotation. Likelihood: +1 BUG_005, 017. | `HomePageTests#VerifyThatCarouselChangesSlidesByItself` |
| 83 | TC_CAT_005 | Verify that reloading the page after selecting a category shows all products | 2 | 2 | 4 | P4 | Reload resets the filter; the rule is still a [QUESTION]. Likelihood: +1 BUG_006. | `HomePageTests#VerifyThatReloadAfterSelectingCategoryShowsAllProducts` |
| 84 | TC_CAT_007 | Verify that clicking CATEGORIES shows all products again | 2 | 2 | 4 | P4 | Removing the filter; Home does the same. Likelihood: +1 BUG_006. | `HomePageTests#VerifyThatClickingCategoriesHeaderShowsAllProductsAgain` |
| 85 | TC_CONTACT_001 | Verify that a message with all fields filled is sent | 2 | 2 | 4 | P4 | Checks only the alert; BUG_021 says nothing is sent anyway. Likelihood: +1 BUG_009, 012, 021. | `ContactPageTests#VerifyThatMessageWithAllFieldsFilledIsSent` |
| 86 | TC_CONTACT_002 | Verify that the form is cleared after sending | 2 | 2 | 4 | P4 | Old text stays in the form. Likelihood: +1 BUG_009, 012, 021. | `ContactPageTests#VerifyThatContactFormIsClearedAfterSending` |
| 87 | TC_CONTACT_005 | Verify that special characters and Unicode are accepted in name and message | 2 | 2 | 4 | P4 | Special characters; nothing is sent (BUG_021). Likelihood: +1 BUG_009, 012, 021. | `ContactPageTests#VerifyThatSpecialCharactersAndUnicodeAreAcceptedInNameAndMessage` |
| 88 | TC_CONTACT_006 | Verify that the Contact modal closes without sending | 2 | 2 | 4 | P4 | Closing a form; reload is a workaround. Likelihood: +1 BUG_009, 012, 021. | `ContactPageTests#VerifyThatContactModalClosesWithoutSending` |
| 89 | TC_LIST_008 | Verify that the hero carousel moves with its arrows | 2 | 2 | 4 | P4 | Carousel arrows. Likelihood: +1 BUG_005, 017. | Manual |
| 90 | TC_ABOUT_001 | Verify that About us opens a modal with a video player | 2 | 1 | 2 | P4 | Company video does not open. Likelihood: no factor applies. | `AboutUsPageTests#VerifyThatAboutUsOpensModalWithVideoPlayer` |
| 91 | TC_ABOUT_003 | Verify that the About us modal closes with Close and with the x icon | 2 | 1 | 2 | P4 | Closing a form; reload is a workaround. Likelihood: no factor applies. | `AboutUsPageTests#VerifyThatAboutUsModalClosesWithCloseControl` |
| 92 | TC_ABOUT_002 | Verify that the video starts playing when Play is clicked | 2 | 1 | 2 | P4 | Company video does not play. Likelihood: no factor applies. | Manual |
| 93 | TC_ABOUT_004 | Verify that the video stops when the modal is closed | 2 | 1 | 2 | P4 | Video sound continues after closing. Likelihood: no factor applies. | Manual |
| 94 | TC_CART_009 | Verify that the cart page shows the expected headings and columns | 1 | 2 | 2 | P4 | Headings and column names only; the page itself is TC_NAV_004. Likelihood: +1 BUG_015, 025. | `CartPageTests#VerifyThatCartPageShowsExpectedHeadingsAndColumns` |
| 95 | TC_NAV_007 | Verify that the footer shows the contact details and copyright | 1 | 2 | 2 | P4 | Footer text. Likelihood: +1 BUG_022 to 024. | `HomePageTests#VerifyThatFooterShowsContactDetailsAndCopyright` |
| 96 | TC_CAT_006 | Verify that the categories list shows the three categories | 1 | 2 | 2 | P4 | Text and order of the category list. Likelihood: +1 BUG_006. | `HomePageTests#VerifyThatCategoriesListShowsThreeCategories` |

## 4. Known defects

These 36 cases fail until their bug is fixed, so they are not in a tier. When a bug is fixed, retest its cases first, with the P1 cases of the same feature.

| Test case | Title | Bug | Impact | What is wrong today | Automated test |
|---|---|---|---|---|---|
| TC_ADD_008 | Verify that a guest who enters on a product or cart link gets their own cart | BUG_DEMOBLAZE_016 | 5 | Guests share one cart with strangers | `CartPageTests#VerifyThatGuestEnteringOnProductOrCartLinkGetsTheirOwnCart` |
| TC_ADD_010 | Verify that a guest who opens the cart link directly loads their own cart | BUG_DEMOBLAZE_016 | 5 | Another guest's products are loaded | `CartPageTests#VerifyThatGuestOpeningCartLinkDirectlyLoadsTheirOwnCart` |
| TC_ORDER_010 | Verify that an order cannot be placed with an empty cart | BUG_DEMOBLAZE_001 | 5 | Order of 0 USD confirmed | `PlaceOrderPageTests#VerifyThatOrderCannotBePlacedWithEmptyCart` |
| TC_ORDER_007 | Verify that purchase is rejected when Name and Credit card contain only spaces | BUG_DEMOBLAZE_002 | 5 | Order confirmed without name and card | `PlaceOrderPageTests#VerifyThatPurchaseIsRejectedWhenNameAndCreditCardContainOnlySpaces` |
| TC_ORDER_008 | Verify that purchase is rejected for an invalid card number | BUG_DEMOBLAZE_003 | 5 | Order confirmed with an invalid card | `PlaceOrderPageTests#VerifyThatPurchaseIsRejectedForInvalidCardNumber` |
| TC_ORDER_009 | Verify that purchase is rejected for an invalid expiry month or year | BUG_DEMOBLAZE_003 | 5 | Order confirmed with an invalid expiry date | `PlaceOrderPageTests#VerifyThatPurchaseIsRejectedForInvalidExpiryMonthOrYear` |
| TC_CART_013 | Verify that an order cannot be placed while a cart product cannot be loaded | BUG_DEMOBLAZE_025 | 5 | Order confirmed with a total that is too low (failure simulated) | `CartPageTests#VerifyThatOrderIsBlockedWhenCartProductCannotBeLoaded` |
| TC_CART_012 | Verify that the cart shows an error when a product cannot be loaded | BUG_DEMOBLAZE_025 | 4 | Cart hides a product without telling the customer (failure simulated) | `CartPageTests#VerifyThatCartShowsErrorWhenProductCannotBeLoaded` |
| TC_ORDER_020 | Verify that the cart is emptied when the user clicks OK before the site has emptied it | BUG_DEMOBLAZE_029 | 4 | On a slow connection, bought products stay in the cart and can be ordered again (delay simulated) | `PlaceOrderPageTests#VerifyThatCartIsEmptiedWhenOkIsClickedBeforeTheCartRequestIsSent` |
| TC_ORDER_019 | Verify that the order form is empty when it is reopened | BUG_DEMOBLAZE_028 | 4 | Card number stays readable on a shared computer | `PlaceOrderPageTests#VerifyThatOrderFormIsEmptyWhenReopened` |
| TC_LOGIN_015 | Verify that the Log in modal is empty when it is reopened | BUG_DEMOBLAZE_020 | 4 | Next person on a shared computer can log in | `LoginPageTests#VerifyThatLoginModalIsEmptyWhenReopened` |
| TC_SIGNUP_017 | Verify that the Sign up modal is empty when it is reopened | BUG_DEMOBLAZE_028 | 4 | Next person on a shared computer gets the typed login | `SignupPageTests#VerifyThatSignUpModalIsEmptyWhenReopened` |
| TC_ORDER_011 | Verify that the confirmation date equals today's date | BUG_DEMOBLAZE_004 | 3 | Confirmation date is one month behind | `PlaceOrderPageTests#VerifyThatConfirmationDateEqualsTodaysDate` |
| TC_ORDER_016 | Verify that clicking OK immediately after the purchase returns the user to the home page | BUG_DEMOBLAZE_018 | 3 | The order looks as if it failed | `PlaceOrderPageTests#VerifyThatClickingOkImmediatelyAfterPurchaseReturnsToHomePage` |
| TC_ORDER_018 | Verify that the order form fits on a phone-size screen | BUG_DEMOBLAZE_024 | 3 | Phone users can't see all they type in the order form | `PlaceOrderPageTests#VerifyThatOrderFormFitsOnPhoneSizeScreen` |
| TC_SIGNUP_005 | Verify that sign up is rejected when username and password contain only spaces | BUG_DEMOBLAZE_007 | 3 | Account made of spaces | `SignupPageTests#VerifyThatSignUpIsRejectedWhenUsernameAndPasswordContainOnlySpaces` |
| TC_SIGNUP_006 | Verify that sign up is rejected when the password contains only spaces | BUG_DEMOBLAZE_007 | 3 | Password made of spaces | `SignupPageTests#VerifyThatSignUpIsRejectedWhenPasswordContainsOnlySpaces` |
| TC_SIGNUP_007 | Verify that leading and trailing spaces in username are trimmed on sign up | BUG_DEMOBLAZE_008 | 3 | Look-alike accounts | `SignupPageTests#VerifyThatLeadingAndTrailingSpacesInUsernameAreTrimmedOnSignUp` |
| TC_CONTACT_008 | Verify that Send message sends the message to the server | BUG_DEMOBLAZE_021 | 3 | Customer messages are lost | `ContactPageTests#VerifyThatContactMessageIsSentToTheServer` |
| TC_CONTACT_003 | Verify that sending with all fields empty is rejected | BUG_DEMOBLAZE_009 | 3 | Empty message accepted | `ContactPageTests#VerifyThatSendingWithAllFieldsEmptyIsRejected` |
| TC_CONTACT_004 | Verify that an invalid email format is rejected | BUG_DEMOBLAZE_009 | 3 | Invalid email accepted | `ContactPageTests#VerifyThatInvalidEmailFormatIsRejected` |
| TC_LIST_003 | Verify that Previous from page 2 returns the original first page | BUG_DEMOBLAZE_005 | 3 | A product disappears after Previous | `HomePageTests#VerifyThatPreviousFromSecondPageReturnsTheOriginalFirstPage` |
| TC_LIST_006 | Verify that clicking Previous on the first page keeps the first page | BUG_DEMOBLAZE_005 | 3 | A product disappears after Previous on page 1 | `HomePageTests#VerifyThatPreviousOnTheFirstPageKeepsTheFirstPage` |
| TC_CAT_004 | Verify that Next does not show products from other categories while a category is selected | BUG_DEMOBLAZE_006 | 3 | Next leaves the selected category | `HomePageTests#VerifyThatNextDoesNotShowOtherCategoriesWhileCategoryIsSelected` |
| TC_PROD_004 | Verify that an out-of-range product id shows a not-found state | BUG_DEMOBLAZE_011 | 3 | Unknown product shows `undefined` | `ProductPageTests#VerifyThatOutOfRangeProductIdShowsNotFoundState` |
| TC_NAV_014 | Verify that the Contact, Log in and Sign up forms fit on a phone-size screen | BUG_DEMOBLAZE_024 | 3 | Phone users can't see all they type in Contact, Log in and Sign up | `HomePageTests#VerifyThatNavbarFormsFitOnPhoneSizeScreen` |
| TC_LIST_010 | Verify that a product image opens its details page on the second page | BUG_DEMOBLAZE_017 | 2 | Image link does nothing; the title link works | `HomePageTests#VerifyThatProductImageOpensItsDetailsPageOnTheSecondPage` |
| TC_LIST_013 | Verify that a product image opens its details page after going back to the first page | BUG_DEMOBLAZE_017 | 2 | Image link does nothing; the title link works | `HomePageTests#VerifyThatProductImageOpensItsDetailsPageAfterGoingBackToTheFirstPage` |
| TC_PROD_005 | Verify that a non-numeric product id shows a not-found state | BUG_DEMOBLAZE_014 | 2 | Blank page for a damaged link | `ProductPageTests#VerifyThatNonNumericProductIdShowsNotFoundState` |
| TC_CART_007 | Verify that an empty cart shows no rows and a total of 0 | BUG_DEMOBLAZE_015 | 2 | Empty cart shows a blank total | `CartPageTests#VerifyThatEmptyCartShowsNoRowsAndTotalZero` |
| TC_LOGIN_010 | Verify that pressing Enter in the password field submits the login | BUG_DEMOBLAZE_013 | 2 | Enter does nothing; the button works | `LoginPageTests#VerifyThatPressingEnterInPasswordFieldSubmitsTheLogin` |
| TC_NAV_012 | Verify that the menu button shows the menu links on a phone-size screen | BUG_DEMOBLAZE_022 | 2 | First tap on the phone menu does nothing | `HomePageTests#VerifyThatMenuButtonShowsTheMenuLinksOnPhoneSizeScreen` |
| TC_NAV_013 | Verify that the menu links fit inside the navbar of the cart page on a phone-size screen | BUG_DEMOBLAZE_023 | 2 | Phone menu texts are cut off | `HomePageTests#VerifyThatMenuLinksFitInsideTheNavbarOfTheCartPageOnPhoneSizeScreen` |
| TC_CONTACT_007 | Verify that the Contact modal shows the expected labelled fields | BUG_DEMOBLAZE_012 | 2 | Label bound to the wrong field (accessibility) | `ContactPageTests#VerifyThatContactModalShowsExpectedLabelledFields` |
| TC_ORDER_017 | Verify that the Name field of the order form is labelled only Name | BUG_DEMOBLAZE_012 | 2 | Extra label on the Name field (accessibility) | `PlaceOrderPageTests#VerifyThatOrderNameFieldIsLabelledOnlyName` |
| TC_ADD_009 | Verify that a logged-in user sees the product added alert | BUG_DEMOBLAZE_019 | 1 | Full stop at the end of the alert | `CartPageTests#VerifyThatLoggedInUserSeesTheSameProductAddedAlertAsGuests` |

- No method covers two cases, but `VerifyThatEmptyCartShowsNoRowsAndTotalZero` (TC_CART_007) mixes a normal check (no rows) with the known bug (Total `0`). TC_CART_005 checks the empty cart without the bug.
- BUG_DEMOBLAZE_010 has no failing test: TC_SIGNUP_003 (P1) expects today's wrong text `This user already exist.` and **will fail when the text is corrected**.
- BUG_DEMOBLAZE_026 and BUG_DEMOBLAZE_027 have no case yet.

## 5. How to run

Run the tiers one after the other. Every run clears `target/allure-results`, so `target/allure-report/index.html` shows only the last tier. `BUILD SUCCESS` doesn't mean that the tests passed: check the `Tests run:` line.

### P1: 14 methods

Test time in the full run of 2026-12-24, 15:49 to 15:55: 77 s, about 20 s with 4 threads, without browser start-up (estimate).

```bash
mvn test "-Dtest=EndToEndTests#VerifyThatNewUserCanSignUpBuyProductsFromEveryCategoryAndLogOut,PlaceOrderPageTests#VerifyThatConfirmationShowsOrderAmountCardNumberAndName+VerifyThatOrderModalTotalEqualsCartTotal+VerifyThatLoggedInUserCanPlaceOrder+VerifyThatCartIsEmptiedAndUserIsRedirectedHomeAfterOk,CartPageTests#VerifyThatCartTotalEqualsSumOfRowPrices+VerifyThatDeletingProductRemovesItsRowAndUpdatesTotal+VerifyThatLoggingInOnCartPageReplacesGuestCartWithUserCart+VerifyThatCartRowShowsSameNameAndPriceAsProductPage+VerifyThatGuestCanAddProductToTheCart,SignupPageTests#VerifyThatSignUpIsRejectedWhenUsernameAlreadyExists+VerifyThatRejectedSignUpDoesNotChangeExistingUserPassword+VerifyThatGuestCanSignUpWithNewUniqueUsernameAndPassword,LoginPageTests#VerifyThatUserCanLoginWithValidCredentials"
```

### P2: 22 methods

Test time in the full run of 2026-12-24, 15:49 to 15:55: 126 s, about 32 s with 4 threads, without browser start-up (estimate).

```bash
mvn test "-Dtest=PlaceOrderPageTests#VerifyThatGuestCanPlaceOrderWithAllFieldsFilled+VerifyThatOrderIsPlacedWithOnlyNameAndCreditCardFilled+VerifyThatPurchaseIsRejectedWhenRequiredFieldIsEmpty,CartPageTests#VerifyThatGuestCartIsKeptSeparateFromUserCart+VerifyThatCartListsAddedProductsWithTitleAndPrice+VerifyThatCartContentsPersistAfterReload+VerifyThatLoggedInUserCartPersistsAfterLoggingOutAndInAgain+VerifyThatLoggedInUserCanDeleteProductFromTheirCart+VerifyThatLoggedInUserCanAddProductToTheirCart+VerifyThatTotalCartIsCalculatedSuccessfully+VerifyThatSameProductsPriceIsAdded+VerifyThatSameProductsNameIsAdded,LoginPageTests#VerifyThatLoginSessionPersistsAfterPageReload+VerifyThatLoginSessionPersistsWhenNavigatingToCartPage+VerifyThatUserCanLogInFromProductAndCartPages+VerifyThatLoggedInUserCanLogOut+VerifyThatUserStaysLoggedOutAfterBrowserBackAndReload+VerifyThatUserCannotLoginWithInvalidCredentials+VerifyThatInjectionLikeInputIsTreatedAsPlainText,SignupPageTests#VerifyThatNewlySignedUpUserCanLogInWithSameCredentials+VerifyThatGuestCanSignUpFromProductAndCartPages,ProductPageTests#VerifyThatDetailsPriceMatchesListingPrice"
```

### P3: 33 methods

Test time in the full run of 2026-12-24, 15:49 to 15:55: 83 s, about 21 s with 4 threads, without browser start-up (estimate).

```bash
mvn test "-Dtest=CartPageTests#VerifyThatProductsFromDifferentCategoriesCanBeAddedTogether+VerifyThatDeletingOneOfTwoIdenticalProductsRemovesOnlyOneRow+VerifyThatDeletingTheLastProductEmptiesTheCart+VerifyThatAddingSameProductTwiceCreatesTwoCartRows+VerifyThatAddingProductShowsProductAddedAlert,LoginPageTests#VerifyThatUserWithInvalidSavedLoginCanLogInAgain+VerifyThatUserWithExpiredLoginIsAskedToLogInAgain+VerifyThatLoginIsRejectedWhenRequiredFieldIsEmpty+VerifyThatPasswordIsWhitespaceSensitive+VerifyThatLoginPasswordFieldIsMasked+VerifyThatLoginIsRejectedWhenPasswordDiffersOnlyByLetterCase,SignupPageTests#VerifyThatUsernameWithSpecialCharactersAndUnicodeIsDisplayedLiterally+VerifyThatSignUpIsRejectedWhenRequiredFieldIsEmpty+VerifyThatSignUpRejectedForEmptyPasswordCreatesNoAccount+VerifyThatSignUpPasswordFieldIsMasked,ProductPageTests#VerifyThatProductPageShowsNamePriceDescriptionAndAddToCart+VerifyThatFirstAndLastProductIdsOpenValidProductPages,HomePageTests#VerifyThatCartLinkOpensCartPage+VerifyThatHomePageListsProductsWithNamePriceAndDescription+VerifyThatGuestCanReachTheCartOnPhoneSizeScreen+VerifyThatProductTitleLinkOpensItsDetailsPage+VerifyThatNavbarShowsGuestLinksWhenLoggedOut+VerifyThatNavbarPageLinkOpensHomePage+VerifyThatNavbarModalLinkOpensTheCorrectModal+VerifyThatFirstPageShowsFirstNineProducts+VerifyThatNextShowsTheRemainingSixProducts+VerifyThatSelectingCategoryShowsOnlyThatCategoryProducts+VerifyThatSwitchingCategoriesReplacesTheProductList+VerifyThatProductPriceInCategoryMatchesCatalogue+VerifyThatContactMessageCanBeSentFromProductAndCartPages+VerifyThatAboutUsOpensAndClosesOnProductAndCartPages,PlaceOrderPageTests#VerifyThatClosingOrderModalKeepsCartUnchanged+VerifyThatSpecialCharactersInNameAreDisplayedLiterallyInConfirmation"
```

### P4: 30 methods

Test time in the full run of 2026-12-24, 15:49 to 15:55: 49 s, about 13 s with 4 threads, without browser start-up (estimate).

```bash
mvn test "-Dtest=HomePageTests#VerifyThatNavbarShowsLogoutAndWelcomeTextWhenLoggedIn+VerifyThatEveryProductAppearsExactlyOnceAcrossBothPages+VerifyThatHomePageLoadsWithoutConsoleErrorsOrFailedRequests+VerifyThatNextIsHiddenOnTheLastPage+VerifyThatProductImageOpensItsDetailsPageOnTheFirstPage+VerifyThatCarouselIndicatorShowsItsSlide+VerifyThatCarouselChangesSlidesByItself+VerifyThatReloadAfterSelectingCategoryShowsAllProducts+VerifyThatClickingCategoriesHeaderShowsAllProductsAgain+VerifyThatFooterShowsContactDetailsAndCopyright+VerifyThatCategoriesListShowsThreeCategories+VerifyThatHomeButtonNavigatesUserToHomePage,PlaceOrderPageTests#VerifyThatPlaceOrderModalShowsExpectedFields,LoginPageTests#VerifyThatUsernameWithLeadingAndTrailingSpacesIsNotFound+VerifyThatLoginModalClosesWithCloseControl+VerifyThatLoginModalShowsExpectedFieldsAndButtons,SignupPageTests#VerifyThatOneCharacterPasswordIsAccepted+VerifyThatVeryLongUsernameIsHandled+VerifyThatSignUpDoesNotLogTheUserInAutomatically+VerifyThatSignUpModalShowsExpectedFieldsAndButtons+VerifyThatSignUpModalClosesWithCloseControl+VerifyThatUsernameDifferingOnlyByCaseIsHandled,ProductPageTests#VerifyThatBrowserBackFromProductPageReturnsToListing,ContactPageTests#VerifyThatMessageWithAllFieldsFilledIsSent+VerifyThatContactFormIsClearedAfterSending+VerifyThatSpecialCharactersAndUnicodeAreAcceptedInNameAndMessage+VerifyThatContactModalClosesWithoutSending,AboutUsPageTests#VerifyThatAboutUsOpensModalWithVideoPlayer+VerifyThatAboutUsModalClosesWithCloseControl,CartPageTests#VerifyThatCartPageShowsExpectedHeadingsAndColumns"
```

Four older framework tests overlap a case, so they run one tier after it: `VerifyThatSameProductsNameIsAdded` (TC_ADD_001), `VerifyThatSameProductsPriceIsAdded` (TC_ADD_006) and `VerifyThatTotalCartIsCalculatedSuccessfully` (TC_CART_002) in P2, `VerifyThatHomeButtonNavigatesUserToHomePage` (TC_NAV_003) in P4.

**By hand (all P4):** TC_LIST_008, TC_ABOUT_002, TC_ABOUT_004. Use a visible browser.

**Known defects, after a fix:** `mvn test "-Dgroups=knownBug"`

## 6. Priority differences

The `Priority` field was compared after scoring. 15 cases marked High are in P3 or P4. No Low case is in P1 or P2. Changing the field is your decision.

| Test case | Field | Tier | Suggestion |
|---|---|---|---|
| TC_PROD_001 | High | P3 | Keep High: without Add to cart nobody can buy; it is low only because it is simple |
| TC_NAV_004 | High | P3 | Keep High: without it nobody reaches the cart; it is low only because it is simple |
| TC_NAV_006 | High | P3 | Keep High: without products nobody can buy; it is low only because it is simple |
| TC_LIST_007 | High | P3 | Keep High: main way to a product; it is low only because it is simple |
| TC_ADD_002 | High | P3 | Medium: it checks only the text |
| TC_LOGIN_003 | High | P3 | Medium: validation message |
| TC_LOGIN_014 | High | P3 | Medium: TC_LOGIN_002 covers wrong passwords |
| TC_SIGNUP_004 | High | P3 | Medium: validation message |
| TC_NAV_001 | High | P3 | Medium: supporting function |
| TC_NAV_003 | High | P3 | Medium: supporting function |
| TC_LIST_001 | High | P3 | Medium: supporting function |
| TC_LIST_002 | High | P3 | Medium: categories are a workaround |
| TC_CAT_001 | High | P3 | Medium: supporting function |
| TC_NAV_002 | High | P4 | Medium: covered by TC_LOGIN_001 and TC_LOGIN_007 |
| TC_CONTACT_001 | High | P4 | Low until BUG_021 is fixed: it checks only the alert |

## 7. Unstable tests

These are connection errors, timeouts or test errors in the recorded runs. They did not raise any score. All of them passed in the full run of 2026-12-24 or its rerun, except the known-bug tests in `SignupPageTests`.

| Test | What happened |
|---|---|
| `SignupPageTests`, several methods | Skipped on 2026-12-24 at 15:54 after `net::ERR_CONNECTION_CLOSED` in `Base.SetUp`. One dropped connection skipped the tests that were still to run in that class |
| `VerifyThatConfirmationShowsOrderAmountCardNumberAndName` (TC_ORDER_002, **P1**) | 30 s timeout once, 2026-12-23 |
| `VerifyThatDeletingOneOfTwoIdenticalProductsRemovesOnlyOneRow` (TC_CART_004) | 30 s timeout once, 2026-12-22 |
| `VerifyThatSpecialCharactersInNameAreDisplayedLiterallyInConfirmation` (TC_ORDER_014) | 30 s timeout once, 2026-12-23 |
| `VerifyThatUserStaysLoggedOutAfterBrowserBackAndReload` (TC_LOGOUT_002) | 30 s timeout once, 2026-12-23 |
| `VerifyThatNavbarShowsLogoutAndWelcomeTextWhenLoggedIn` (TC_NAV_002) | 30 s timeout once, 2026-12-24 |
| `VerifyThatProductImageOpensItsDetailsPageOnTheFirstPage` (TC_LIST_009) | 30 s timeout once, 2026-12-24 |
| `VerifyThatAboutUsOpensAndClosesOnProductAndCartPages` (TC_NAV_010) | 30 s timeouts in one run, 2026-12-24 |
| `VerifyThatReloadAfterSelectingCategoryShowsAllProducts` (TC_CAT_005) | 30 s timeout once, 2026-12-24 |
| `VerifyThatNavbarModalLinkOpensTheCorrectModal` (TC_NAV_005) | Failed in one run on 2026-12-23 because of a URL pattern in the test, not the site |

If a P1 test fails with a timeout or connection error, rerun it before you stop a release.

## 8. Assumptions and unknowns

- **TC_ORDER_003 failure explained:** its failure on 2026-12-24 at 12:15 is BUG_DEMOBLAZE_029, so it no longer raises the score. TC_ORDER_003 and TC_ORDER_013 wait until the site has emptied the cart before they click **OK**. **A P1 pass therefore says nothing about a customer who clicks OK sooner**; only TC_ORDER_020 checks that.
- **Fixing BUG_DEMOBLAZE_018 may make BUG_DEMOBLAZE_029 more visible:** customers could then leave the page sooner after a purchase. Retest TC_ORDER_016 and TC_ORDER_020 together.
- **Cart tests can hide a real problem:** `CartPage.waitForNumberOfProducts` loads the cart up to three times when rows are missing. A P1 pass doesn't prove that the cart is complete on the first load (see BUG_DEMOBLAZE_025).
- **One earlier failure not counted:** TC_ADD_004 found another test's `Nexus 6` in its cart on 2026-12-23. The comment in `Base` describes this as the shared guest cart, which is BUG_DEMOBLAZE_016.
- **Invalid logins are not in P1:** TC_LOGIN_002 and TC_LOGIN_006 score 10 (P2). Add them to the first run if login code changed.
- **Simple but essential steps are in P3:** TC_NAV_004, TC_NAV_006, TC_LIST_007 and TC_PROD_001 score 8 because one simple step rarely breaks. TC_E2E_001 (P1) uses category lists, product pages, **Add to cart** and the **Cart** link, so P1 still notices if one of those fails completely. It doesn't check the unfiltered product list (TC_NAV_006).
- **Impact is a judgement:** there are no sales or usage figures. Phone use and how often products fail to load are unknown.
- **Tests that check less than their case** (from `coverage-report.md`): TC_ADD_007 doesn't check the price `650`, TC_ORDER_001 doesn't check "no native alert", and TC_NAV_006 checks only the first card's link.
- **TC_CART_005 expects today's blank Total**, so it will fail when BUG_DEMOBLAZE_015 is fixed.
- **Number of known-bug cases:** `exploration-report.md` says 35 cases are marked as expected to fail. There are 36 with a `knownBug` test; TC_CONTACT_007 has the bug but not that mark.
- Nothing was run for this report.

## 9. User decisions

Keep these in later rankings until the user changes them.

| Date | Decision | Reason |
|---|---|---|
| 2026-12-24 | TC_ORDER_003 stays in P1, whatever its score | It checks that a normal order empties the cart |
