# BUG_DEMOBLAZE_022: Phone menu is open on load, so the first tap on the menu button does nothing

| | |
|---|---|
| **Severity** | Low |
| **Status** | Open |
| **Feature** | Navigation |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window, resized to 390×844 |
| **Last failed** | 2026-12-28 15:55:49 |
| **Test cases** | TC_NAV_012 |

## Summary
On a phone, the menu links are already shown when the page opens and use a large part of the screen.

## Preconditions
New browser session with a 390×844 screen (phone size), not logged in.

## Steps to reproduce
1. Open the home page.
2. Look at the navigation bar before tapping the menu button.
3. Tap the menu button.

## Expected result
The links are hidden until the menu button is tapped.

## Actual result
The links are shown before the button is tapped.

## Evidence
### `HomePageTests.VerifyThatMenuButtonShowsTheMenuLinksOnPhoneSizeScreen`
Error at `HomePageTests.java:368`:

```text
The menu links are shown before the menu button is clicked expected [false] but found [true]
```

![Phone-size home page with the menu links shown](evidence/BUG_DEMOBLAZE_022/HomePageTests.VerifyThatMenuButtonShowsTheMenuLinksOnPhoneSizeScreen-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_022/HomePageTests.VerifyThatMenuButtonShowsTheMenuLinksOnPhoneSizeScreen-1.webm)

## Notes
The button icon is also almost invisible against the background.
