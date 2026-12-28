# BUG_DEMOBLAZE_007: Sign up accepts whitespace-only username and password

| | |
|---|---|
| **Severity** | Medium |
| **Status** | Open |
| **Feature** | Sign up |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:59:08 |
| **Test cases** | TC_SIGNUP_005, TC_SIGNUP_006 |

## Summary
Spaces count as a filled-in field, so accounts can be created with a blank password or a blank username.

## Preconditions
New browser session, not logged in.

## Steps to reproduce
1. Click **Sign up**.
2. Case A: enter a new username and 3 spaces as the password. Case B: enter 3 spaces in both fields.
3. Click **Sign up**.

## Expected result
Alert `Please fill out Username and Password.` in both cases.

## Actual result
Case A: `Sign up successful.` Case B: `This user already exist.`, which means that an account with a blank username already exists.

## Evidence
### `SignupPageTests.VerifyThatSignUpIsRejectedWhenPasswordContainsOnlySpaces`
Error at `SignupPageTests.java:192`:

```text
expected [Please fill out Username and Password.] but found [Sign up successful.]
```

![Case A: the Sign up form closes after the account is created](evidence/BUG_DEMOBLAZE_007/SignupPageTests.VerifyThatSignUpIsRejectedWhenPasswordContainsOnlySpaces-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_007/SignupPageTests.VerifyThatSignUpIsRejectedWhenPasswordContainsOnlySpaces-1.webm)

### `SignupPageTests.VerifyThatSignUpIsRejectedWhenUsernameAndPasswordContainOnlySpaces`
Error at `SignupPageTests.java:175`:

```text
expected [Please fill out Username and Password.] but found [This user already exist.]
```

![Case B: the Sign up form with spaces in both fields](evidence/BUG_DEMOBLAZE_007/SignupPageTests.VerifyThatSignUpIsRejectedWhenUsernameAndPasswordContainOnlySpaces-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_007/SignupPageTests.VerifyThatSignUpIsRejectedWhenUsernameAndPasswordContainOnlySpaces-1.webm)

## Notes
The site shows this message in a native browser alert, which screenshots and videos do not capture. The text comes from the test result.
