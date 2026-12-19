package bookvault.tests;

import bookvault.pages.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class HomeTest extends BrowserTest {
    @Test
    public void verifyHomeToBookStore() {
        HomePage home = new HomePage(driver);
        home.open();
        Assert.assertTrue(home.heading().contains("Your digital catalog"));

        home.goToBooks();
        Assert.assertTrue(driver.getCurrentUrl().contains("/books.html"));
    }
}
