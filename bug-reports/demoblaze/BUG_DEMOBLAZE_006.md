# BUG_DEMOBLAZE_006: Next ignores the selected category and shows other categories' products

| | |
|---|---|
| **Severity** | Medium |
| **Status** | Open |
| **Feature** | Categories |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:56:15 |
| **Test cases** | TC_CAT_004 |

## Summary
With **Phones** selected, **Next** shows monitors and laptops, so the category filter is lost.

## Preconditions
New browser session, not logged in.

## Steps to reproduce
1. Open the home page.
2. Click **Phones**. 7 phones are shown.
3. Click **Next**.

## Expected result
Only phones are shown, because all 7 fit on one page.

## Actual result
6 other products are shown: `Apple monitor 24`, `MacBook air`, `Dell i7 8gb`, `2017 Dell 15.6 Inch`, `ASUS Full HD` and `MacBook Pro`.

## Evidence
### `HomePageTests.VerifyThatNextDoesNotShowOtherCategoriesWhileCategoryIsSelected`
Error at `HomePageTests.java:466`:

```text
Locator expected to have text / Expected: [Samsung galaxy s6, Nokia lumia 1520, Nexus 6, Samsung galaxy s7, Iphone 6 32gb, Sony xperia z5, HTC One M9] / Received: [Apple monitor 24, MacBook air, Dell i7 8gb, 2017 Dell 15.6 Inch, ASUS Full HD, MacBook Pro]
```

![Monitors and laptops shown after selecting Phones and clicking Next](evidence/BUG_DEMOBLAZE_006/HomePageTests.VerifyThatNextDoesNotShowOtherCategoriesWhileCategoryIsSelected-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_006/HomePageTests.VerifyThatNextDoesNotShowOtherCategoriesWhileCategoryIsSelected-1.webm)
