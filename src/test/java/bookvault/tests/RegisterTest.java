package bookvault.tests;

import bookvault.pages.HomePage;
import bookvault.pages.LoginPage;
import bookvault.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.util.UUID;

public class RegisterTest extends BrowserTest {
    @Test
    public void verifyRegistration() {
        HomePage home = new HomePage(driver);
        home.open();
        home.goToRegister();

        RegisterPage register = new RegisterPage(driver);
        register.register("qa_" + UUID.randomUUID(), "Student@123");
        register.waitForLogin();

        LoginPage login = new LoginPage(driver);
        Assert.assertEquals(login.registrationMessage(), "Account created. Sign in.");
    }

    @Test
    public void verifyInvalidPassword() {
        RegisterPage register = new RegisterPage(driver);
        register.open();
        register.register("qa_" + UUID.randomUUID(), "weak");
        Assert.assertTrue(register.error().contains("Password needs"));
    }
}
