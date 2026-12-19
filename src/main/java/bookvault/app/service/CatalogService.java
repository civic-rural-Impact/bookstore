package bookvault.app.service;

import bookvault.app.model.ApiException;
import bookvault.app.model.Book;
import bookvault.app.util.Json;
import bookvault.app.util.Resources;
import java.io.IOException;
import java.util.*;

public class CatalogService {
    private final List<Book> books;

    public CatalogService() throws IOException {
        Map<String,Object> catalog = Json.object(Json.parse(Resources.text("/data/catalog.json")));
        books = Json.array(catalog.get("books")).stream().map(value -> {
            Map<String,Object> b = Json.object(value);
            return new Book(Json.string(b,"isbn"), Json.string(b,"title"),
                    Json.string(b,"author"), Json.string(b,"publisher"),
                    ((Number)b.get("price")).doubleValue(), ((Number)b.get("stock_qty")).intValue());
        }).toList();
    }

    public List<Book> search(String keyword) {
        String query = keyword.toLowerCase(Locale.ROOT);
        return books.stream().filter(b -> (b.title()+" "+b.author()+" "+b.isbn())
            .toLowerCase(Locale.ROOT).contains(query)).toList();
    }

    public Book find(String isbn) {
        return books.stream().filter(b -> b.isbn().equals(isbn)).findFirst()
            .orElseThrow(() -> new ApiException(404,"Book not found"));
    }

    public List<Map<String,Object>> collection(Set<String> isbns) {
        return books.stream().filter(b -> isbns.contains(b.isbn())).map(Book::toJson).toList();
    }
}
