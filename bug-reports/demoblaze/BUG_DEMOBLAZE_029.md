# BUG_DEMOBLAZE_029: Bought products stay in the cart if OK is clicked before the site has emptied it

| | |
|---|---|
| **Severity** | Medium |
| **Status** | Open |
| **Feature** | Place order, Cart |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:57:30 |
| **Test cases** | TC_ORDER_020 |

## Summary
On a slow connection, a product that was just bought can stay in the cart, so the customer may order it again by mistake.

## Preconditions
Not logged in. The cart contains one `Sony vaio i7` (790).

## Steps to reproduce
1. Delay the `/deletecart` request by 3 s, for example with a proxy.
2. Open **Cart** and click **Place Order**.
3. Enter Name `QA Explore` and Credit card `4111 1111 1111 1111`, and click **Purchase**.
4. Click **OK** when the confirmation is ready.
5. Open **Cart**.

## Expected result
The cart is empty.

## Actual result
`Sony vaio i7` is still saved in the cart.

## Evidence
### `PlaceOrderPageTests.VerifyThatCartIsEmptiedWhenOkIsClickedBeforeTheCartRequestIsSent`
Error at `PlaceOrderPageTests.java:558`:

```text
expected [0] but found [1]
```

![The cart looks empty here, probably because the screenshot was taken before its product loaded. The proof is the saved item count in the error](evidence/BUG_DEMOBLAZE_029/PlaceOrderPageTests.VerifyThatCartIsEmptiedWhenOkIsClickedBeforeTheCartRequestIsSent-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_029/PlaceOrderPageTests.VerifyThatCartIsEmptiedWhenOkIsClickedBeforeTheCartRequestIsSent-1.webm)

## Notes
The test simulates the delay. Cause (exploration report): `purchaseOrder()` in `js/cart.js` does not wait for `/deletecart`, and leaving the page cancels the request.
