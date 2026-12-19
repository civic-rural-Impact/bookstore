package bookvault.tests;

import bookvault.pages.BookDetailsPage;
import bookvault.pages.BooksPage;
import bookvault.pages.LoginPage;
import bookvault.pages.ProfilePage;
import bookvault.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.util.UUID;

public class CollectionTest extends BrowserTest {
    @Test
    public void verifyCompleteCollectionWorkflow() {
        String username = "qa_" + UUID.randomUUID();
        String password = "Student@123";
        String isbn = "9781449325862";

        // 1. Register once.
        RegisterPage register = new RegisterPage(driver);
        register.open();
        register.register(username, password);
        register.waitForLogin();

        // 2. Login once, using the same browser.
        LoginPage login = new LoginPage(driver);
        login.login(username, password);
        login.waitForProfile();

        ProfilePage profile = new ProfilePage(driver);
        Assert.assertEquals(profile.username(), "Signed in as " + username);

        // 3. Browse and select a book.
        profile.browseBooks();
        BooksPage books = new BooksPage(driver);
        books.search("Git Pocket Guide", 1);
        books.openBook("Git Pocket Guide");

        // 4. Add the book and verify it in the collection.
        BookDetailsPage details = new BookDetailsPage(driver);
        Assert.assertEquals(details.addToCollection(), "Book added to collection");
        details.openProfile();
        Assert.assertTrue(profile.hasBook(isbn));

        // 5. Cancel a delete, then confirm it.
        profile.cancelRemoval(isbn);
        Assert.assertTrue(profile.hasBook(isbn));
        profile.removeBook(isbn);
        Assert.assertFalse(profile.hasBook(isbn));

        // 6. Logout.
        profile.logout();
        Assert.assertTrue(driver.getCurrentUrl().contains("/login.html"));
    }

    @Test
    public void verifyAddRequiresLogin() {
        BookDetailsPage details = new BookDetailsPage(driver);
        details.open("9781449325862");
        details.addWithoutLogin();
        Assert.assertTrue(driver.getCurrentUrl().contains("/login.html"));
    }
}
