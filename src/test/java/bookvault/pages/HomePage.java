package bookvault.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {
    private final By heading = By.id("home-title");
    private final By registerLink = By.id("register-link");
    private final By loginLink = By.id("login-link");
    private final By booksLink = By.id("books-link");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        open("/index.html");
    }

    public String heading() {
        return text(heading);
    }

    public void goToRegister() {
        click(registerLink);
        waitForUrl("/register.html");
    }

    public void goToLogin() {
        click(loginLink);
        waitForUrl("/login.html");
    }

    public void goToBooks() {
        click(booksLink);
        waitForUrl("/books.html");
    }
}
