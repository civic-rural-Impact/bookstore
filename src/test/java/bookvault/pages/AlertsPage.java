package bookvault.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class AlertsPage extends BasePage {
    private final By showAlert = By.id("show-alert");
    private final By showModal = By.id("show-modal");
    private final By modal = By.id("lab-modal");
    private final By closeModal = By.id("close-modal");
    private final By result = By.id("lab-result");

    public AlertsPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        open("/alerts.html");
    }

    public String acceptAlert() {
        click(showAlert);
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String alertText = alert.getText();
        alert.accept();
        waitForText(result, "Alert accepted");
        return alertText;
    }

    public void closeModal() {
        click(showModal);
        waitForVisible(modal);
        click(closeModal);
        waitForText(result, "Modal closed");
    }

    public void goToProfile() {
        click(By.id("profile-link"));
        waitForUrl("/profile.html");
    }

    public String result() {
        return text(result);
    }
}
