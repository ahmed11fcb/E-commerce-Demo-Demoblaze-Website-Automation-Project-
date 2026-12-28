# BUG_DEMOBLAZE_023: Menu links are cut off on the cart page of a phone

| | |
|---|---|
| **Severity** | Low |
| **Status** | Open |
| **Feature** | Navigation |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window, resized to 390×844 |
| **Last failed** | 2026-12-28 15:55:51 |
| **Test cases** | TC_NAV_013 |

## Summary
On a phone, the navigation bar of the cart page is too low for its links, so part of their text is hidden.

## Preconditions
New browser session with a 390×844 screen (phone size), not logged in.

## Steps to reproduce
1. Open https://www.demoblaze.com/cart.html.
2. Look at the links in the navigation bar.

## Expected result
All links fit inside the navigation bar.

## Actual result
All six links extend below the bar: Home, Contact, About us, Cart, Log in and Sign up. The second line of `About us`, `Log in` and `Sign up` is hidden.

## Evidence
### `HomePageTests.VerifyThatMenuLinksFitInsideTheNavbarOfTheCartPageOnPhoneSizeScreen`
Error at `HomePageTests.java:385`:

```text
Links that extend below the navbar: [Home (current), Contact, About us, Cart, Log in, Sign up] expected [true] but found [false]
```

![Phone-size cart page with the menu links cut off](evidence/BUG_DEMOBLAZE_023/HomePageTests.VerifyThatMenuLinksFitInsideTheNavbarOfTheCartPageOnPhoneSizeScreen-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_023/HomePageTests.VerifyThatMenuLinksFitInsideTheNavbarOfTheCartPageOnPhoneSizeScreen-1.webm)
