package bookvault.tests;

import bookvault.pages.AlertsPage;
import bookvault.pages.BookDetailsPage;
import bookvault.pages.BooksPage;
import bookvault.pages.HomePage;
import bookvault.pages.LoginPage;
import bookvault.pages.ProfilePage;
import bookvault.pages.RegisterPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.UUID;

// Run this class to execute the full UI workflow using ONE browser.
public class SequentialUiTest {
    private WebDriver driver;

    private final String username = "qa_" + UUID.randomUUID();
    private final String password = "Student@123";
    private final String title = "Git Pocket Guide";
    private final String isbn = "9781449325862";

    // This runs ONCE before the first test method.
    @BeforeClass
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000");

        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }

        driver = new ChromeDriver(options);
    }

    @Test
    public void verifyHomePage() {
        HomePage home = new HomePage(driver);
        home.open();

        Assert.assertTrue(home.heading().contains("Your digital catalog"));

        home.goToRegister();
    }

    @Test(dependsOnMethods = "verifyHomePage")
    public void verifyRegistration() {
        RegisterPage register = new RegisterPage(driver);
        register.register(username, password);
        register.waitForLogin();

        LoginPage login = new LoginPage(driver);
        Assert.assertEquals(login.registrationMessage(), "Account created. Sign in.");
    }

    @Test(dependsOnMethods = "verifyRegistration")
    public void verifyLogin() {
        // Sign in only once for the entire sequence.
        LoginPage login = new LoginPage(driver);
        login.login(username, password);
        login.waitForProfile();

        ProfilePage profile = new ProfilePage(driver);
        Assert.assertEquals(profile.username(), "Signed in as " + username);
        Assert.assertFalse(profile.hasBook(isbn));
    }

    @Test(dependsOnMethods = "verifyLogin")
    public void verifyBookStore() {
        ProfilePage profile = new ProfilePage(driver);
        profile.browseBooks();

        BooksPage books = new BooksPage(driver);
        Assert.assertEquals(books.rows().size(), 5);

        books.next();
        Assert.assertEquals(books.rows().size(), 3);

        books.previous();
        Assert.assertEquals(books.rows().size(), 5);
    }

    @Test(dependsOnMethods = "verifyBookStore")
    public void verifyBookSearch() {
        BooksPage books = new BooksPage(driver);

        books.search("not-a-real-book", 0);
        Assert.assertTrue(books.rows().isEmpty());

        books.search(title, 1);
        Assert.assertEquals(books.rows().size(), 1);
        books.openBook(title);

        BookDetailsPage details = new BookDetailsPage(driver);
        Assert.assertEquals(details.title(), title);
        Assert.assertEquals(details.author(), "Richard E. Silverman");
        Assert.assertEquals(details.isbn(), isbn);
    }

    @Test(dependsOnMethods = "verifyBookSearch")
    public void verifyAddBook() {
        BookDetailsPage details = new BookDetailsPage(driver);
        Assert.assertEquals(details.addToCollection(), "Book added to collection");
        details.openProfile();
    }

    @Test(dependsOnMethods = "verifyAddBook")
    public void verifyProfile() {
        ProfilePage profile = new ProfilePage(driver);
        Assert.assertEquals(profile.username(), "Signed in as " + username);
        Assert.assertTrue(profile.hasBook(isbn));
    }

    @Test(dependsOnMethods = "verifyProfile")
    public void verifyCancelRemoval() {
        ProfilePage profile = new ProfilePage(driver);
        profile.cancelRemoval(isbn);
        Assert.assertTrue(profile.hasBook(isbn));
    }

    @Test(dependsOnMethods = "verifyCancelRemoval")
    public void verifyRemoveBook() {
        ProfilePage profile = new ProfilePage(driver);
        profile.removeBook(isbn);
        Assert.assertFalse(profile.hasBook(isbn));

        profile.goToAlerts();
    }

    @Test(dependsOnMethods = "verifyRemoveBook")
    public void verifyAlertsAndModal() {
        AlertsPage alerts = new AlertsPage(driver);

        Assert.assertEquals(alerts.acceptAlert(), "Inventory notification");
        Assert.assertEquals(alerts.result(), "Alert accepted");

        alerts.closeModal();
        Assert.assertEquals(alerts.result(), "Modal closed");

        alerts.goToProfile();
    }

    @Test(dependsOnMethods = "verifyAlertsAndModal")
    public void verifyLogout() {
        ProfilePage profile = new ProfilePage(driver);

        // Verify it is still the same logged-in user.
        Assert.assertEquals(profile.username(), "Signed in as " + username);
        profile.logout();

        Assert.assertTrue(driver.getCurrentUrl().contains("/login.html"));
    }

    // This runs ONCE after all test methods, even when a test fails.
    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
