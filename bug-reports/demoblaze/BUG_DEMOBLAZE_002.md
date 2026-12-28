# BUG_DEMOBLAZE_002: Order accepted when Name and Credit card contain only spaces

| | |
|---|---|
| **Severity** | High |
| **Status** | Open |
| **Feature** | Place order |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:58:11 |
| **Test cases** | TC_ORDER_007 |

## Summary
The required-field check on the order form accepts spaces, so an order is confirmed with no customer name and no card number.

## Preconditions
Not logged in. The cart contains one `Nokia lumia 1520` (820).

## Steps to reproduce
1. Open **Cart** and click **Place Order**.
2. Enter 3 spaces in Name and 3 spaces in Credit card.
3. Click **Purchase**.

## Expected result
Alert `Please fill out Name and Creditcard.`, as for empty fields. No order is confirmed.

## Actual result
No alert appears. The order is confirmed with `Amount: 820 USD` and blank `Card Number:` and `Name:`.

## Evidence
### `PlaceOrderPageTests.VerifyThatPurchaseIsRejectedWhenNameAndCreditCardContainOnlySpaces`
Error at `PlaceOrderPageTests.java:236`:

```text
expected [Please fill out Name and Creditcard.] but found [null]
```

![Order confirmation with a blank card number and name](evidence/BUG_DEMOBLAZE_002/PlaceOrderPageTests.VerifyThatPurchaseIsRejectedWhenNameAndCreditCardContainOnlySpaces-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_002/PlaceOrderPageTests.VerifyThatPurchaseIsRejectedWhenNameAndCreditCardContainOnlySpaces-1.webm)

## Notes
The only check in `js/cart.js` is `name == "" || creditcard == ""` (see the exploration report).
