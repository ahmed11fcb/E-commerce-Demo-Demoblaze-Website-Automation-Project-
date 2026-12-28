# BUG_DEMOBLAZE_024: Form fields run off the right edge of a phone screen

| | |
|---|---|
| **Severity** | Medium |
| **Status** | Open |
| **Feature** | Contact, Log in, Sign up, Place order |
| **Environment** | https://www.demoblaze.com/, Chromium (Playwright 1.58.0), Windows 11, maximized desktop window, resized to 390×844 |
| **Last failed** | 2026-12-28 15:57:46 |
| **Test cases** | TC_NAV_014, TC_ORDER_018 |

## Summary
On a phone, the fields of four forms are wider than the form and the screen, so users cannot see everything they type.

## Preconditions
New browser session with a 390×844 screen (phone size), not logged in. For the order form, the cart contains one `Nexus 6` (650).

## Steps to reproduce
1. Open the home page and open **Contact**, **Log in** and **Sign up** in turn.
2. Open **Cart** and click **Place Order**.
3. Look at the right edge of the fields.

## Expected result
All fields fit inside the form and the screen.

## Actual result
These fields are cut off on the right:
- Contact: email, name
- Log in: username, password
- Sign up: username, password
- Place order: name, country, city, card, month, year

## Evidence
### `HomePageTests.VerifyThatNavbarFormsFitOnPhoneSizeScreen` (`Sign up`)
Error at `HomePageTests.java:403`:

```text
Cut off in the Sign up form: [sign-username, sign-password] expected [true] but found [false]
```

![Fields of the Sign up form run off the screen](evidence/BUG_DEMOBLAZE_024/HomePageTests.VerifyThatNavbarFormsFitOnPhoneSizeScreen-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_024/HomePageTests.VerifyThatNavbarFormsFitOnPhoneSizeScreen-1.webm)

### `HomePageTests.VerifyThatNavbarFormsFitOnPhoneSizeScreen` (`Log in`)
Error at `HomePageTests.java:403`:

```text
Cut off in the Log in form: [loginusername, loginpassword] expected [true] but found [false]
```

![Fields of the Log in form run off the screen](evidence/BUG_DEMOBLAZE_024/HomePageTests.VerifyThatNavbarFormsFitOnPhoneSizeScreen-2.png)

[Screen recording](evidence/BUG_DEMOBLAZE_024/HomePageTests.VerifyThatNavbarFormsFitOnPhoneSizeScreen-2.webm)

### `HomePageTests.VerifyThatNavbarFormsFitOnPhoneSizeScreen` (`Contact`)
Error at `HomePageTests.java:403`:

```text
Cut off in the Contact form: [recipient-email, recipient-name] expected [true] but found [false]
```

![Fields of the Contact form run off the screen](evidence/BUG_DEMOBLAZE_024/HomePageTests.VerifyThatNavbarFormsFitOnPhoneSizeScreen-3.png)

[Screen recording](evidence/BUG_DEMOBLAZE_024/HomePageTests.VerifyThatNavbarFormsFitOnPhoneSizeScreen-3.webm)

### `PlaceOrderPageTests.VerifyThatOrderFormFitsOnPhoneSizeScreen`
Error at `PlaceOrderPageTests.java:505`:

```text
Cut off in the order form: [name, country, city, card, month, year] expected [true] but found [false]
```

![Fields of the Place order form run off the screen](evidence/BUG_DEMOBLAZE_024/PlaceOrderPageTests.VerifyThatOrderFormFitsOnPhoneSizeScreen-1.png)

[Screen recording](evidence/BUG_DEMOBLAZE_024/PlaceOrderPageTests.VerifyThatOrderFormFitsOnPhoneSizeScreen-1.webm)
