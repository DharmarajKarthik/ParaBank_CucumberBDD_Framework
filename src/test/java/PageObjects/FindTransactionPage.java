package PageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class FindTransactionPage extends DriverBasePage {

    public FindTransactionPage(WebDriver driver) {
        super(driver);
    }

    @FindBy(xpath = "//a[normalize-space()='Find Transactions']")
    WebElement findTransactionLink;

    @FindBy(id = "accountId")
    WebElement accountDropdown;

    @FindBy(id = "transactionId")
    WebElement transactionIdField;

    @FindBy(id = "transactionDate")
    WebElement transactionDateField;

    @FindBy(id = "fromDate")
    WebElement fromDateField;

    @FindBy(id = "toDate")
    WebElement toDateField;

    @FindBy(id = "amount")
    WebElement amountField;

    @FindBy(id = "findById")
    WebElement findByIdButton;

    @FindBy(id = "findByDate")
    WebElement findByDateButton;

    @FindBy(id = "findByDateRange")
    WebElement findByDateRangeButton;

    @FindBy(id = "findByAmount")
    WebElement findByAmountButton;

    @FindBy(id = "transactionTable")
    WebElement transactionTable;

    @FindBy(id = "errorContainer")
    WebElement errorContainer;

    public void clickFindTransactionLink() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(findTransactionLink));
        findTransactionLink.click();
    }

    public void selectAccount() {
        waitForAccountsLoaded();
        new Select(accountDropdown).selectByIndex(0);
    }

    public void selectAccountById(String accountId) {
        waitForAccountsLoaded();
        new Select(accountDropdown).selectByValue(accountId);
    }

    // The account list is filled in by an AJAX call after the page loads
    private void waitForAccountsLoaded() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOf(accountDropdown));
        wait.until(d -> !new Select(accountDropdown).getOptions().isEmpty());
    }

    public void enterTransactionId(String txnId) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOf(transactionIdField));
        transactionIdField.clear();
        transactionIdField.sendKeys(txnId);
    }

    public void enterTransactionDate(String date) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOf(transactionDateField));
        transactionDateField.clear();
        transactionDateField.sendKeys(date);
    }

    public void enterDateRange(String fromDate, String toDate) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOf(fromDateField));
        fromDateField.clear();
        fromDateField.sendKeys(fromDate);
        toDateField.clear();
        toDateField.sendKeys(toDate);
    }

    public void enterAmount(String amount) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOf(amountField));
        amountField.clear();
        amountField.sendKeys(amount);
    }

    public void clickFindByAmount() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(findByAmountButton));
        findByAmountButton.click();
    }

    public void clickFindByDate() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(findByDateButton));
        findByDateButton.click();
    }

    public void clickFindByDateRange() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(findByDateRangeButton));
        findByDateRangeButton.click();
    }

    public boolean isTransactionTableDisplayed() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOf(transactionTable));
        return transactionTable.isDisplayed();
    }

    public List<WebElement> getTransactionRows() {
        return driver.findElements(By.xpath("//tbody[@id='transactionBody']/tr"));
    }

    // ParaBank shows an empty result table (not a message) when nothing matches, or an error panel on failure
    public boolean isErrorDisplayed() {
        return errorContainer.isDisplayed();
    }
}
