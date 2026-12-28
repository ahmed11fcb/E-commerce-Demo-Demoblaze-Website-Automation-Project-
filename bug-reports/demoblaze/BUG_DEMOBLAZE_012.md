# BUG_DEMOBLAZE_012: Form labels are bound to the wrong inputs

| | |
|---|---|
| **Severity** | Low (accessibility) |
| **Status** | Open |
| **Feature** | Contact, Place order |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:58:09 |
| **Test cases** | TC_CONTACT_007, TC_ORDER_017 |

## Summary
Two forms link a label to the wrong field, so screen readers can announce the wrong name and clicking a label can focus the wrong field.

## Preconditions
Not logged in. For the order form, the cart contains one `Nexus 6` (650).

## Steps to reproduce
1. Click **Contact** and inspect the `Contact Email:` label.
2. Open **Cart**, click **Place Order** and inspect the labels of the Name field.

## Expected result
`Contact Email:` has `for="recipient-email"`. The Name field has only the label `Name:`.

## Actual result
`Contact Email:` has `for="recipient-name"`. The Name field has two labels: `Total: 650` and `Name:`.

## Evidence
### `ContactPageTests.VerifyThatContactModalShowsExpectedLabelledFields`
Error at `ContactPageTests.java:159`:

```text
Locator expected to have attribute 'for' / Expected: recipient-email / Received: recipient-name
```

![The Contact form](evidence/BUG_DEMOBLAZE_012/ContactPageTests.VerifyThatContactModalShowsExpectedLabelledFields-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_012/ContactPageTests.VerifyThatContactModalShowsExpectedLabelledFields-1.webm)

### `PlaceOrderPageTests.VerifyThatOrderNameFieldIsLabelledOnlyName`
Error at `PlaceOrderPageTests.java:484`:

```text
Locator expected to have text / Expected: [Name:] / Received: [Total: 650, Name:]
```

![The Place order form](evidence/BUG_DEMOBLAZE_012/PlaceOrderPageTests.VerifyThatOrderNameFieldIsLabelledOnlyName-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_012/PlaceOrderPageTests.VerifyThatOrderNameFieldIsLabelledOnlyName-1.webm)

## Notes
The defect is in the page markup and is not visible in the screenshots. They only show which form is affected.
