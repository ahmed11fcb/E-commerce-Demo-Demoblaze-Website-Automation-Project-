# BUG_DEMOBLAZE_001: Order can be placed with an empty cart

| | |
|---|---|
| **Severity** | High |
| **Status** | Open |
| **Feature** | Place order |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:57:52 |
| **Test cases** | TC_ORDER_010 |

## Summary
The site confirms an order when the cart is empty, so a customer gets a confirmation for 0 USD with no products.

## Preconditions
Not logged in. The cart is empty.

## Steps to reproduce
1. Open https://www.demoblaze.com/cart.html.
2. Click **Place Order**.
3. Enter Name `QA Explore` and Credit card `4111 1111 1111 1111`.
4. Click **Purchase**.

## Expected result
The order is blocked and the user is told that the cart is empty. No confirmation is shown.

## Actual result
`Thank you for your purchase!` is shown with `Amount: 0 USD`.

## Evidence
### `PlaceOrderPageTests.VerifyThatOrderCannotBePlacedWithEmptyCart`
Error at `PlaceOrderPageTests.java:302`:

```text
Locator expected to be hidden / locator resolved to <h2>Thank you for your purchase!</h2>
```

![Order confirmation with Amount 0 USD over an empty cart](evidence/BUG_DEMOBLAZE_001/PlaceOrderPageTests.VerifyThatOrderCannotBePlacedWithEmptyCart-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_001/PlaceOrderPageTests.VerifyThatOrderCannotBePlacedWithEmptyCart-1.webm)

## Notes
The exact message text has not been defined by the product owner yet.
