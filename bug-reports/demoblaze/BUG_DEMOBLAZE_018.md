# BUG_DEMOBLAZE_018: Clicking OK quickly after a purchase leaves the user on the cart with the order form open

| | |
|---|---|
| **Severity** | Medium |
| **Status** | Open |
| **Feature** | Place order |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:57:39 |
| **Test cases** | TC_ORDER_016 |

## Summary
If the user clicks **OK** before the confirmation animation ends, the order form is shown again as if the order had failed. The user may order twice.

## Preconditions
Not logged in. The cart contains one `Samsung galaxy s6` (360).

## Steps to reproduce
1. Open **Cart** and click **Place Order**.
2. Enter Name `QA Explore` and Credit card `4111 1111 1111 1111`.
3. Click **Purchase**, then click **OK** immediately, before the animation ends (about 0.6 s).

## Expected result
The home page (`index.html`) opens.

## Actual result
The user stays on `cart.html` with the completed order form still open.

## Evidence
### `PlaceOrderPageTests.VerifyThatClickingOkImmediatelyAfterPurchaseReturnsToHomePage`
Error at `PlaceOrderPageTests.java:465`:

```text
Page URL expected to be / Expected: https://www.demoblaze.com/index.html / Received: https://www.demoblaze.com/cart.html
```

![The order form is still open after OK was clicked](evidence/BUG_DEMOBLAZE_018/PlaceOrderPageTests.VerifyThatClickingOkImmediatelyAfterPurchaseReturnsToHomePage-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_018/PlaceOrderPageTests.VerifyThatClickingOkImmediatelyAfterPurchaseReturnsToHomePage-1.webm)

## Notes
Workaround: wait for the animation to finish before clicking **OK**.
