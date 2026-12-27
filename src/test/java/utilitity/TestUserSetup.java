package utilitity;

import Factory.BaseClass;
import PageObjects.LoginPage;
import PageObjects.RegisterPage;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;

/**
 * Makes sure the user stored in testdata/Parabank_Testdata.xlsx exists on the ParaBank server.
 * <p>
 * The public ParaBank demo database is reset from time to time, which would otherwise make every
 * post-login scenario fail. The check runs once per JVM and only registers the user when the login is rejected.
 */
public class TestUserSetup {

    private static boolean verified = false;

    private TestUserSetup() {
    }

    public static synchronized void ensureTestUserExists(WebDriver driver) throws IOException {
        if (verified) {
            return;
        }
        Properties p = BaseClass.getProperties();
        List<HashMap<String, String>> creds = DataReader.readData(
                Paths.get(System.getProperty("user.dir"), "testdata", "Parabank_Testdata.xlsx").toString(), "LoginCreds");
        String username = creds.get(0).get("username").trim();
        String password = creds.get(0).get("password").trim();

        driver.get(p.getProperty("appURL"));
        LoginPage loginPage = new LoginPage(driver);
        loginPage.PassUsername(username);
        loginPage.PassPassword(password);
        loginPage.clickLoginButton();

        By logoutLink = By.xpath("//a[contains(@href,'logout')]");
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(logoutLink));
        } catch (TimeoutException loginRejected) {
            register(driver, p, username, password);
        }
        driver.manage().deleteAllCookies();
        verified = true;
    }

    private static void register(WebDriver driver, Properties p, String username, String password) {
        driver.get(p.getProperty("appURL"));
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.clickRegisterLink();
        registerPage.fillRegistrationForm(
                p.getProperty("firstname"), p.getProperty("lastname"), p.getProperty("address"),
                p.getProperty("city"), p.getProperty("state"), p.getProperty("zipCode"),
                p.getProperty("phoneNumber"), p.getProperty("ssn"), username, password, password);
        registerPage.clickRegisterButton();
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//p[contains(text(),'Your account was created successfully')]")));
    }
}
