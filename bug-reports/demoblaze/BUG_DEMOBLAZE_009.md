# BUG_DEMOBLAZE_009: Contact form sends with empty fields and an invalid email

| | |
|---|---|
| **Severity** | Medium |
| **Status** | Open |
| **Feature** | Contact |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:55:19 |
| **Test cases** | TC_CONTACT_003, TC_CONTACT_004 |

## Summary
The Contact form does not validate its fields. It thanks the visitor even when the form is empty or the email address could never receive a reply.

## Preconditions
New browser session, not logged in.

## Steps to reproduce
1. Click **Contact**.
2. Case A: leave all fields empty. Case B: enter Email `not-an-email` or `qa@`, Name `QA Explore` and Message `hello`.
3. Click **Send message**.

## Expected result
A validation message is shown and the form stays open.

## Actual result
Alert `Thanks for the message!!` in all cases, and the form closes.

## Evidence
### `ContactPageTests.VerifyThatInvalidEmailFormatIsRejected` (`qa@`)
Error at `ContactPageTests.java:106`:

```text
did not expect [Thanks for the message!!] but found [Thanks for the message!!]
```

![The Contact form is closed after sending with an invalid email](evidence/BUG_DEMOBLAZE_009/ContactPageTests.VerifyThatInvalidEmailFormatIsRejected-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_009/ContactPageTests.VerifyThatInvalidEmailFormatIsRejected-1.webm)

### `ContactPageTests.VerifyThatInvalidEmailFormatIsRejected` (`not-an-email`)
Error at `ContactPageTests.java:106`:

```text
did not expect [Thanks for the message!!] but found [Thanks for the message!!]
```

![The Contact form is closed after sending with an invalid email](evidence/BUG_DEMOBLAZE_009/ContactPageTests.VerifyThatInvalidEmailFormatIsRejected-2.png)

[Screen recording](evidence/BUG_DEMOBLAZE_009/ContactPageTests.VerifyThatInvalidEmailFormatIsRejected-2.webm)

### `ContactPageTests.VerifyThatSendingWithAllFieldsEmptyIsRejected`
Error at `ContactPageTests.java:88`:

```text
did not expect [Thanks for the message!!] but found [Thanks for the message!!]
```

![The Contact form is closed after sending with empty fields](evidence/BUG_DEMOBLAZE_009/ContactPageTests.VerifyThatSendingWithAllFieldsEmptyIsRejected-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_009/ContactPageTests.VerifyThatSendingWithAllFieldsEmptyIsRejected-1.webm)

## Notes
The site shows this message in a native browser alert, which screenshots and videos do not capture. The text comes from the test result. Related: BUG_DEMOBLAZE_021.
