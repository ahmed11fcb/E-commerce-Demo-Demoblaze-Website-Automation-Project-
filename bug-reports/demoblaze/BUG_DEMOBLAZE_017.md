# BUG_DEMOBLAZE_017: Product images do nothing after Next or Previous

| | |
|---|---|
| **Severity** | Medium |
| **Status** | Open |
| **Feature** | Product listing |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:56:38 |
| **Test cases** | TC_LIST_010, TC_LIST_013 |

## Summary
After **Next** or **Previous**, clicking a product image does not open the product.

## Preconditions
New browser session, not logged in.

## Steps to reproduce
1. Open the home page and click **Next**.
2. Click the image of `Apple monitor 24`.
3. Reload the home page, click **Next** and then **Previous**, and click the image of `Nexus 6`.

## Expected result
The product pages open: `prod.html?idp_=10` and `prod.html?idp_=3`.

## Actual result
The list stays open and the address becomes `https://www.demoblaze.com/#`.

## Evidence
### `HomePageTests.VerifyThatProductImageOpensItsDetailsPageAfterGoingBackToTheFirstPage`
Error at `HomePageTests.java:675`:

```text
Page URL expected to be / Expected: https://www.demoblaze.com/prod.html?idp_=3 / Received: https://www.demoblaze.com/#
```

![The list is still shown after clicking the Nexus 6 image](evidence/BUG_DEMOBLAZE_017/HomePageTests.VerifyThatProductImageOpensItsDetailsPageAfterGoingBackToTheFirstPage-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_017/HomePageTests.VerifyThatProductImageOpensItsDetailsPageAfterGoingBackToTheFirstPage-1.webm)

### `HomePageTests.VerifyThatProductImageOpensItsDetailsPageOnTheSecondPage`
Error at `HomePageTests.java:657`:

```text
Page URL expected to be / Expected: https://www.demoblaze.com/prod.html?idp_=10 / Received: https://www.demoblaze.com/#
```

![The list is still shown after clicking the Apple monitor 24 image](evidence/BUG_DEMOBLAZE_017/HomePageTests.VerifyThatProductImageOpensItsDetailsPageOnTheSecondPage-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_017/HomePageTests.VerifyThatProductImageOpensItsDetailsPageOnTheSecondPage-1.webm)

## Notes
Cause (exploration report): the Next and Previous handlers in `js/index.js` draw the image link as `<a href="#">`.
