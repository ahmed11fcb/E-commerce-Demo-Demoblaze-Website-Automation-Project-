# BUG_DEMOBLAZE_008: Username is not trimmed: padded usernames create look-alike accounts

| | |
|---|---|
| **Severity** | Medium |
| **Status** | Open |
| **Feature** | Sign up |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:58:53 |
| **Test cases** | TC_SIGNUP_007 |

## Summary
A username with a space before and after it is accepted as a different account, so two accounts can look the same.

## Preconditions
New browser session, not logged in.

## Steps to reproduce
1. Sign up with a new username, for example `qa_su_123`, and password `Qa12345`.
2. Open **Sign up** again. Enter the same username with a space before and after it, and password `Other123`.
3. Click **Sign up**.

## Expected result
Alert `This user already exist.`

## Actual result
Alert `Sign up successful.` A second account is created.

## Evidence
### `SignupPageTests.VerifyThatLeadingAndTrailingSpacesInUsernameAreTrimmedOnSignUp`
Error at `SignupPageTests.java:210`:

```text
expected [This user already exist.] but found [Sign up successful.]
```

![The Sign up form closes after the padded username is accepted](evidence/BUG_DEMOBLAZE_008/SignupPageTests.VerifyThatLeadingAndTrailingSpacesInUsernameAreTrimmedOnSignUp-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_008/SignupPageTests.VerifyThatLeadingAndTrailingSpacesInUsernameAreTrimmedOnSignUp-1.webm)

## Notes
The site shows this message in a native browser alert, which screenshots and videos do not capture. The text comes from the test result.
