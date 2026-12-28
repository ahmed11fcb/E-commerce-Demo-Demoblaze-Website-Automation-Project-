---
name: automate-test-case
description: Automate manual/functional test cases as Playwright Java + TestNG UI tests in this project's parallel-safe Page Object Model framework (pages extend BasePage, test classes extend utils.Base and use getPage(), page objects created per test), writing every test in the Arrange-Act-Assert (AAA / triple A) pattern. Use whenever the user asks to automate, write, add, generate or convert a test case, test scenario, user story or bug repro into an automated test, or asks for new page objects, locators or test classes for the app under test (demoblaze).
---

# Automate test cases (Playwright Java + TestNG, POM, parallel, AAA)

Turn a test case into an automated test that looks like it was written by the
author of this framework. Structure **every** test method as
**Arrange → Act → Assert**, and keep it **safe to run in parallel**.

## 1. Know the framework before writing anything

Stack: Java 17, Maven, `com.microsoft.playwright:playwright`, TestNG, and
`io.qameta.allure:allure-testng` for reporting (test scope, listener registers
itself). **Dependencies are frozen** (see `CLAUDE.md`): don't add, remove,
upgrade or downgrade any dependency or plugin in `pom.xml` (no AssertJ, Selenium,
Lombok, …) unless the user explicitly asks.

| Layer | Location | Role |
|---|---|---|
| Config | `src/main/resources/testing.properties` | `url`, `browser` (`chromium`/`firefox`), `headless`. Any key can be overridden with `-D<key>=<value>` |
| `utils.ConfigReader` | `src/main/java/utils/` | Singleton: `ConfigReader.getInstance().intiProp()`. Read-only after load |
| `utils.BrowserFactory` | `src/main/java/utils/` | One isolated session: `openBrowser(Properties)`, `getPage()`, `tearDown()` |
| `utils.Base` | `src/main/java/utils/` | Holds one `BrowserFactory` **per thread** (`ThreadLocal`). `@BeforeMethod SetUp()` opens the browser **and navigates to `url`**. `@AfterMethod close()` tears it down. Exposes `getPage()`, `url`, `properties` |
| `pages.BasePage` | `src/main/java/pages/` | `getPage()`, `clickOnElement(Locator)`, `fillTextInElement(Locator, String)`, `getElement(String)` |
| Page objects | `src/main/java/pages/*Page.java` | One class per screen/modal, extends `BasePage` |
| Tests | `src/test/java/*Tests.java` | Default package, one class per page, extends `Base` |
| Parallel config | `pom.xml` (surefire) | `parallel=methods`, `threadCount=${threads}` (default 4), data-provider rows in parallel, `forkCount=0` |
| Reporting | `pom.xml` (allure-maven, clean, resources) | Every `mvn test` clears `target/allure-results`, keeps report history, runs the tests, then builds `target/allure-report/index.html` (single file). `testFailureIgnore=true` by default so the report is built even when tests fail |
| Known defects | `@Test(groups = "knownBug", description = "BUG_<SITE>_<NNN>: ...")` | Tests that assert correct behaviour a known bug breaks. Exclude with `-DexcludedGroups=knownBug` |

Always open the existing page objects and test classes first (`Glob` for
`src/main/java/pages/*.java` and `src/test/java/*.java`). They change over time,
and you must reuse what exists instead of duplicating locators or methods.

## 2. Workflow

1. **Understand the test case.** Pull out the title, preconditions, test data,
   steps and expected result. If the expected result is missing or ambiguous,
   ask the user. Never invent an expected result.
2. **Map steps to page objects.** For each step, find an existing page method.
   Add missing ones to the right page (section 3). A new screen or modal gets a
   new `XxxPage extends BasePage`.
3. **Find locators on the real site** when a needed locator doesn't exist yet.
   Inspect the live page with
   `node .claude/explorer/explore.mjs <url> --actions <steps.json>` (it prints
   fields, buttons, links, selectors and alert texts) or another browser tool.
   Otherwise ask the user for the HTML or locator. Don't guess selectors.
