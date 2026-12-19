package bookvault.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class BookDetailsPage extends BasePage {
    private final By title = By.id("book-title");
    private final By author = By.id("book-author");
    private final By isbn = By.id("book-isbn");
    private final By addButton = By.id("add-book");
    private final By message = By.id("message");
    private final By profileLink = By.id("profile-link");

    public BookDetailsPage(WebDriver driver) {
        super(driver);
    }

    public void open(String bookIsbn) {
        super.open("/book-details.html?isbn=" + bookIsbn);
        waitForVisible(title);
    }

    public String title() {
        return text(title);
    }

    public String author() {
        return text(author);
    }

    public String isbn() {
        return text(isbn);
    }

    public String addToCollection() {
        click(addButton);
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String result = alert.getText();
        alert.accept();
        waitForText(message, "Book added to collection");
        return result;
    }

    public void openProfile() {
        click(profileLink);
        waitForUrl("/profile.html");
    }

    public void addWithoutLogin() {
        click(addButton);
        waitForUrl("/login.html");
    }
}
