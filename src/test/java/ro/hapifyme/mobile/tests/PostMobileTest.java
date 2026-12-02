package ro.hapifyme.mobile.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import ro.hapifyme.mobile.base.BaseMobileTest;
import ro.hapifyme.mobile.screens.FeedScreen;
import ro.hapifyme.mobile.screens.LoginScreen;

import java.time.Duration;

public class PostMobileTest extends BaseMobileTest {

    @Test(groups = {"smoke", "regression"}, description = "Publicare postare text din Feed")
    public void userCanPublishTextPost() {
        FeedScreen feed = new LoginScreen(driver).loginAs(USER, PASS);
        Assert.assertTrue(feed.isDisplayed(Duration.ofSeconds(20)));

        // Text unic, ca să putem identifica postarea creată de test
        String text = "Salut din Appium! #qaschool " + System.currentTimeMillis();
        Assert.assertEquals(feed.publishPost(text), "Your post was published!");
    }
}
