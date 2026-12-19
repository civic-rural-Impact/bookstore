package bookvault.app.model;

import java.util.Map;

public record Book(String isbn, String title, String author, String publisher,
                   double price, int stockQty) {
    public Map<String,Object> toJson() {
        return Map.of("isbn", isbn, "title", title, "author", author,
            "publisher", publisher, "price", price, "stock_qty", stockQty);
    }
}
