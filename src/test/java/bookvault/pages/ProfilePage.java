package bookvault.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ProfilePage extends BasePage {
    private final By user = By.id("profile-user");
    private final By count = By.id("collection-count");
    private final By confirmButton = By.id("confirm-delete");
    private final By cancelButton = By.id("cancel-delete");
    private final By dialog = By.id("delete-dialog");
    private final By message = By.id("message");
    private final By logoutButton = By.id("logout");
    private final By browseLink = By.id("browse-link");

    public ProfilePage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        open("/profile.html");
    }

    public String username() {
        return text(user);
    }

    public boolean hasBook(String isbn) {
        waitForVisible(count);
        return !driver.findElements(bookRow(isbn)).isEmpty();
    }

    private By bookRow(String isbn) {
        return By.cssSelector("#collection-rows tr[data-isbn='" + isbn + "']");
    }

    private void openRemoveDialog(String isbn) {
        click(By.cssSelector(".remove-book[data-isbn='" + isbn + "']"));
        waitForVisible(dialog);
    }

    public void cancelRemoval(String isbn) {
        openRemoveDialog(isbn);
        click(cancelButton);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(dialog));
    }

    public void removeBook(String isbn) {
        openRemoveDialog(isbn);
        click(confirmButton);
        waitForText(message, "Book removed");
        wait.until(ExpectedConditions.invisibilityOfElementLocated(bookRow(isbn)));
    }

    public void browseBooks() {
        click(browseLink);
        waitForUrl("/books.html");
    }

    public void goToAlerts() {
        click(By.id("alerts-link"));
        waitForUrl("/alerts.html");
    }

    public void logout() {
        click(logoutButton);
        waitForUrl("/login.html");
    }
}
