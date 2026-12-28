# BUG_DEMOBLAZE_020: Log in form keeps the username and password after it is closed

| | |
|---|---|
| **Severity** | Medium |
| **Status** | Open |
| **Feature** | Log in |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:57:03 |
| **Test cases** | TC_LOGIN_015 |

## Summary
The typed username and password are still in the form after it is closed, so the next person on a shared computer could log in with them.

## Preconditions
New browser session, not logged in.

## Steps to reproduce
1. Click **Log in** and enter Username `qa_x` and Password `Secret123`.
2. Click **Close**.
3. Click **Log in** again.

## Expected result
Both fields are empty.

## Actual result
Both fields still contain the values.

## Evidence
### `LoginPageTests.VerifyThatLoginModalIsEmptyWhenReopened`
Error at `LoginPageTests.java:382`:

```text
Locator expected to have value / Expected: / Received: qa_x
```

![The reopened Log in form with both values still filled in](evidence/BUG_DEMOBLAZE_020/LoginPageTests.VerifyThatLoginModalIsEmptyWhenReopened-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_020/LoginPageTests.VerifyThatLoginModalIsEmptyWhenReopened-1.webm)

## Notes
The test stops at the username. The password is visible in the screenshot. Related: BUG_DEMOBLAZE_028.
