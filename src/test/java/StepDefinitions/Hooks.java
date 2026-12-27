package StepDefinitions;

import Factory.BaseClass;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import utilitity.TestUserSetup;

import java.io.IOException;
import java.util.Properties;

public class Hooks {
    WebDriver driver;
    Properties p;

    @Before
    public void setUp() throws IOException {
        driver = BaseClass.initializeDriver();
        try {
            driver.manage().window().maximize();
        } catch (WebDriverException e) {
            // Chrome/Edge are already started maximized; a failed maximize right after start-up must not abort the scenario
        }
        p = BaseClass.getProperties();
        // Self-heal if the public ParaBank database was reset (runs once per JVM)
        TestUserSetup.ensureTestUserExists(driver);

    }

    @After
    public void tearDown(Scenario scenario) {
        try {
            // Capture the screenshot once, at the end of a failed scenario, before the browser is closed
            if (scenario.isFailed() && driver instanceof TakesScreenshot) {
                byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenshot, "image/png", scenario.getName());
            }
        } catch (RuntimeException e) {
            // A screenshot problem must never hide the real test failure or leak the browser
            scenario.log("Could not capture failure screenshot: " + e.getClass().getSimpleName());
        } finally {
            BaseClass.quitDriver();
        }
    }
}
