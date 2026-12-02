package ro.hapifyme.mobile.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginScreen {

    // Din build-ul 1.0.1, fiecare element are un testID => pe Android devine "resource-id"
    private static final By EMAIL = byTestId("login-email");
    private static final By PASSWORD=[REDACTED_PASSWORD]("login-password");
    private static final By SIGN_IN_BUTTON = byTestId("login-submit");
    private static final By ERROR_MESSAGE = byTestId("login-error");

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public LoginScreen(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL)); // ecranul s-a încărcat
    }

    // testID "x" din React Native = resource-id "x" pe Android (fără prefixul pachetului)
    static By byTestId(String testId) {
        return AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"" + testId + "\")");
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
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR_MESSAGE))
                    .getText().contains(text);
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isDisplayed() {
        return !driver.findElements(SIGN_IN_BUTTON).isEmpty();
    }
}
