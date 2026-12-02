package ro.hapifyme.mobile.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginScreen {

    // Build-ul 1.0.0 nu are testID-uri => UiSelector pe clasă + index / text (vezi 4.6)
    private static final By EMAIL = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.EditText\").instance(0)");
    private static final By PASSWORD = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.EditText\").instance(1)");
    // "Sign In" apare de două ori: titlul cardului (instance 0) și butonul (instance 1)
    private static final By SIGN_IN_BUTTON = AppiumBy.androidUIAutomator(
            "new UiSelector().text(\"Sign In\").instance(1)");

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public LoginScreen(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL)); // ecranul s-a încărcat
    }

    public LoginScreen typeCredentials(String user, String pass) {
        driver.findElement(EMAIL).sendKeys(user);
        driver.findElement(PASSWORD).sendKeys(pass);
        if (driver.isKeyboardShown()) {
            driver.hideKeyboard();          // tastatura poate acoperi butonul Sign In
        }
        return this;
    }

    public void tapSignIn() {
        wait.until(ExpectedConditions.elementToBeClickable(SIGN_IN_BUTTON)).click();
    }

    public FeedScreen loginAs(String user, String pass) {
        typeCredentials(user, pass).tapSignIn();
        return new FeedScreen(driver);
    }

    public boolean isMessageDisplayed(String text) {
        By message = AppiumBy.androidUIAutomator("new UiSelector().text(\"" + text + "\")");
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(message));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isDisplayed() {
        return !driver.findElements(SIGN_IN_BUTTON).isEmpty();
    }
}
