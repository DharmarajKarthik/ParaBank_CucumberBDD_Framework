package StepDefinitions;

import Factory.BaseClass;
import PageObjects.RequestLoanPage;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utilitity.UiHelper;

import java.io.IOException;
import java.util.Properties;

public class RequestLoanSteps {

    WebDriver driver;
    RequestLoanPage requestLoanPage;
    Properties p;

    @When("the user navigates to Request Loan")
    public void the_user_navigates_to_request_loan() throws IOException {
        driver = BaseClass.getDriver();
        p = BaseClass.getProperties();
        requestLoanPage = new RequestLoanPage(driver);
        requestLoanPage.clickRequestLoanLink();
    }

    @And("enters loan amount {string}")
    public void enters_loan_amount(String amount) {
        requestLoanPage.enterLoanAmount(amount);
    }

    @And("enters down payment {string}")
    public void enters_down_payment(String downPayment) {
        requestLoanPage.enterDownPayment(downPayment);
    }

    @And("selects a source account for the loan")
    public void selects_a_source_account_for_the_loan() {
        requestLoanPage.selectFromAccount();
    }

    @And("clicks Apply Now button")
    public void clicks_apply_now_button() {
        requestLoanPage.clickApplyNow();
    }

    @Then("the loan message {string} should be displayed")
    public void the_loan_message_should_be_displayed(String expectedMessage) {
        if ("Loan Request Processed".equals(expectedMessage)) {
            Assert.assertTrue(requestLoanPage.isLoanRequestProcessedDisplayed(), "Loan Request Processed message not displayed");
        }
    }

    @And("the loan status should be {string}")
    public void the_loan_status_should_be(String expectedStatus) {
        if ("Approved".equalsIgnoreCase(expectedStatus)) {
            Assert.assertTrue(requestLoanPage.isLoanApproved(), "Loan was expected to be Approved but it was not");
        } else if ("Denied".equalsIgnoreCase(expectedStatus)) {
            Assert.assertTrue(requestLoanPage.isLoanDenied(), "Loan was expected to be Denied but it was not");
        }
    }

    @And("a new loan account number should be generated")
    public void a_new_loan_account_number_should_be_generated() {
        String loanAccountId = requestLoanPage.getNewLoanAccountId();
        Assert.assertNotNull(loanAccountId, "New loan account ID is null");
        Assert.assertFalse(loanAccountId.trim().isEmpty(), "New loan account ID is empty");
    }

    @Then("a validation error should be displayed for invalid loan amount")
    public void a_validation_error_should_be_displayed_for_invalid_loan_amount() {
        // The error must actually be visible (hidden placeholders exist in the DOM all the time)
        Assert.assertFalse(UiHelper.waitForVisibleErrors(driver, 10).isEmpty(),
                "Expected a visible validation error for invalid loan amount");
        Assert.assertTrue(driver.findElements(By.xpath("//h1[normalize-space()='Loan Request Processed']")).stream()
                        .noneMatch(WebElement::isDisplayed),
                "Loan Request Processed must not be shown for an invalid loan amount");
    }
}
