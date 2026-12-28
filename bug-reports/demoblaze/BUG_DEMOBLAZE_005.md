# BUG_DEMOBLAZE_005: Previous does not show the original first page

| | |
|---|---|
| **Severity** | Medium |
| **Status** | Open |
| **Feature** | Product listing |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:56:20 |
| **Test cases** | TC_LIST_003, TC_LIST_006 |

## Summary
**Previous** shows a list shifted by one product: `Samsung galaxy s6` is missing and `Apple monitor 24` from page 2 is added.

## Preconditions
New browser session, not logged in.

## Steps to reproduce
1. Open the home page. The first product is `Samsung galaxy s6` and the last is `Sony vaio i7`.
2. Click **Next**, then **Previous**.
3. Reload the home page and click **Previous** straight away.

## Expected result
The original first page is shown in both cases.

## Actual result
In both cases the list starts with `Nokia lumia 1520` and ends with `Apple monitor 24`.

## Evidence
### `HomePageTests.VerifyThatPreviousFromSecondPageReturnsTheOriginalFirstPage`
Error at `HomePageTests.java:558`:

```text
Locator expected to have text / Expected: [Samsung galaxy s6, Nokia lumia 1520, Nexus 6, Samsung galaxy s7, Iphone 6 32gb, Sony xperia z5, HTC One M9, Sony vaio i5, Sony vaio i7] / Received: [Nokia lumia 1520, Nexus 6, Samsung galaxy s7, Iphone 6 32gb, Sony xperia z5, HTC One M9, Sony vaio i5, Sony vaio i7 / , Apple monitor 24]
```

![List after Next and Previous: it starts with Nokia lumia 1520](evidence/BUG_DEMOBLAZE_005/HomePageTests.VerifyThatPreviousFromSecondPageReturnsTheOriginalFirstPage-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_005/HomePageTests.VerifyThatPreviousFromSecondPageReturnsTheOriginalFirstPage-1.webm)

### `HomePageTests.VerifyThatPreviousOnTheFirstPageKeepsTheFirstPage`
Error at `HomePageTests.java:607`:

```text
Locator expected to have text / Expected: [Samsung galaxy s6, Nokia lumia 1520, Nexus 6, Samsung galaxy s7, Iphone 6 32gb, Sony xperia z5, HTC One M9, Sony vaio i5, Sony vaio i7] / Received: [Nokia lumia 1520, Nexus 6, Samsung galaxy s7, Iphone 6 32gb, Sony xperia z5, HTC One M9, Sony vaio i5, Sony vaio i7 / , Apple monitor 24]
```

![List after Previous on page 1: it ends with Apple monitor 24](evidence/BUG_DEMOBLAZE_005/HomePageTests.VerifyThatPreviousOnTheFirstPageKeepsTheFirstPage-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_005/HomePageTests.VerifyThatPreviousOnTheFirstPageKeepsTheFirstPage-1.webm)
