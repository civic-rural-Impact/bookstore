package bookvault.api;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;

// Reusable API actions. Test classes contain the assertions.
public class ApiClient {
    public static final String BASE_URL = System.getProperty("baseUrl", "http://127.0.0.1:8000");

    public record Account(String username, String password, String userId, String token) {}

    private static RequestSpecification request() {
        return given()
                .baseUri(BASE_URL)
                .contentType("application/json");
    }

    public static Account createAccount() {
        String username = "api_" + UUID.randomUUID();
        String password = "Student@123";

        String userId = register(username, password)
                .then().statusCode(201)
                .extract().path("userId");

        String token = login(username, password)
                .then().statusCode(200)
                .extract().path("token");

        return new Account(username, password, userId, token);
    }

    public static Response register(String username, String password) {
        return request()
                .body(Map.of("userName", username, "password", password))
                .post("/Account/v1/User");
    }

    public static Response login(String username, String password) {
        return request()
                .body(Map.of("userName", username, "password", password))
                .post("/Account/v1/GenerateToken");
    }

    public static Response catalog() {
        return request().get("/BookStore/v1/Books");
    }

    public static Response book(String isbn) {
        return request()
                .queryParam("ISBN", isbn)
                .get("/BookStore/v1/Book");
    }

    private static Map<String, Object> addBody(String userId, String isbn) {
        return Map.of(
                "userId", userId,
                "collectionOfIsbns", List.of(Map.of("isbn", isbn))
        );
    }

    public static Response addBook(Account account, String isbn) {
        return request()
                .header("Authorization", "Bearer " + account.token())
                .body(addBody(account.userId(), isbn))
                .post("/BookStore/v1/Books");
    }

    public static Response getCollection(Account account) {
        return request()
                .header("Authorization", "Bearer " + account.token())
                .get("/Account/v1/User/" + account.userId());
    }

    public static Response removeBook(Account account, String isbn) {
        return request()
                .header("Authorization", "Bearer " + account.token())
                .body(Map.of("userId", account.userId(), "isbn", isbn))
                .delete("/BookStore/v1/Book");
    }

    public static Response addWithoutToken(Account account, String isbn) {
        return request()
                .body(addBody(account.userId(), isbn))
                .post("/BookStore/v1/Books");
    }

    public static Response getOtherCollection(Account caller, Account target) {
        return request()
                .header("Authorization", "Bearer " + caller.token())
                .get("/Account/v1/User/" + target.userId());
    }
}
