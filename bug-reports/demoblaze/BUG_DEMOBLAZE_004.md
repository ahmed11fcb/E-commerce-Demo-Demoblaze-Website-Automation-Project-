# BUG_DEMOBLAZE_004: Purchase confirmation date is one month behind

| | |
|---|---|
| **Severity** | Medium |
| **Status** | Open |
| **Feature** | Place order |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:57:36 |
| **Test cases** | TC_ORDER_011 |

## Summary
The confirmation shows the previous month, so the customer has a wrong purchase date.

## Preconditions
Not logged in. The cart contains one `Nexus 6` (650).

## Steps to reproduce
1. Open **Cart** and click **Place Order**.
2. Enter Name `QA Explore` and Credit card `4111 1111 1111 1111`.
3. Click **Purchase** and read the date in the confirmation.

## Expected result
Today's date: `Date: 28/12/2026`.

## Actual result
`Date: 28/11/2026`.

## Evidence
### `PlaceOrderPageTests.VerifyThatConfirmationDateEqualsTodaysDate`
Error at `PlaceOrderPageTests.java:328`:

```text
Expected 'Date: 28/12/2026' in: Id: 9888905 / Amount: 650 USD / Card Number: 4111 1111 1111 1111 / Name: QA Explore / Date: 28/11/2026 expected [true] but found [false]
```

![Confirmation dated 28/11/2026 for an order placed on 28/12/2026](evidence/BUG_DEMOBLAZE_004/PlaceOrderPageTests.VerifyThatConfirmationDateEqualsTodaysDate-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_004/PlaceOrderPageTests.VerifyThatConfirmationDateEqualsTodaysDate-1.webm)

## Notes
Root cause (exploration report): `purchaseOrder()` in `js/cart.js` uses the zero-based `date.getMonth()` without adding 1.