4. **Write the test** in the matching `XxxPageTests` class (create it if
   missing), following sections 4–6.
5. **Compile, then run** (section 7): the new test alone, then the whole suite
   in parallel. Fix failures your code caused. Report anything that looks like
   an application bug or flaky site behaviour instead of weakening the
   assertion.
6. **Report back**: which test method covers which test case, files changed,
   and the run result.
7. Optionally ask the `automate-test-reviewer` agent to review the new tests.

## 3. Page object conventions

```java
package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class ContactPage extends BasePage {

    private final Locator ContactEmail = getPage().locator("#recipient-email");
    private final Locator SendMessageButton = getPage().locator("//button[text()='Send message']");

    public ContactPage(Page page) {
        super(page);
    }

    public void fillContactEmail(String email) {
        fillTextInElement(ContactEmail, email);
    }

    public void clickOnSendMessage() {
        clickOnElement(SendMessageButton);
    }

    public Locator getContactEmail() {
        return ContactEmail;
    }
}
```

- Locators are `private final Locator` fields with **PascalCase** names, built
  with `getPage().locator(...)` (CSS id/class or XPath by text, as the existing
  pages do) or `getPage().getByRole/getByText(...)` when that is clearer.
  `getByText` takes visible text, never an XPath.
- Inside a chained locator, scope XPath to the parent: `xpath=(.//td)[3]`, not
  `(//td)[3]`.
- Interactions go through `clickOnElement(...)` / `fillTextInElement(...)` from
  `BasePage`. Don't call `.click()` / `.fill()` directly on fields in new code.
- Method names are camelCase verbs: `clickOnXxx()`, `fillXxx(...)`,
  `selectXxx(...)`, or business flows like `login(username, password)` and
  `addProductToTheCart(name)`.
- Getters for assertions return either a `Locator` (`getWelcomeMessage()`) for
  Playwright web-first assertions, or a `String`/`int`
  (`getWelcomeMessageText()`, `totalCartCalculation()`) for value assertions.
- **No assertions inside page objects.** Pages expose state; tests assert.
- Dynamic elements (lists, rows, cards) use
  `Locator.filter(new Locator.FilterOptions().setHasText(...))`, like
  `HomePage`/`CartPage`.
- A page method that navigates to another screen may create that page object
  internally (as `HomePage.addProductToTheCart` uses `ProductPage`).
- **No `static` fields** holding a `Page`, `Locator` or test state in page
  objects. Every page object belongs to one test's `Page`.

## 4. Test class conventions (parallel-safe)

```java
import org.testng.annotations.Test;
import pages.ContactPage;
import pages.HomePage;
import utils.Base;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class ContactPageTests extends Base {
    private final String testEmail = "qa.contact@example.com";

    @Test
    public void VerifyThatContactModalClosesAfterSendingMessage() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ContactPage contactPage = new ContactPage(getPage());
        homePage.clickOnContact();
        contactPage.fillContactEmail(testEmail);

        // Act
        contactPage.clickOnSendMessage();

        // Assert
        assertThat(contactPage.getContactEmail()).isHidden();
    }
}
```

TestNG runs test **methods** in parallel on the **same instance** of the test
class. Any instance field one test writes can be overwritten by another thread.
So:

- Class `<Page>Tests extends Base`, default package (no `package` line), in
  `src/test/java/`.
- **Use `getPage()`.** There is no `page` field. The browser session is per
  thread.
- **Create page objects as local variables in Arrange**
  (`HomePage homePage = new HomePage(getPage());`). Never store page objects,
  Locators, read values or anything else a test changes in instance fields, and
  never assign fields in `@BeforeMethod`.
