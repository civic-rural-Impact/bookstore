package bookvault.tests;

import bookvault.pages.HomePage;
import bookvault.pages.LoginPage;
import bookvault.pages.ProfilePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BrowserTest {
    @Test
    public void verifyValidLogin() {
        HomePage home = new HomePage(driver);
        home.open();
        home.goToLogin();

        LoginPage login = new LoginPage(driver);
        login.login("student", "Student@123");
        login.waitForProfile();

        ProfilePage profile = new ProfilePage(driver);
        Assert.assertEquals(profile.username(), "Signed in as student");
    }

    @Test
    public void verifyInvalidLogin() {
        LoginPage login = new LoginPage(driver);
        login.open();
        login.login("student", "Wrong@123");

        Assert.assertEquals(login.error(), "Invalid username or password");
    }
}
