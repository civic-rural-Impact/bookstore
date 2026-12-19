package bookvault.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private final By username = By.id("username");
    private final By password = By.id("password");
    private final By loginButton = By.id("submit");
    private final By message = By.id("message");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        open("/login.html");
    }

    public void login(String name, String pass) {
        type(username, name);
        type(password, pass);
        click(loginButton);
    }

    public String error() {
        waitForText(message, "Invalid username or password");
        return text(message);
    }

    public String registrationMessage() {
        waitForText(message, "Account created. Sign in.");
        return text(message);
    }

    public void waitForProfile() {
        waitForUrl("/profile.html");
    }
}
