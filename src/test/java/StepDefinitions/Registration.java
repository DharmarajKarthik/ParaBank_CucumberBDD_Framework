package StepDefinitions;

import PageObjects.RegisterPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utilitity.UiHelper;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Properties;


import static Factory.BaseClass.getDriver;
import static Factory.BaseClass.getProperties;

public class Registration {

    WebDriver driver;
    RegisterPage registerPage;
    Properties p;

    @Given("I navigate to the registration page")
    public void i_navigate_to_the_registration_page() throws IOException {

        driver = getDriver();

        p = getProperties();
        registerPage = new RegisterPage(driver);

        driver.get(p.getProperty("appURL"));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

       registerPage.clickRegisterLink();

    }
    @When("I enter valid registration details")
    public void i_enter_valid_registration_details() {
        registerPage.fillRegistrationForm(
                p.getProperty("firstname"),
                p.getProperty("lastname"),
                p.getProperty("address"),
                p.getProperty("city"),
                p.getProperty("state"),
                p.getProperty("zipCode"),
                p.getProperty("phoneNumber"),
                p.getProperty("ssn"),
                // ParaBank rejects duplicate usernames, so use a fresh one on every run to keep the test repeatable.
                // (The fixed user from config/Excel used by the login scenarios is created by TestUserSetup.)
                p.getProperty("username") + "_" + System.currentTimeMillis() % 1000000,
                p.getProperty("password"),
                p.getProperty("confirmPassword")
        );

    }
    @When("I submit the registration form")
    public void i_submit_the_registration_form() {

        registerPage.clickRegisterButton();


    }
    @Then("I should see a confirmation message")
    public void i_should_see_a_confirmation_message() {

        boolean successMessageDisplayed = driver.findElement(By.xpath("//p[contains(text(), 'Your account was created successfully. You are now logged in.')]")).isDisplayed();
        Assert.assertTrue(successMessageDisplayed, "Registration confirmation message not displayed");
    }

    @When("I leave registration details empty")
    public void i_leave_registration_details_empty() {

        registerPage.clickRegisterButton();

    }

    @Then("I should see a the error message for the missing fields")
    public void i_should_see_a_the_error_message_for_the_missing_fields() {

        List<WebElement> errorsdisplayed = UiHelper.waitForVisibleErrors(driver, 10);
        Assert.assertFalse(errorsdisplayed.isEmpty(), "No validation errors displayed");
    }
}
