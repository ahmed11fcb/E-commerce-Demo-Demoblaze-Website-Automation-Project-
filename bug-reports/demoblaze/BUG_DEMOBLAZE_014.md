# BUG_DEMOBLAZE_014: Non-numeric product id shows a blank page

| | |
|---|---|
| **Severity** | Low |
| **Status** | Open |
| **Feature** | Product details |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:58:43 |
| **Test cases** | TC_PROD_005 |

## Summary
A product link with an id that is not a number opens an empty page with no explanation.

## Preconditions
New browser session, not logged in.

## Steps to reproduce
1. Open https://www.demoblaze.com/prod.html?idp_=abc.

## Expected result
A "not found" message is shown.

## Actual result
The product area is empty and there is no message.

## Evidence
### `ProductPageTests.VerifyThatNonNumericProductIdShowsNotFoundState`
Error at `ProductPageTests.java:128`:

```text
Locator expected to be visible / Error: element(s) not found
```

![Product page with an empty product area](evidence/BUG_DEMOBLAZE_014/ProductPageTests.VerifyThatNonNumericProductIdShowsNotFoundState-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_014/ProductPageTests.VerifyThatNonNumericProductIdShowsNotFoundState-1.webm)

## Notes
The exploration report also recorded a 500 response from `https://api.demoblaze.com/view` for this page.
