# BUG_DEMOBLAZE_025: Cart hides a product that fails to load and the order is confirmed with a total that is too low

| | |
|---|---|
| **Severity** | High |
| **Status** | Open |
| **Feature** | Cart, Place order |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:54:58 |
| **Test cases** | TC_CART_012, TC_CART_013 |

## Summary
If one product in the cart cannot be loaded, it is left out without a message. The order can still be placed, for less than the real total.

## Preconditions
Not logged in. The cart contains `Nexus 6` (650) and `MacBook Pro` (1100).

## Steps to reproduce
1. Make the `/view` request for `MacBook Pro` (id 15) fail, for example by blocking or overriding it in a proxy.
2. Open **Cart**.
3. Click **Place Order**, enter Name `QA Explore` and Credit card `4111 1111 1111 1111`, and click **Purchase**.

## Expected result
The cart shows an error and blocks the order until every product has loaded.

## Actual result
Only `Nexus 6` is listed, with a total of 650 and no error. The order is confirmed with `Amount: 650 USD` instead of 1750.

## Evidence
### `CartPageTests.VerifyThatCartShowsErrorWhenProductCannotBeLoaded`
Error at `CartPageTests.java:620`:

```text
MacBook Pro could not be loaded, but the cart shows no error expected [true] but found [false]
```

![Cart showing only Nexus 6 and no error](evidence/BUG_DEMOBLAZE_025/CartPageTests.VerifyThatCartShowsErrorWhenProductCannotBeLoaded-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_025/CartPageTests.VerifyThatCartShowsErrorWhenProductCannotBeLoaded-1.webm)

### `CartPageTests.VerifyThatOrderIsBlockedWhenCartProductCannotBeLoaded`
Error at `CartPageTests.java:640`:

```text
The order was confirmed although MacBook Pro could not be loaded expected [null] but found [Id: 5816116 / Amount: 650 USD / Card Number: 4111 1111 1111 1111 / Name: QA Explore / Date: 28/11/2026]
```

![Order confirmed for 650 USD instead of 1750](evidence/BUG_DEMOBLAZE_025/CartPageTests.VerifyThatOrderIsBlockedWhenCartProductCannotBeLoaded-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_025/CartPageTests.VerifyThatOrderIsBlockedWhenCartProductCannotBeLoaded-1.webm)

## Notes
The test simulates the failed request. How often it happens to real users is unknown.
