# BUG_DEMOBLAZE_021: Contact form thanks the visitor but sends nothing

| | |
|---|---|
| **Severity** | High |
| **Status** | Open |
| **Feature** | Contact |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:55:13 |
| **Test cases** | TC_CONTACT_008 |

## Summary
Messages sent through the Contact form never reach the server, although the visitor is thanked for them. Every message is lost.

## Preconditions
New browser session, not logged in.

## Steps to reproduce
1. Open the browser developer tools on the Network tab.
2. Click **Contact** and enter an email address, Name `QA Explore` and a unique message.
3. Click **Send message** and look for a request that contains the message.

## Expected result
A request with the message is sent to the server.

## Actual result
No request with the message is sent.

## Evidence
### `ContactPageTests.VerifyThatContactMessageIsSentToTheServer`
Error at `ContactPageTests.java:177`:

```text
No request with the message reached the server expected [true] but found [false]
```

![Home page after the Contact form was sent and closed](evidence/BUG_DEMOBLAZE_021/ContactPageTests.VerifyThatContactMessageIsSentToTheServer-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_021/ContactPageTests.VerifyThatContactMessageIsSentToTheServer-1.webm)

## Notes
The missing request cannot be seen in a screenshot. The proof is the network check in the test result.
