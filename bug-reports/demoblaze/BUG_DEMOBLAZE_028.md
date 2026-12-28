# BUG_DEMOBLAZE_028: Sign up and order forms keep their values after they are closed

| | |
|---|---|
| **Severity** | Low |
| **Status** | Open |
| **Feature** | Sign up, Place order |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:59:21 |
| **Test cases** | TC_ORDER_019, TC_SIGNUP_017 |

## Summary
Values typed into the Sign up and order forms are still there after closing them, including the password and card number. The next person on a shared computer could read or use them.

## Preconditions
Not logged in. For the order form, the cart contains one `Nexus 6` (650).

## Steps to reproduce
1. Click **Sign up**, enter Username `qa_x` and Password `Secret123`, click **Close**, and open **Sign up** again.
2. Open **Cart**, click **Place Order** and fill in every field, for example Name `QA Explore`, Country `Egypt`, City `Cairo`, Credit card `4111 1111 1111 1111`, Month `12`, Year `2027`.
3. Click **Close**, then click **Place Order** again.

## Expected result
All fields are empty when a form is reopened.

## Actual result
All values are still filled in, in both forms.

## Evidence
### `PlaceOrderPageTests.VerifyThatOrderFormIsEmptyWhenReopened`
Error at `PlaceOrderPageTests.java:528`:

```text
Locator expected to have value / Expected: / Received: QA Explore
```

![The reopened order form with all values still filled in](evidence/BUG_DEMOBLAZE_028/PlaceOrderPageTests.VerifyThatOrderFormIsEmptyWhenReopened-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_028/PlaceOrderPageTests.VerifyThatOrderFormIsEmptyWhenReopened-1.webm)

### `SignupPageTests.VerifyThatSignUpModalIsEmptyWhenReopened`
Error at `SignupPageTests.java:392`:

```text
Locator expected to have value / Expected: / Received: qa_x
```

![The reopened Sign up form with both values still filled in](evidence/BUG_DEMOBLAZE_028/SignupPageTests.VerifyThatSignUpModalIsEmptyWhenReopened-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_028/SignupPageTests.VerifyThatSignUpModalIsEmptyWhenReopened-1.webm)

## Notes
Each test stops at its first field. The other values are visible in the screenshots. Related: BUG_DEMOBLAZE_020.
