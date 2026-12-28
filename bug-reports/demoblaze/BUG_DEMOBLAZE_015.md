# BUG_DEMOBLAZE_015: Empty cart shows a blank Total instead of 0

| | |
|---|---|
| **Severity** | Low |
| **Status** | Open |
| **Feature** | Cart |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:54:36 |
| **Test cases** | TC_CART_007 |

## Summary
The Total heading has no value when the cart is empty.

## Preconditions
Not logged in. The cart is empty.

## Steps to reproduce
1. Open **Cart**.

## Expected result
The Total is `0`.

## Actual result
The Total is blank.

## Evidence
### `CartPageTests.VerifyThatEmptyCartShowsNoRowsAndTotalZero`
Error at `CartPageTests.java:479`:

```text
Locator expected to have text / Expected: 0 / Received:
```

![Empty cart with no value under Total](evidence/BUG_DEMOBLAZE_015/CartPageTests.VerifyThatEmptyCartShowsNoRowsAndTotalZero-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_015/CartPageTests.VerifyThatEmptyCartShowsNoRowsAndTotalZero-1.webm)
