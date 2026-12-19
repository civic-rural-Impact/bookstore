package bookvault.bdd;

import bookvault.pages.BookDetailsPage;
import bookvault.pages.BooksPage;
import bookvault.pages.LoginPage;
import bookvault.pages.ProfilePage;
import bookvault.pages.RegisterPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.UUID;

public class CollectionSteps {
    @Given("a new user is registered and signed in")
    public void registerAndLogin() {
        String username = "bdd_" + UUID.randomUUID();
        String password = "Student@123";

        RegisterPage register = new RegisterPage(Hooks.driver());
        register.open();
        register.register(username, password);
        register.waitForLogin();

        LoginPage login = new LoginPage(Hooks.driver());
        login.login(username, password);
        login.waitForProfile();
    }

    @When("the user searches and adds {string} to the collection")
    public void addBook(String title) {
        BooksPage books = new BooksPage(Hooks.driver());
        books.open();
        books.search(title, 1);
        books.openBook(title);

        BookDetailsPage details = new BookDetailsPage(Hooks.driver());
        Assert.assertEquals(details.addToCollection(), "Book added to collection");
        details.openProfile();
    }

    @Then("the book with ISBN {string} appears in the profile")
    public void verifyAdded(String isbn) {
        ProfilePage profile = new ProfilePage(Hooks.driver());
        Assert.assertTrue(profile.hasBook(isbn));
    }

    @When("the user removes the book with ISBN {string}")
    public void removeBook(String isbn) {
        ProfilePage profile = new ProfilePage(Hooks.driver());
        profile.removeBook(isbn);
    }

    @Then("the book with ISBN {string} is absent from the profile")
    public void verifyRemoved(String isbn) {
        ProfilePage profile = new ProfilePage(Hooks.driver());
        Assert.assertFalse(profile.hasBook(isbn));
    }
}
