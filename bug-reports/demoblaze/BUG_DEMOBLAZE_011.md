# BUG_DEMOBLAZE_011: Unknown product id shows `undefined` instead of a not-found message

| | |
|---|---|
| **Severity** | Medium |
| **Status** | Open |
| **Feature** | Product details |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:58:44 |
| **Test cases** | TC_PROD_004 |

## Summary
A product link with an id that does not exist opens a broken page with the word `undefined` and an active **Add to cart** button.

## Preconditions
New browser session, not logged in.

## Steps to reproduce
1. Open https://www.demoblaze.com/prod.html?idp_=999, or the same address with `idp_=16`.

## Expected result
A "not found" message is shown and the product cannot be added to the cart.

## Actual result
The name and description are `undefined`, the price is `$undefined`, the image is broken and **Add to cart** is available.

## Evidence
### `ProductPageTests.VerifyThatOutOfRangeProductIdShowsNotFoundState` (`999`)
Error at `ProductPageTests.java:113`:

```text
Locator expected not to have text / Expected: undefined / Received: undefined
```

![Product page showing undefined for the name, price and description](evidence/BUG_DEMOBLAZE_011/ProductPageTests.VerifyThatOutOfRangeProductIdShowsNotFoundState-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_011/ProductPageTests.VerifyThatOutOfRangeProductIdShowsNotFoundState-1.webm)

### `ProductPageTests.VerifyThatOutOfRangeProductIdShowsNotFoundState` (`16`)
Error at `ProductPageTests.java:113`:

```text
Locator expected not to have text / Expected: undefined / Received: undefined
```

![Product page showing undefined for the name, price and description](evidence/BUG_DEMOBLAZE_011/ProductPageTests.VerifyThatOutOfRangeProductIdShowsNotFoundState-2.png)

[Screen recording](evidence/BUG_DEMOBLAZE_011/ProductPageTests.VerifyThatOutOfRangeProductIdShowsNotFoundState-2.webm)

## Notes
The exploration report also describes a false `Product added` alert when **Add to cart** is clicked here. This run did not check that.