- Instance fields are only for constant test data: `private final String ...`.
- No `static` mutable state (counters, shared lists, "current user").
- `Base.SetUp()` already opens the browser and navigates to `url`, so most
  classes need **no `@BeforeMethod`**. Steps such as opening a modal or logging
  in go in each test's Arrange. If a class truly needs extra per-test setup,
  it may only act on `getPage()` and must not assign instance fields. Never
  re-implement browser setup or teardown.
- **Each test must be independent**: no `dependsOnMethods`, no relying on
  another test's data or order. Each test has its own browser context, so
  cookies, cart and login don't leak between tests.
- **Data that the app keeps across tests must be unique per test** (sign-up
  usernames, emails, order names): add a suffix such as
  `"qa_user_" + System.nanoTime()`. Read-only shared data (an existing login,
  product names) is fine.
- Test method names: `VerifyThat<ExpectedBehaviour>` in PascalCase.
- Data-driven tests: `@DataProvider(name = "...", parallel = true)` returning
  `Object[][]`. Every row must carry its own expected result, or every row must
  share the same one.
- Never hardcode the base URL. Use `url` from `Base` (for example
  `url + "index.html"`).
- Assertions:
  - UI state (visible, text, URL, count, value): Playwright
    `assertThat(locator|page)`. It auto-waits, so prefer it.
  - Computed values (prices, totals, parsed text, alert messages):
    `org.testng.Assert` `assertEquals(actual, expected)` / `assertTrue(...)`.
  - Use `org.testng.Assert` only, never `org.testng.AssertJUnit` (its argument
    order is reversed).
- No `Thread.sleep` or `page.waitForTimeout`. Wait with `locator.waitFor()`,
  web-first assertions, `page.waitForResponse(...)`, `page.waitForCondition(...)`
  or the helpers in section 6.
- Remove unused imports.

## 5. The AAA rules (mandatory for every test)

Every `@Test` method body has exactly three commented sections, in this order,
separated by a blank line:

```java
// Arrange
...page objects, preconditions and test data for this test...

// Act
...the single behaviour under test...

// Assert
...verification only...
```

**Arrange**
- Create the page objects the test uses (local variables).
- Everything needed to reach the precondition state: opening a modal, logging
  in, adding items to the cart, building expected values
  (`String expectedWelcomeMessage = "Welcome " + ValidUsername;`), and reading
  "before" values
  (`String priceFromHome = homePage.getProductPrice(testProduct).substring(1);`).

**Act**
- One user action or one business flow that is the subject of the test
  (`loginPage.login(username, password);`, `homePage.clickOnCart();`).
- Read the "after" value right after the action (for example
  `int totalFromCart = cartPage.totalCartCalculation();` or
  `String actualAlert = loginPage.loginAndGetAlertMessage(u, p);`) at the end of
  Act, so Assert only compares.
- If a test needs two separate behaviours verified, write two tests.
- **Exception: end-to-end journeys** (class `EndToEndTests`, manual cases `TC_E2E_*` in
  `test-cases/demoblaze/e2e.md`). The whole journey is the Act. After each stage, store a
  checkpoint value in a local variable (alert text, welcome text, cart titles and total,
  confirmation text); Assert then compares them all. Arrange still holds only page objects,
  test data and the starting state.

**Assert**
- Only assertions: no clicks, fills, navigation, waits or page-object creation.
- Assert the expected result from the test case. Several assertions are fine
  when they all check the outcome of the same Act.
- Every test has at least one assertion.

Example from this project:

```java
@Test(dataProvider = "InvalidLoginData")
public void VerifyThatUserCannotLoginWithInvalidCredentials(String username, String password, String expectedAlert) {
    // Arrange
    HomePage homePage = new HomePage(getPage());
    LoginPage loginPage = new LoginPage(getPage());
    homePage.clickOnLogin();

    // Act
    String actualAlert = loginPage.loginAndGetAlertMessage(username, password);

    // Assert
    assertEquals(actualAlert, expectedAlert);
    assertThat(loginPage.getWelcomeMessage()).isHidden();
}
```

## 6. demoblaze helpers: reuse instead of writing your own waits

