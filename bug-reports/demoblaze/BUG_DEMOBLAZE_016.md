# BUG_DEMOBLAZE_016: Guests who enter on a product or cart link share one cart with other visitors

| | |
|---|---|
| **Severity** | High |
| **Status** | Open |
| **Feature** | Cart |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:54:39 |
| **Test cases** | TC_ADD_008, TC_ADD_010 |

## Summary
A guest who starts on a product or cart link instead of the home page gets no cart id. The site then uses one common cart, so guests see products that other visitors added.

## Preconditions
New visitor: no cookies and not logged in.

## Steps to reproduce
1. Open https://www.demoblaze.com/cart.html directly, not through the home page.
2. Look at the cart and at the request that loads it.
3. Repeat with https://www.demoblaze.com/prod.html?idp_=13 and check whether a `user` cookie is created.

## Expected result
The guest gets their own cart id (`user` cookie) and an empty cart.

## Actual result
No `user` cookie is created. The cart is requested with an empty id (`{"cookie":"","flag":false}`) and shows products added by others, with a total of 78940 in this run.

## Evidence
### `CartPageTests.VerifyThatGuestEnteringOnProductOrCartLinkGetsTheirOwnCart` (`prod.html?idp_=13`)
Error at `CartPageTests.java:288`:

```text
No guest cart id after opening prod.html?idp_=13 directly: the cart is shared with other visitors expected [true] but found [false]
```

![Product page opened directly, where no guest cart id is created](evidence/BUG_DEMOBLAZE_016/CartPageTests.VerifyThatGuestEnteringOnProductOrCartLinkGetsTheirOwnCart-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_016/CartPageTests.VerifyThatGuestEnteringOnProductOrCartLinkGetsTheirOwnCart-1.webm)

### `CartPageTests.VerifyThatGuestEnteringOnProductOrCartLinkGetsTheirOwnCart` (`cart.html`)
Error at `CartPageTests.java:288`:

```text
No guest cart id after opening cart.html directly: the cart is shared with other visitors expected [true] but found [false]
```

![A new visitor's cart that already contains products, with a total of 78940](evidence/BUG_DEMOBLAZE_016/CartPageTests.VerifyThatGuestEnteringOnProductOrCartLinkGetsTheirOwnCart-2.png)

[Screen recording](evidence/BUG_DEMOBLAZE_016/CartPageTests.VerifyThatGuestEnteringOnProductOrCartLinkGetsTheirOwnCart-2.webm)

### `CartPageTests.VerifyThatGuestOpeningCartLinkDirectlyLoadsTheirOwnCart`
Error at `CartPageTests.java:325`:

```text
The cart was requested without a guest id: {"cookie":"","flag":false} expected [true] but found [false]
```

![The cart looks empty here, probably because the screenshot was taken before its products loaded. The proof is the request in the error](evidence/BUG_DEMOBLAZE_016/CartPageTests.VerifyThatGuestOpeningCartLinkDirectlyLoadsTheirOwnCart-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_016/CartPageTests.VerifyThatGuestOpeningCartLinkDirectlyLoadsTheirOwnCart-1.webm)

## Notes
Cause (exploration report): only `js/index.js` creates the `user` cookie. **Do not delete products or place orders while reproducing this:** the cart is shared with real visitors.
