# CHANGES - TestNG migration, end-to-end fixes and hardening

Branch: `feature/testng-e2e-fixes`

Verified by running the full suite through the Maven wrapper (`mvnw.cmd test`), with the browser visible and with
`-Dheadless=true`, against the live site https://parabank.parasoft.com/parabank/.
Final result: **24 scenarios, 0 failures, BUILD SUCCESS**, repeated twice in a row (so the suite is repeatable).

---

## 1. TestNG status and migration

**Finding:** the project was *not* set up with TestNG. It used JUnit 4 (`cucumber-junit`, `junit` 4.13.2, JUnit Jupiter),
JUnit runners (`@RunWith(Cucumber.class)`) and `org.junit.Assert` in the step definitions.

| Area | Before | After |
|------|--------|-------|
| `pom.xml` dependencies | `cucumber-junit`, `junit:4.13.2`, `junit-jupiter-*`, `cucumber-core` | `cucumber-testng` 7.34.3, `org.testng:testng` 7.13.0 |
| Runners (`src/test/java/TestRunner`) | 10 JUnit runners + `MasterRunner` (JUnit suite) | 10 runners extending `AbstractTestNGCucumberTests` with `io.cucumber.testng.CucumberOptions` |
| Master suite | `MasterRunner.java` | `testng.xml` (runs all runners in order; file name overridable with `-Dsuite.file=...`) |
| Surefire | default JUnit provider | `maven-surefire-plugin` 3.5.5 configured with `suiteXmlFiles` -> `testng.xml` |
| Assertions in step definitions | `org.junit.Assert` (message first) | `org.testng.Assert` (message last); all argument orders converted, vague messages improved |
| Cucumber option `publish = true` | Present in runners (publishes reports to the public cucumber.io cloud) | Removed |

Files: `pom.xml`, `testng.xml` (new), `TestRunner/*Runner.java` (all 10), `TestRunner/MasterRunner.java` (deleted),
all `StepDefinitions/*.java` that used assertions.

---

## 2. Failures found when the project was executed, and the fixes

The first run (after the TestNG migration only) gave **24 scenarios / 18 passed / 6 failed**. Investigating the live
site showed the application UI had changed since the tests were written and several checks were passing for the
wrong reason.

### 2.1 Real failures
| Failing scenario(s) | Root cause | Fix |
|--------------------|------------|-----|
| **Find Transactions** (4 scenarios) | Find buttons are now `id="findByAmount"` etc.; the locators used removed `ng-click` attributes. Results are shown in `#transactionBody`, and an empty result is an empty table (no message). | `FindTransactionPage`: id locators, new row locator, `isErrorDisplayed()`, wait for the AJAX-filled account list. `FindTransactionSteps`: rewritten result checks. |
| **Find by amount "20"** (data dependent) | Required an existing 20.00 transaction on whichever account was first in an unordered dropdown. | New step *"a transaction of amount ... exists on one of the accounts"* (added to `FindTransaction.feature`) creates the transaction, remembers the account and the search selects that account. |
| **Transfer Funds success / Bill Pay success** | "See Account Activity" is now plain text, not a link. Bill-pay success locator `//*[contains(.,'was successful')]` matched the whole `<html>` element. | `TransferFundsPage` / `BillPayPage` locators scoped to `#showResult` / `#billpayResult`. |
| **Transfer with amount `0`** | ParaBank accepts a 0 (and negative) transfer, so "zero amount fails" can never be true. The test only passed before because its check was vacuous (see 2.2). | Scenario changed to a **non-numeric amount `abc`**, which ParaBank genuinely rejects (`TransferFunds.feature`). |
| **Registration** not repeatable | ParaBank rejects duplicate usernames; the fixed username worked only once. | Registration uses `<username>_<random>`. |
| **Login success** broke after earlier runs | `ContactInfoPage` edited the form before the page's AJAX call filled it in, so the first name became `SajaneeshSajaneesh` and the welcome-message check failed. | `ContactInfoPage.waitForProfileLoaded()` before editing/clearing fields. |
| **Loan approved / bill pay / transfer / open account** failures after several runs | Always used the first account of an unstable dropdown. That account is often empty/overdrawn -> "We cannot grant a loan in that amount with your available funds". | New `utilitity/AccountHelper` picks the account with the highest balance (reads `services_proxy/bank/accounts/{id}`); used for all "from account" selections. Falls back to the first account if balances cannot be read. |
| Random scenario failure at start-up: `maximizeCurrentWindow ... Runtime.evaluate wasn't found` | Intermittent ChromeDriver failure when maximizing right after launch. | Chrome/Edge start with `--start-maximized`; the maximize call in `Hooks` is best-effort. Redundant extra maximize calls in `CommonSteps`, `Login`, `Registration` removed. |

