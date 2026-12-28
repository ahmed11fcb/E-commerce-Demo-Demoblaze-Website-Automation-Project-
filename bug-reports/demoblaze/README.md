# Bug reports: demoblaze

- **Run:** 2026-12-28, `mvn test "-Dvideo=true"` (whole suite, 4 threads, Chromium, visible browsers)
- **Totals:** 186 tests, 141 passed, 45 failed, 0 broken, 0 skipped
- **Result:** the 45 failures come from 26 known bugs (6 high, 12 medium, 8 low). No new bugs were found.

Each report has the steps to reproduce, and a screenshot and a screen recording of every failed test.

## Bugs

| Bug | Title | Severity | Failed tests |
|---|---|---|---|
| [BUG_DEMOBLAZE_001](BUG_DEMOBLAZE_001.md) | Order can be placed with an empty cart | High | 1 |
| [BUG_DEMOBLAZE_002](BUG_DEMOBLAZE_002.md) | Order accepted when Name and Credit card contain only spaces | High | 1 |
| [BUG_DEMOBLAZE_003](BUG_DEMOBLAZE_003.md) | No validation of credit card number, month or year on Place order | High | 6 |
| [BUG_DEMOBLAZE_016](BUG_DEMOBLAZE_016.md) | Guests who enter on a product or cart link share one cart with other visitors | High | 3 |
| [BUG_DEMOBLAZE_021](BUG_DEMOBLAZE_021.md) | Contact form thanks the visitor but sends nothing | High | 1 |
| [BUG_DEMOBLAZE_025](BUG_DEMOBLAZE_025.md) | Cart hides a product that fails to load and the order is confirmed with a total that is too low | High | 2 |
| [BUG_DEMOBLAZE_004](BUG_DEMOBLAZE_004.md) | Purchase confirmation date is one month behind | Medium | 1 |
| [BUG_DEMOBLAZE_005](BUG_DEMOBLAZE_005.md) | Previous does not show the original first page | Medium | 2 |
| [BUG_DEMOBLAZE_006](BUG_DEMOBLAZE_006.md) | Next ignores the selected category and shows other categories' products | Medium | 1 |
| [BUG_DEMOBLAZE_007](BUG_DEMOBLAZE_007.md) | Sign up accepts whitespace-only username and password | Medium | 2 |
| [BUG_DEMOBLAZE_008](BUG_DEMOBLAZE_008.md) | Username is not trimmed: padded usernames create look-alike accounts | Medium | 1 |
| [BUG_DEMOBLAZE_009](BUG_DEMOBLAZE_009.md) | Contact form sends with empty fields and an invalid email | Medium | 3 |
| [BUG_DEMOBLAZE_011](BUG_DEMOBLAZE_011.md) | Unknown product id shows `undefined` instead of a not-found message | Medium | 2 |
| [BUG_DEMOBLAZE_017](BUG_DEMOBLAZE_017.md) | Product images do nothing after Next or Previous | Medium | 2 |
| [BUG_DEMOBLAZE_018](BUG_DEMOBLAZE_018.md) | Clicking OK quickly after a purchase leaves the user on the cart with the order form open | Medium | 1 |
| [BUG_DEMOBLAZE_020](BUG_DEMOBLAZE_020.md) | Log in form keeps the username and password after it is closed | Medium | 1 |
| [BUG_DEMOBLAZE_024](BUG_DEMOBLAZE_024.md) | Form fields run off the right edge of a phone screen | Medium | 4 |
| [BUG_DEMOBLAZE_029](BUG_DEMOBLAZE_029.md) | Bought products stay in the cart if OK is clicked before the site has emptied it | Medium | 1 |
| [BUG_DEMOBLAZE_012](BUG_DEMOBLAZE_012.md) | Form labels are bound to the wrong inputs | Low | 2 |
| [BUG_DEMOBLAZE_013](BUG_DEMOBLAZE_013.md) | Pressing Enter in the Log in form does not submit | Low | 1 |
| [BUG_DEMOBLAZE_014](BUG_DEMOBLAZE_014.md) | Non-numeric product id shows a blank page | Low | 1 |
| [BUG_DEMOBLAZE_015](BUG_DEMOBLAZE_015.md) | Empty cart shows a blank Total instead of 0 | Low | 1 |
| [BUG_DEMOBLAZE_019](BUG_DEMOBLAZE_019.md) | Add-to-cart alert differs for logged-in users | Low | 1 |
| [BUG_DEMOBLAZE_022](BUG_DEMOBLAZE_022.md) | Phone menu is open on load, so the first tap on the menu button does nothing | Low | 1 |
| [BUG_DEMOBLAZE_023](BUG_DEMOBLAZE_023.md) | Menu links are cut off on the cart page of a phone | Low | 1 |
| [BUG_DEMOBLAZE_028](BUG_DEMOBLAZE_028.md) | Sign up and order forms keep their values after they are closed | Low | 2 |

## Not application bugs

None. No failure in this run was caused by a test or environment problem.

## Not reproduced

None.

## Known bugs without a failed test

BUG_DEMOBLAZE_010, BUG_DEMOBLAZE_026 and BUG_DEMOBLAZE_027 had no failed test in this run, so they have no report here. They are described in the [exploration report](../../test-cases/demoblaze/exploration-report.md).
