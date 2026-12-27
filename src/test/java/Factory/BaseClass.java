package Factory;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Platform;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.time.Duration;
import java.util.Properties;

public class BaseClass {
    static WebDriver driver;
    static Logger logger;
    static Properties p;

    public static WebDriver initializeDriver() throws IOException {

        p = getProperties();
        String executionEnv = getConfig("execution_env", "local");
        String browser = getConfig("browser", "chrome").toLowerCase();
        String os = getConfig("os", "windows").toLowerCase();
        boolean headless = Boolean.parseBoolean(getConfig("headless", "false"));

        if (executionEnv.equalsIgnoreCase("remote")) {
            DesiredCapabilities capabilities = new DesiredCapabilities();

            //os
            switch (os) {
                case "windows":
                    capabilities.setPlatform(Platform.WINDOWS);
                    break;
                case "mac":
                    capabilities.setPlatform(Platform.MAC);
                    break;
                case "linux":
                    capabilities.setPlatform(Platform.LINUX);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported os in config: '" + os + "' (use windows, mac or linux)");
            }

            //browser
            switch (browser) {
                case "chrome":
                    capabilities.setBrowserName("chrome");
                    break;
                case "edge":
                    capabilities.setBrowserName("MicrosoftEdge");
                    break;
                case "firefox":
                    capabilities.setBrowserName("firefox");
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported browser in config: '" + browser + "' (use chrome, edge or firefox)");
            }

            String gridUrl = getConfig("grid.url", "http://localhost:4444/wd/hub");
            driver = new RemoteWebDriver(new URL(gridUrl), capabilities);

        } else if (executionEnv.equalsIgnoreCase("local")) {
            switch (browser) {
                case "chrome":
                    ChromeOptions chromeOptions = new ChromeOptions();
                    if (headless) {
                        chromeOptions.addArguments("--headless=new", "--window-size=1920,1080");
                    } else {
                        chromeOptions.addArguments("--start-maximized");
                    }
                    driver = new ChromeDriver(chromeOptions);
                    break;
                case "edge":
                    EdgeOptions edgeOptions = new EdgeOptions();
                    if (headless) {
                        edgeOptions.addArguments("--headless=new", "--window-size=1920,1080");
                    } else {
                        edgeOptions.addArguments("--start-maximized");
                    }
                    driver = new EdgeDriver(edgeOptions);
                    break;
                case "firefox":
                    FirefoxOptions firefoxOptions = new FirefoxOptions();
                    if (headless) {
                        firefoxOptions.addArguments("-headless");
                    }
                    driver = new FirefoxDriver(firefoxOptions);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported browser in config: '" + browser + "' (use chrome, edge or firefox)");
            }
        } else {
            throw new IllegalArgumentException("Unsupported execution_env in config: '" + executionEnv + "' (use local or remote)");
        }
        driver.manage().deleteAllCookies();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));

        return driver;

    }

    /**
     * Quits the browser (if one is running) and clears the shared reference so the next scenario starts clean.
     */
    public static void quitDriver() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }

    public static WebDriver getDriver() throws IOException {
        return driver;
    }

    public static Properties getProperties() throws IOException {
        String configPath = System.getProperty("user.dir")
                + File.separator + "src" + File.separator + "test"
                + File.separator + "resources" + File.separator + "config.properties";
        Properties props = new Properties();
        try (FileReader file = new FileReader(new File(configPath))) {
            props.load(file);
        }
        p = props;
        return p;
    }

    /**
     * Reads a config value. A JVM system property of the same name (e.g. -Dbrowser=firefox -Dheadless=true)
     * overrides config.properties, which makes CI runs configurable without editing files.
     */
    private static String getConfig(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = p.getProperty(key, defaultValue);
        }
        return value.trim();
    }

    public static Logger getLogger() throws IOException {
        return logger;
    }

    public static void setLogger(Logger logger) {
        BaseClass.logger = logger;
    }
}
