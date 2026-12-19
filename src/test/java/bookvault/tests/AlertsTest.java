package bookvault.tests;

import bookvault.pages.AlertsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AlertsTest extends BrowserTest {
    @Test
    public void verifyAlertAndModal() {
        AlertsPage alerts = new AlertsPage(driver);
        alerts.open();

        Assert.assertEquals(alerts.acceptAlert(), "Inventory notification");
        Assert.assertEquals(alerts.result(), "Alert accepted");

        alerts.closeModal();
        Assert.assertEquals(alerts.result(), "Modal closed");
    }
}
