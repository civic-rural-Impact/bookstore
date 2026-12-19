package bookvault.api;

import org.testng.annotations.Test;

import java.util.UUID;

import static org.hamcrest.Matchers.*;

public class BookApiTest {
    private static final String ISBN = "9781449325862";

    @Test
    public void verifyCatalog() {
        ApiClient.catalog()
                .then()
                .statusCode(200)
                .body("books.size()", equalTo(8))
                .body("books.isbn", hasItem(ISBN));
    }

    @Test
    public void verifyBookDetails() {
        ApiClient.book(ISBN)
                .then()
                .statusCode(200)
                .body("isbn", equalTo(ISBN))
                .body("title", equalTo("Git Pocket Guide"));
    }

    @Test
    public void verifyRegistrationAndToken() {
        String username = "register_" + UUID.randomUUID();
        String password = "Student@123";

        ApiClient.register(username, password)
                .then()
                .statusCode(201)
                .body("userId", not(blankOrNullString()))
                .body("username", equalTo(username));

        ApiClient.login(username, password)
                .then()
                .statusCode(200)
                .body("token", not(blankOrNullString()))
                .body("status", equalTo("Success"));
    }

    @Test
    public void verifyCollectionCrud() {
        ApiClient.Account account = ApiClient.createAccount();

        ApiClient.addBook(account, ISBN)
                .then().statusCode(201);

        ApiClient.getCollection(account)
                .then().statusCode(200)
                .body("books.isbn", hasItem(ISBN));

        ApiClient.removeBook(account, ISBN)
                .then().statusCode(200);

        ApiClient.getCollection(account)
                .then().statusCode(200)
                .body("books", empty());
    }

    @Test
    public void verifyUnauthorizedRequest() {
        ApiClient.Account account = ApiClient.createAccount();
        ApiClient.addWithoutToken(account, ISBN)
                .then().statusCode(401);
    }

    @Test
    public void verifyInvalidIsbn() {
        ApiClient.book("invalid-isbn")
                .then().statusCode(404);
    }

    @Test
    public void verifyForbiddenRequest() {
        ApiClient.Account first = ApiClient.createAccount();
        ApiClient.Account second = ApiClient.createAccount();

        ApiClient.getOtherCollection(first, second)
                .then().statusCode(403);
    }

    @Test
    public void verifyInvalidPassword() {
        ApiClient.register("weak_" + UUID.randomUUID(), "weak")
                .then().statusCode(400);
    }

    @Test
    public void verifyDuplicateBook() {
        ApiClient.Account account = ApiClient.createAccount();
        ApiClient.addBook(account, ISBN).then().statusCode(201);
        ApiClient.addBook(account, ISBN).then().statusCode(409);
    }

    @Test
    public void verifyInvalidCredentials() {
        ApiClient.login("student", "wrong-password")
                .then().statusCode(401);
    }
}
