package ro.hapifyme.mobile.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import ro.hapifyme.mobile.base.BaseMobileTest;
import ro.hapifyme.mobile.screens.FeedScreen;
import ro.hapifyme.mobile.screens.LoginScreen;

import java.time.Duration;

public class SessionMobileTest extends BaseMobileTest {

    private static final String APP_ID = "com.qualiadept.hapifyme";

    @Test(groups = "regression", description = "Sesiunea (JWT) rezistă la restartul aplicației")
    public void userStaysLoggedInAfterRestart() {
        FeedScreen feed = new LoginScreen(driver).loginAs(USER, PASS);
        Assert.assertTrue(feed.isDisplayed(Duration.ofSeconds(20)));

        driver.terminateApp(APP_ID);   // echivalentul închiderii din Recents
        driver.activateApp(APP_ID);    // repornim aplicația

        Assert.assertTrue(feed.isDisplayed(Duration.ofSeconds(20)),
                "Token-ul JWT din SecureStore ar trebui să ne păstreze logați");
    }
}
