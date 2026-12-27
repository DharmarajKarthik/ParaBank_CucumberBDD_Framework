package utilitity;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

/**
 * Small UI helpers shared by the step definitions.
 */
public class UiHelper {

    // ParaBank keeps every validation message in the DOM (hidden) and only displays it on failure,
    // so "present in DOM" is not enough - the element must be displayed and carry text.
    private static final By ERROR_LOCATOR =
            By.xpath("//*[(self::span or self::p or self::div) and contains(@class,'error')]");

    private UiHelper() {
    }

    /**
     * Waits until at least one validation/error message is actually visible on the page.
     *
     * @return the visible, non-empty error elements, or an empty list if none appeared in time
     */
    public static List<WebElement> waitForVisibleErrors(WebDriver driver, int timeoutSeconds) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> {
                        List<WebElement> visible = d.findElements(ERROR_LOCATOR).stream()
                                .filter(e -> e.isDisplayed() && !e.getText().isBlank())
                                .toList();
                        return visible.isEmpty() ? null : visible;
                    });
        } catch (TimeoutException e) {
            return Collections.emptyList();
        }
    }
}
