package ro.hapifyme.mobile.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static ro.hapifyme.mobile.screens.LoginScreen.byTestId;

public class FeedScreen {

    private static final By FEED_TAB = byTestId("tab-feed");
    private static final By COMPOSER = byTestId("feed-composer-input");
    private static final By POST_BUTTON = byTestId("feed-post-submit");
    // Alert.alert() din React Native = dialog nativ Android
    private static final By ALERT_MESSAGE = AppiumBy.id("android:id/message");
    private static final By ALERT_OK = AppiumBy.id("android:id/button1");

    private final AndroidDriver driver;

    public FeedScreen(AndroidDriver driver) {
        this.driver = driver;
    }

    public boolean isDisplayed(Duration timeout) {
        try {
            new WebDriverWait(driver, timeout)
                    .until(ExpectedConditions.visibilityOfElementLocated(FEED_TAB));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String publishPost(String text) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.elementToBeClickable(COMPOSER)).sendKeys(text);
        if (driver.isKeyboardShown()) {
            driver.hideKeyboard();
        }
        driver.findElement(POST_BUTTON).click();
        String message = wait.until(
                ExpectedConditions.visibilityOfElementLocated(ALERT_MESSAGE)).getText();
        driver.findElement(ALERT_OK).click();
        return message;
    }
}
