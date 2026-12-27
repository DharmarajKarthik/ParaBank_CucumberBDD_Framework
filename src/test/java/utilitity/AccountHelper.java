package utilitity;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Picks the account that can actually fund a transaction.
 * <p>
 * The accounts of the shared ParaBank user keep changing (earlier runs open accounts, pay bills and take loans),
 * and the order of the account drop-downs is not stable. Always choosing the first entry therefore ends up with an
 * empty or overdrawn account sooner or later, and the bank rejects the transfer / loan / new account.
 */
public class AccountHelper {

    private static final Pattern BALANCE = Pattern.compile("\"balance\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");

    private AccountHelper() {
    }

    /**
     * Selects, in the given account drop-down, the account with the highest balance.
     * Falls back to the first entry when the balances cannot be read.
     */
    public static void selectAccountWithMostFunds(WebDriver driver, WebElement dropdown) {
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(d -> dropdown.isDisplayed() && !new Select(dropdown).getOptions().isEmpty());
        Select select = new Select(dropdown);
        List<WebElement> options = select.getOptions();

        int bestIndex = 0;
        double bestBalance = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < options.size(); i++) {
            Double balance = readBalance(driver, options.get(i).getAttribute("value"));
            if (balance != null && balance > bestBalance) {
                bestBalance = balance;
                bestIndex = i;
            }
        }
        select.selectByIndex(bestIndex);
    }

    // Uses the same JSON service the ParaBank pages call themselves; the browser session is already authenticated
    private static Double readBalance(WebDriver driver, String accountId) {
        try {
            Object body = ((JavascriptExecutor) driver).executeAsyncScript(
                    "var done = arguments[arguments.length - 1];"
                            + "fetch('services_proxy/bank/accounts/' + arguments[0], {headers: {'Accept': 'application/json'}})"
                            + ".then(function (r) { return r.text(); })"
                            + ".then(function (t) { done(t); })"
                            + ".catch(function () { done(null); });",
                    accountId);
            if (body == null) {
                return null;
            }
            Matcher m = BALANCE.matcher(body.toString());
            return m.find() ? Double.valueOf(m.group(1)) : null;
        } catch (RuntimeException e) {
            return null;
        }
    }
}