### 2.2 Checks that passed without really checking anything (made meaningful)
ParaBank keeps every validation message in the DOM (hidden) and only displays it on error. Checks such as
`presenceOfElementLocated(//p[@class='error'])`, `findElements(//span[@class='error'])` non-empty were therefore
**always true**. New `utilitity/UiHelper.waitForVisibleErrors()` waits for an error that is displayed and has text.
Applied to: Transfer, Request Loan, Bill Pay (missing payee / account mismatch - now also checks the message text),
Contact Info and Registration negative scenarios. The "Transfer Complete!" / "Loan Request Processed" headers are
also asserted to be **not** displayed on the negative paths.

---

## 3. Robustness improvements

| Change | File(s) |
|--------|---------|
| **Self-healing test user:** the public ParaBank DB is reset periodically. Once per JVM, `TestUserSetup` logs in with the Excel credentials and registers the user if the login is rejected. | `utilitity/TestUserSetup.java` (new), `Hooks.java` |
| `BaseClass`: unsupported browser / OS / `execution_env` now throws a clear `IllegalArgumentException` instead of returning `null` and ending in a `NullPointerException`; config file is closed (try-with-resources); added **headless** mode; any config value can be overridden with `-D` (e.g. `-Dbrowser=firefox -Dheadless=true`); `quitDriver()` nulls the static driver. | `Factory/BaseClass.java`, `config.properties` (`headless=false`) |
| `Hooks`: `@After` is null-safe and always quits the browser (even when the screenshot fails). Screenshot is taken once at the end of a failed scenario instead of after *every* step of a failed scenario. | `StepDefinitions/Hooks.java` |
| `DataReader`: workbook closed (try-with-resources), clear error for a missing sheet, blank rows skipped. | `utilitity/DataReader.java` |
| Windows-only path `"\\testdata\\..."` replaced with `Paths.get(...)` (works on Linux/macOS/CI). | `CommonSteps.java`, `Login.java` |
| **Maven wrapper** added so Maven need not be installed (Maven 3.9.16). | `mvnw`, `mvnw.cmd`, `.mvn/` |
| Log4j root level `All` -> `info` (POI/Selenium were writing huge DEBUG/TRACE logs). | `log4j2.xml` |
| Generated artifacts (`logs/`, `test-output/`) removed from version control and git-ignored. | `.gitignore` |

---

## 4. Dependency updates (security policy: latest stable versions)

| Dependency | Before | After |
|-----------|--------|-------|
| selenium-java | 4.43.0 | 4.55.0 |
| log4j-core / log4j-api | 2.20.0 | 2.26.1 |
| poi / poi-ooxml | 5.2.3 | 5.5.1 |
| commons-io | 2.11.0 | 2.22.0 |
| commons-lang3 | 3.12.0 | 3.22.0 |
| extentreports | 5.0.9 | 5.1.2 |
| testng (new) | - | 7.13.0 |
| cucumber-java | 7.34.3 | 7.34.3 (unchanged) |
| `webdrivermanager` | 5.3.2 (unused) | removed (Selenium Manager resolves drivers) |
| `selenium-chrome-driver` | 4.43.0 (redundant) | removed (already part of `selenium-java`) |
| `junit`, `junit-jupiter-*`, `cucumber-junit`, `cucumber-core` | present | removed |

Cucumber was intentionally **not** moved to 8.x: `extentreports-cucumber7-adapter` (used for reports) targets Cucumber 7.

---

## 5. Documentation
`README.md` updated: TestNG instead of JUnit, new dependency versions, project structure, Maven-wrapper commands,
headless / `-D` overrides, `-Dsuite.file`, tag filtering and IDE instructions.

---

## 6. Known limitations / notes
- The tests run against the **shared public ParaBank demo site**, which can be slow, reset or go down. The
  self-healing user setup covers resets; it cannot cover the site being unreachable.
- Each run slightly drains the test user's balance (e.g. bill payments). `AccountHelper` always chooses the account
  with the most funds, so many consecutive runs are fine; the funds only recover when ParaBank resets its database.
- The "zero amount transfer" negative scenario was replaced (see 2.1) because the application allows it - that is
  application behaviour, not a test defect.
- Scenarios still share one user and run sequentially (no parallel execution).

## 7. How to run
```
mvnw.cmd clean test                                  # all scenarios, visible browser
mvnw.cmd clean test -Dheadless=true                  # headless
mvnw.cmd test -Dcucumber.filter.tags="@sanity"       # tag filter
mvnw.cmd test -Dsuite.file=my-suite.xml              # custom TestNG suite
```
Reports: `target/cucumber-reports/*.html` and `test-output/` (Extent reports).
