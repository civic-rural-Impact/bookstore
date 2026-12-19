package bookvault.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class BooksPage extends BasePage {
    private final By searchInput = By.id("search");
    private final By resultCount = By.id("result-count");
    private final By bookRows = By.cssSelector("#book-rows tr");
    private final By next = By.id("next");
    private final By previous = By.id("prev");
    private final By pageInfo = By.id("page-info");

    public BooksPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        open("/books.html");
        waitForVisible(pageInfo);
    }

    public void search(String query, int expectedBooks) {
        type(searchInput, query);
        waitForText(resultCount, expectedBooks + " books");
    }

    public List<String> rows() {
        waitForVisible(pageInfo);
        return driver.findElements(bookRows).stream()
                .map(WebElement::getText)
                .toList();
    }

    public void next() {
        click(next);
        waitForText(pageInfo, "Page 2");
    }

    public void previous() {
        click(previous);
        waitForText(pageInfo, "Page 1");
    }

    public String pageInfo() {
        return text(pageInfo);
    }

    public void openBook(String title) {
        click(By.linkText(title));
        waitForUrl("/book-details.html?isbn=");
    }
}
