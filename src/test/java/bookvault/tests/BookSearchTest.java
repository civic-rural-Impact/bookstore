package bookvault.tests;

import bookvault.pages.BooksPage;
import bookvault.pages.BookDetailsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BookSearchTest extends BrowserTest {
    @Test
    public void verifyBookSearch() {
        BooksPage books = new BooksPage(driver);
        books.open();
        books.search("Git Pocket Guide", 1);

        Assert.assertEquals(books.rows().size(), 1);
        books.openBook("Git Pocket Guide");

        BookDetailsPage details = new BookDetailsPage(driver);
        Assert.assertEquals(details.title(), "Git Pocket Guide");
        Assert.assertEquals(details.author(), "Richard E. Silverman");
        Assert.assertEquals(details.isbn(), "9781449325862");
    }

    @Test
    public void verifyPagination() {
        BooksPage books = new BooksPage(driver);
        books.open();
        Assert.assertEquals(books.rows().size(), 5);

        books.next();
        Assert.assertEquals(books.rows().size(), 3);

        books.previous();
        Assert.assertEquals(books.rows().size(), 5);
    }

    @Test
    public void verifyNoResults() {
        BooksPage books = new BooksPage(driver);
        books.open();
        books.search("not-a-real-book", 0);
        Assert.assertTrue(books.rows().isEmpty());
    }
}
