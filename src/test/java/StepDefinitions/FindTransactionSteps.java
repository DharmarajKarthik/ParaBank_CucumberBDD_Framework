package StepDefinitions;

import Factory.BaseClass;
import PageObjects.FindTransactionPage;
import PageObjects.TransferFundsPage;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Properties;

public class FindTransactionSteps {

    WebDriver driver;
    FindTransactionPage findTransactionPage;
    Properties p;

    // Account on which a test transaction was created by the "a transaction of amount ... exists" step
    String seededAccountId;

    @And("a transaction of amount {string} exists on one of the accounts")
    public void a_transaction_of_amount_exists_on_one_of_the_accounts(String amount) throws IOException {
        driver = BaseClass.getDriver();
        // The public ParaBank data can be reset at any time, so create the transaction we are going to search for
        TransferFundsPage transferFundsPage = new TransferFundsPage(driver);
        transferFundsPage.clickTransferFundsLink();
        transferFundsPage.enterAmount(amount);
        transferFundsPage.selectFromAccount();
        transferFundsPage.selectToAccount();
        seededAccountId = transferFundsPage.getSelectedFromAccountId();
        transferFundsPage.clickTransferButton();
        Assert.assertTrue(transferFundsPage.isTransferCompleteDisplayed(),
                "Could not create the test transaction of amount " + amount);
    }

    @When("the user navigates to Find Transactions")
    public void the_user_navigates_to_find_transactions() throws IOException {
        driver = BaseClass.getDriver();
        p = BaseClass.getProperties();
        findTransactionPage = new FindTransactionPage(driver);
        findTransactionPage.clickFindTransactionLink();
    }

    @And("selects an account to search transactions")
    public void selects_an_account_to_search_transactions() {
        if (seededAccountId != null) {
            findTransactionPage.selectAccountById(seededAccountId);
        } else {
            findTransactionPage.selectAccount();
        }
    }

    @And("searches for transactions by amount {string}")
    public void searches_for_transactions_by_amount(String amount) {
        findTransactionPage.enterAmount(amount);
        findTransactionPage.clickFindByAmount();
    }

    @And("searches for transactions by date {string}")
    public void searches_for_transactions_by_date(String date) {
        findTransactionPage.enterTransactionDate(date);
        findTransactionPage.clickFindByDate();
    }

    @And("searches for transactions by date range from {string} to {string}")
    public void searches_for_transactions_by_date_range(String fromDate, String toDate) {
        findTransactionPage.enterDateRange(fromDate, toDate);
        findTransactionPage.clickFindByDateRange();
    }

    @Then("the transaction results table should be displayed")
    public void the_transaction_results_table_should_be_displayed() {
        // The results table is hidden until the search response arrives (an empty table is a valid result)
        Assert.assertTrue(findTransactionPage.isTransactionTableDisplayed(), "Transaction results table not displayed");
    }

    @And("the transaction rows should be visible")
    public void the_transaction_rows_should_be_visible() {
        List<WebElement> rows = findTransactionPage.getTransactionRows();
        Assert.assertFalse(rows.isEmpty(), "No transaction rows visible in the results table");
    }

    @Then("no transactions should be found or an error message is shown")
    public void no_transactions_should_be_found_or_error_message_is_shown() {
        // Wait for the search to finish: either the (empty) results table or the error panel becomes visible
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.id("transactionTable")),
                ExpectedConditions.visibilityOfElementLocated(By.id("errorContainer"))));
        boolean noResultShown = findTransactionPage.isErrorDisplayed() || findTransactionPage.getTransactionRows().isEmpty();
        Assert.assertTrue(noResultShown, "Expected no transactions or error message, but results were shown");
    }
}
