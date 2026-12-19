package bookvault.tests;

import bookvault.api.ApiClient;
import bookvault.pages.LoginPage;
import bookvault.pages.ProfilePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class HybridTest extends BrowserTest {
    @Test
    public void verifyApiAndUiSynchronization() {
        String isbn = "9781449325862";
        ApiClient.Account account = ApiClient.createAccount();

        LoginPage login = new LoginPage(driver);
        login.open();
        login.login(account.username(), account.password());
        login.waitForProfile();

        ProfilePage profile = new ProfilePage(driver);
        Assert.assertFalse(profile.hasBook(isbn));

        // Add from REST Assured, refresh and validate through Selenium.
        ApiClient.addBook(account, isbn).then().statusCode(201);
        driver.navigate().refresh();
        Assert.assertTrue(profile.hasBook(isbn));

        // Delete from REST Assured and validate the UI again.
        ApiClient.removeBook(account, isbn).then().statusCode(200);
        driver.navigate().refresh();
        Assert.assertFalse(profile.hasBook(isbn));
    }
}
