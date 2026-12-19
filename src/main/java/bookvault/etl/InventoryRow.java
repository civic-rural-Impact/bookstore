package bookvault.etl;

import bookvault.app.util.Json;
import java.util.Map;

public record InventoryRow(String isbn, String title, Double price, Integer stockQty) {
    public static InventoryRow from(Object value) {
        Map<String,Object> row = Json.object(value);
        return new InventoryRow(text(row.get("isbn")), text(row.get("title")),
            decimal(row.get("price")), integer(row.get("stock_qty")));
    }

    private static String text(Object value) { return value instanceof String s ? s : null; }
    private static Double decimal(Object value) { return value instanceof Number n ? n.doubleValue() : null; }
    private static Integer integer(Object value) {
        if (!(value instanceof Number n)) return null;
        double x=n.doubleValue();
        return x==Math.rint(x) && x>=Integer.MIN_VALUE && x<=Integer.MAX_VALUE ? (int)x : null;
    }

    public boolean valid() {
        return isbn!=null && !isbn.isBlank() && title!=null && !title.isBlank()
            && price!=null && Double.isFinite(price) && price>0 && stockQty!=null && stockQty>=0;
    }
}
