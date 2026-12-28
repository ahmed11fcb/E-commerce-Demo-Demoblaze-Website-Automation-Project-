# BUG_DEMOBLAZE_019: Add-to-cart alert differs for logged-in users

| | |
|---|---|
| **Severity** | Low |
| **Status** | Open |
| **Feature** | Add to cart |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:54:50 |
| **Test cases** | TC_ADD_009 |

## Summary
Logged-in users see a slightly different message from guests.

## Preconditions
Logged in with any account.

## Steps to reproduce
1. Open https://www.demoblaze.com/prod.html?idp_=2 (`Nokia lumia 1520`).
2. Click **Add to cart**.

## Expected result
Alert `Product added`, the same as for guests.

## Actual result
Alert `Product added.` with a full stop.

## Evidence
### `CartPageTests.VerifyThatLoggedInUserSeesTheSameProductAddedAlertAsGuests`
Error at `CartPageTests.java:310`:

```text
expected [Product added] but found [Product added.]
```

![Product page of the logged-in user after Add to cart](evidence/BUG_DEMOBLAZE_019/CartPageTests.VerifyThatLoggedInUserSeesTheSameProductAddedAlertAsGuests-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_019/CartPageTests.VerifyThatLoggedInUserSeesTheSameProductAddedAlertAsGuests-1.webm)

## Notes
The site shows this message in a native browser alert, which screenshots and videos do not capture. The text comes from the test result.
