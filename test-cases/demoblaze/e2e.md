# Test Cases: End-to-end journeys

**Source:** Combined flows of sign-up, login, categories, add to cart, cart, place order and logout (see the per-feature files)
**Date:** 2026-12-23

## Scope
In scope: a complete purchase journey of a new registered user through every main feature of https://www.demoblaze.com/.
Out of scope: the per-feature validations (covered in the per-feature files), real payment.

## Assumptions & open questions
- Demo site: fake data only, card `4111 1111 1111 1111` (test card).
- Product prices observed on 2026-12-22: `Samsung galaxy s6` 360 (Phones), `Sony vaio i5` 790 (Laptops), `Apple monitor 24` 400 (Monitors).
- A new user starts with an empty cart, so the cart contains only the products added in this journey.

## Summary
| ID | Title | Type | Technique | Priority | Automate |
|---|---|---|---|---|---|
| TC_E2E_001 | Verify that a new user can sign up, buy one product from every category and log out | Integration/E2E | UC | High | Yes |

## Test cases

### TC_E2E_001: Verify that a new user can sign up, buy one product from every category and log out
- **Type / Technique / Priority:** Integration/E2E / UC / High
- **Preconditions (Arrange):** Fresh browser session on the home page; not logged in
- **Test data:** Username = `qa_e2e_<unique suffix>`, Password = `Qa_E2e_Pass_1`, Name = `QA E2E <unique suffix>`, Country = `Testland`, City = `Testcity`, Credit card = `4111 1111 1111 1111`, Month = `12`, Year = `2027`; products `Samsung galaxy s6` (Phones, 360), `Sony vaio i5` (Laptops, 790), `Apple monitor 24` (Monitors, 400)
- **Steps (Act):**
  1. Click **Sign up**, enter the username and password, click **Sign up**, accept the alert
  2. Click **Log in**, enter the same username and password, click **Log in**
  3. Click **Home**, click category **Phones**, open `Samsung galaxy s6`, click **Add to cart**
  4. Click **Home**, click category **Laptops**, open `Sony vaio i5`, click **Add to cart**
  5. Click **Home**, click category **Monitors**, open `Apple monitor 24`, click **Add to cart**
  6. Click **Cart**
  7. Click **Place Order**, fill in all order fields, click **Purchase**
  8. Click **OK** on the confirmation
  9. Click **Log out**
- **Expected result (Assert):**
  - Step 1: alert `Sign up successful.`
  - Step 2: navbar shows `Welcome qa_e2e_<suffix>`
  - Step 6: the cart lists exactly the 3 products, and their prices add up to 1550
  - Step 7: the order modal shows `Total: 1550`; the confirmation `Thank you for your purchase!` shows `Amount: 1550 USD`, `Card Number: 4111 1111 1111 1111` and `Name: QA E2E <suffix>`
  - Step 8: the user is redirected to `index.html`
  - Step 9: **Log in** is visible again and the welcome message is gone
- **Automation:** `EndToEndTests.VerifyThatNewUserCanSignUpBuyProductsFromEveryCategoryAndLogOut`
