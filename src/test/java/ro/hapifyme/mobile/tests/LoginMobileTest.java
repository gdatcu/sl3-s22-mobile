package ro.hapifyme.mobile.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import ro.hapifyme.mobile.base.BaseMobileTest;
import ro.hapifyme.mobile.screens.FeedScreen;
import ro.hapifyme.mobile.screens.LoginScreen;

import java.time.Duration;

public class LoginMobileTest extends BaseMobileTest {

    @Test(groups = {"smoke", "regression"}, description = "Login valid -> Feed")
    public void validLoginOpensFeed() {
        FeedScreen feed = new LoginScreen(driver).loginAs(USER, PASS);
        Assert.assertTrue(feed.isDisplayed(Duration.ofSeconds(20)),
                "După login ar trebui să vedem tab-ul Feed");
    }

    @Test(groups = "regression", description = "Câmpuri goale -> mesaj de validare")
    public void emptyFieldsShowValidationMessage() {
        LoginScreen login = new LoginScreen(driver);
        login.tapSignIn();
        Assert.assertTrue(login.isMessageDisplayed(
                "Please enter both email/username and password"));
    }

    @Test(groups = "regression", description = "Parolă greșită -> rămânem pe Login")
    public void wrongPasswordKeepsUserOnLogin() {
        LoginScreen login = new LoginScreen(driver);
        login.typeCredentials(USER, "parola-gresita-123").tapSignIn();
        Assert.assertFalse(new FeedScreen(driver).isDisplayed(Duration.ofSeconds(8)),
                "Cu parolă greșită NU avem voie să ajungem în Feed");
        Assert.assertTrue(login.isDisplayed(), "Ecranul de Login trebuie să rămână vizibil");
    }
}
