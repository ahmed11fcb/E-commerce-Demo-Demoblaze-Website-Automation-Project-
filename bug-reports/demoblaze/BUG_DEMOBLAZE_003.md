# BUG_DEMOBLAZE_003: No validation of credit card number, month or year on Place order

| | |
|---|---|
| **Severity** | High |
| **Status** | Open |
| **Feature** | Place order |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window |
| **Last failed** | 2026-12-28 15:58:20 |
| **Test cases** | TC_ORDER_008, TC_ORDER_009 |

## Summary
The order form accepts any text as a card number, month and year, including a card number made of letters and an expiry date in the past.

## Preconditions
Not logged in. The cart contains one `Nexus 6` (650).

## Steps to reproduce
1. Open **Cart** and click **Place Order**.
2. Enter Name `QA Explore`.
3. Enter one invalid value set:
   - Credit card `abcd efgh ijkl mnop` or `4111`, with Month and Year empty
   - Credit card `4111 1111 1111 1111` with Month / Year `13` / `2027`, `0` / `2027`, `12` / `abcd` or `01` / `2000`
4. Click **Purchase**.

## Expected result
A validation message is shown and no order is confirmed.

## Actual result
The order is confirmed with `Amount: 650 USD` for all six value sets.

## Evidence
### `PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidCardNumber` (`abcd efgh ijkl mnop`)
Error at `PlaceOrderPageTests.java:260`:

```text
Locator expected to be hidden / locator resolved to <h2>Thank you for your purchase!</h2>
```

![Order confirmed with an invalid card number](evidence/BUG_DEMOBLAZE_003/PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidCardNumber-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_003/PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidCardNumber-1.webm)

### `PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidCardNumber` (`4111`)
Error at `PlaceOrderPageTests.java:260`:

```text
Locator expected to be hidden / locator resolved to <h2>Thank you for your purchase!</h2>
```

![Order confirmed with an invalid card number](evidence/BUG_DEMOBLAZE_003/PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidCardNumber-2.png)

[Screen recording](evidence/BUG_DEMOBLAZE_003/PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidCardNumber-2.webm)

### `PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidExpiryMonthOrYear` (`01`, `2000`)
Error at `PlaceOrderPageTests.java:283`:

```text
Locator expected to be hidden / locator resolved to <h2>Thank you for your purchase!</h2>
```

![Order confirmed with an invalid expiry date](evidence/BUG_DEMOBLAZE_003/PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidExpiryMonthOrYear-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_003/PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidExpiryMonthOrYear-1.webm)

### `PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidExpiryMonthOrYear` (`12`, `abcd`)
Error at `PlaceOrderPageTests.java:283`:

```text
Locator expected to be hidden / locator resolved to <h2>Thank you for your purchase!</h2>
```

![Order confirmed with an invalid expiry date](evidence/BUG_DEMOBLAZE_003/PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidExpiryMonthOrYear-2.png)

[Screen recording](evidence/BUG_DEMOBLAZE_003/PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidExpiryMonthOrYear-2.webm)

### `PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidExpiryMonthOrYear` (`13`, `2027`)
Error at `PlaceOrderPageTests.java:283`:

```text
Locator expected to be hidden / locator resolved to <h2>Thank you for your purchase!</h2>
```

![Order confirmed with an invalid expiry date](evidence/BUG_DEMOBLAZE_003/PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidExpiryMonthOrYear-3.png)

[Screen recording](evidence/BUG_DEMOBLAZE_003/PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidExpiryMonthOrYear-3.webm)

### `PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidExpiryMonthOrYear` (`0`, `2027`)
Error at `PlaceOrderPageTests.java:283`:

```text
Locator expected to be hidden / locator resolved to <h2>Thank you for your purchase!</h2>
```

![Order confirmed with an invalid expiry date](evidence/BUG_DEMOBLAZE_003/PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidExpiryMonthOrYear-4.png)

[Screen recording](evidence/BUG_DEMOBLAZE_003/PlaceOrderPageTests.VerifyThatPurchaseIsRejectedForInvalidExpiryMonthOrYear-4.webm)

## Notes
The exact message text has not been defined by the product owner yet.
