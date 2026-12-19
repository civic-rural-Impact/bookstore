package bookvault.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {
    private final By username = By.id("username");
    private final By password = By.id("password");
    private final By registerButton = By.id("submit");
    private final By message = By.id("message");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        open("/register.html");
    }

    public void register(String name, String pass) {
        type(username, name);
        type(password, pass);
        click(registerButton);
    }

    public void waitForLogin() {
        waitForUrl("/login.html?registered=1");
    }

    public String error() {
        waitForText(message, "Password needs");
        return text(message);
    }
}