- `ProductPage.clickOnAddToCart()` waits for the `addtocart` request to finish,
  so the item is saved before the test moves on.
  `HomePage.addProductToTheCart(name)` clicks the product's title link, then
  calls it.
- `CartPage.waitForNumberOfProducts(n)` waits until the cart shows `n` rows.
  Call it in **Act** before reading values that depend on every row (for
  example `totalCartCalculation()`).
- `LoginPage.loginAndGetAlertMessage(user, pass)` logs in and returns the native
  alert text (`"Wrong password."`, `"User does not exist."`). For other alerts,
  follow the same pattern: `getPage().onceDialog(...)` registered before the
  action, then `getPage().waitForCondition(...)`.
- `CartPage.openCartAndGetSavedItemCount(url)` returns how many items the server saved in the cart
  (from the `viewcart` response). Use it to check that a cart is **empty**: `hasCount(0)` or
  `waitForNumberOfProducts(0)` also pass before the rows are drawn, so they can't prove emptiness.
- `PlaceOrderPage.purchaseAndGetAlertMessageOrNull()` returns the rejection alert, or `null` if the order
  was confirmed instead, without waiting for a timeout. Use it for "purchase is rejected" tests.
- `PlaceOrderPage.confirmOrderAndReturnHome()` clicks OK and waits for the navigation without checking
  the URL, so the test can read `getPage().url()` and assert it.
- `BasePage.recordDialogs()` / `recordConsoleErrors()`: call in **Arrange**, assert the returned list is
  empty in **Assert** when the expected result says "no alert" or "no console errors". Don't combine
  `recordDialogs()` with an `...AndGetAlertMessage` helper in the same test.
- Need a part of a component (row images, card prices, bold text)? Add a getter to the page
  (`cartPage.getRowImages()`, `homePage.getProductPrices()`); tests don't chain `.locator(...)`/`.filter(...)`.
- Regex URL checks: escape with `url.replace(".", "\\.")`, not `Pattern.quote` (Playwright runs the
  regex in the browser, which doesn't support `\Q..\E`).
- Without a dialog handler, Playwright auto-dismisses alerts (for example
  "Product added").

## 7. Build and run

Maven is on the PATH (`mvn`). From the project root:

```bash
mvn -q test-compile                                              # compile check
mvn test -Dtest=CartPageTests#VerifyThatSameProductsPriceIsAdded # one test
mvn test -Dtest=CartPageTests                                    # one class (methods in parallel)
mvn test                                                         # whole suite, 4 threads
mvn test -Dthreads=2                                             # change parallelism
mvn test -Dheadless=true                                         # no browser windows (recommended in parallel)
mvn test -Dbrowser=firefox                                       # any testing.properties key
mvn test -Dheadless=true -DexcludedGroups=knownBug               # stable suite (skip tests of known defects)
mvn test -DtestFailureIgnore=false                               # CI gate: build fails on test failures
mvn allure:serve                                                 # open the latest results in a browser
```

- Every `mvn test` run produces the Allure report at
  `target/allure-report/index.html`. Check it (or the console summary) after a run.
  Because failures don't stop the build by default, read the `Tests run: …
  Failures: …` line instead of trusting `BUILD SUCCESS`.

- Don't change the committed `testing.properties` to make a run pass. Use `-D`
  overrides.
- `forkCount=0` in `pom.xml` is deliberate: on this machine the forked test JVM
  gets killed at random ("The forked VM terminated without properly saying
  goodbye"). Don't remove it.
- A new test is done only when it passes alone **and** in a full parallel run
  (`mvn test -Dheadless=true -DexcludedGroups=knownBug` shows `Failures: 0`).
  A test for a confirmed application bug goes in the `knownBug` group with the
  bug ID in `description`, instead of weakening its assertion. A test that passes alone but fails in parallel
  shares state: recheck section 4.
- demoblaze is a public demo site and can be slow. If a test fails on timing,
  fix the wait strategy, not the assertion.
