package bookvault.etl;

import bookvault.app.util.Json;
import bookvault.app.util.Resources;
import java.io.IOException;
import java.nio.file.*;
import java.sql.*;
import java.util.*;

/**
 * JSON -> SQLite staging -> validated fact_inventory.
 * Requires SQLite JDBC (provided by pom.xml).
 */
public final class CatalogEtl {
    private CatalogEtl() {}

    public static Map<String,Object> run(String sourceJson,String previousJson,Path database) throws SQLException,IOException {
        List<InventoryRow> source=QualityRules.read(sourceJson);
        QualityRules.Assessment assessment=QualityRules.assess(source,QualityRules.read(previousJson));
        Files.createDirectories(database.toAbsolutePath().getParent());

        try (Connection connection=DriverManager.getConnection("jdbc:sqlite:"+database.toAbsolutePath())) {
            connection.setAutoCommit(false);
            try {
                createSchema(connection);
                insert(connection,"staging",source);
                // Reject invalid rows and every occurrence of a duplicate ISBN.
                try (Statement statement=connection.createStatement()) {
                    statement.executeUpdate("""
                        INSERT INTO fact_inventory
                        SELECT isbn,title,price,stock_qty FROM staging
                        WHERE isbn IS NOT NULL AND trim(isbn)<>''
                          AND title IS NOT NULL AND trim(title)<>''
                          AND price>0 AND stock_qty>=0
                          AND isbn IN (SELECT isbn FROM staging GROUP BY isbn HAVING COUNT(*)=1)
                        """);
                }
                long stagingCount=count(connection,"staging");
                long targetCount=count(connection,"fact_inventory");
                long invalidCount=scalar(connection,"SELECT COUNT(*) FROM staging WHERE isbn IS NULL OR trim(isbn)='' OR title IS NULL OR trim(title)='' OR price IS NULL OR price<=0 OR stock_qty IS NULL OR stock_qty<0");
                long duplicateGroups=scalar(connection,"SELECT COUNT(*) FROM (SELECT isbn FROM staging WHERE isbn IS NOT NULL GROUP BY isbn HAVING COUNT(*)>1)");
                long dropped=scalar(connection,"SELECT COUNT(*) FROM staging s LEFT JOIN fact_inventory f ON s.isbn=f.isbn WHERE f.isbn IS NULL");
                boolean reconciled=stagingCount==assessment.sourceCount() && targetCount==assessment.accepted().size()
                    && invalidCount==assessment.invalidRows() && duplicateGroups==assessment.duplicates().size();
                Map<String,Object> result=assessment.report();
                result.put("staging_count",stagingCount);
                result.put("target_count",targetCount);
                result.put("sql_invalid_rows",invalidCount);
                result.put("sql_duplicate_groups",duplicateGroups);
                result.put("dropped_rows",dropped);
                result.put("sql_reconciled",reconciled);
                result.put("passed",assessment.passed() && reconciled && stagingCount==targetCount);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException failure) {
                connection.rollback(); throw failure;
            }
        }
    }

    private static void createSchema(Connection c) throws SQLException {
        try (Statement s=c.createStatement()) {
            s.executeUpdate("DROP TABLE IF EXISTS fact_inventory");
            s.executeUpdate("DROP TABLE IF EXISTS staging");
            s.executeUpdate("CREATE TABLE staging(isbn TEXT,title TEXT,price REAL,stock_qty INTEGER)");
            s.executeUpdate("""
                CREATE TABLE fact_inventory(
                    isbn TEXT PRIMARY KEY NOT NULL,
                    title TEXT NOT NULL,
                    price REAL NOT NULL CHECK(price>0),
                    stock_qty INTEGER NOT NULL CHECK(stock_qty>=0)
                )
                """);
        }
    }

    private static void insert(Connection c,String table,List<InventoryRow> rows) throws SQLException {
        try (PreparedStatement statement=c.prepareStatement("INSERT INTO "+table+"(isbn,title,price,stock_qty) VALUES(?,?,?,?)")) {
            for (InventoryRow row:rows) {
                statement.setString(1,row.isbn());
                statement.setString(2,row.title());
                if(row.price()==null) statement.setNull(3,Types.REAL); else statement.setDouble(3,row.price());
                if(row.stockQty()==null) statement.setNull(4,Types.INTEGER); else statement.setInt(4,row.stockQty());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static long count(Connection c,String table) throws SQLException { return scalar(c,"SELECT COUNT(*) FROM "+table); }
    private static long scalar(Connection c,String sql) throws SQLException {
        try(Statement s=c.createStatement(); ResultSet result=s.executeQuery(sql)) {
            if(!result.next()) throw new SQLException("Query returned no result");
            return result.getLong(1);
        }
    }

    public static void main(String[] args) throws Exception {
        String source=args.length>0?Files.readString(Path.of(args[0])):Resources.text("/data/catalog.json");
        String previous=Resources.text("/data/previous_catalog.json");
        Path db=args.length>1?Path.of(args[1]):Path.of("target","etl","inventory.db");
        Map<String,Object> result=run(source,previous,db);
        Path report=db.resolveSibling(db.getFileName()+".report.json");
        Files.writeString(report,Json.write(result));
        System.out.println(Json.write(result));
        System.out.println("Database: "+db.toAbsolutePath());
        System.out.println("Report: "+report.toAbsolutePath());
        if(!Boolean.TRUE.equals(result.get("passed"))) throw new IllegalStateException("Catalog quality check failed");
    }
}
