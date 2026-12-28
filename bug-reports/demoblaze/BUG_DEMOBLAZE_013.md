# BUG_DEMOBLAZE_013: Pressing Enter in the Log in form does not submit

| | |
|---|---|
| **Severity** | Low |
| **Status** | Open |
| **Feature** | Log in |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:57:13 |
| **Test cases** | TC_LOGIN_010 |

## Summary
Users who press Enter after typing their password are not logged in and get no feedback.

## Preconditions
New browser session, not logged in.

## Steps to reproduce
1. Click **Log in**.
2. Enter Username `fady123` and Password `123` (demo account).
3. Press Enter in the Password field.

## Expected result
The user is logged in and `Welcome fady123` is shown.

## Actual result
Nothing happens. The form stays open and the user is not logged in.

## Evidence
### `LoginPageTests.VerifyThatPressingEnterInPasswordFieldSubmitsTheLogin`
Error at `LoginPageTests.java:243`:

```text
Locator expected to have text / Expected: Welcome fady123 / Received:
```

![The Log in form is still open after Enter was pressed](evidence/BUG_DEMOBLAZE_013/LoginPageTests.VerifyThatPressingEnterInPasswordFieldSubmitsTheLogin-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_013/LoginPageTests.VerifyThatPressingEnterInPasswordFieldSubmitsTheLogin-1.webm)

## Notes
Workaround: click the **Log in** button.
