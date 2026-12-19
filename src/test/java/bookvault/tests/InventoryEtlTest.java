package bookvault.tests;

import bookvault.app.util.Resources;
import bookvault.etl.CatalogEtl;
import bookvault.etl.InventoryRow;
import bookvault.etl.QualityRules;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class InventoryEtlTest {
    @Test
    public void verifyCleanCatalog() throws Exception {
        Path database = Files.createTempFile("bookvault-clean-", ".db");
        try {
            Map<String, Object> report = CatalogEtl.run(
                    Resources.text("/data/catalog.json"),
                    Resources.text("/data/previous_catalog.json"),
                    database
            );
            Assert.assertEquals(report.get("source_count"), 8);
            Assert.assertEquals(report.get("target_count"), 8L);
            Assert.assertEquals(report.get("passed"), true);
        } finally {
            Files.deleteIfExists(database);
        }
    }

    @Test
    public void verifyInvalidCatalog() throws Exception {
        Path database = Files.createTempFile("bookvault-bad-", ".db");
        try {
            Map<String, Object> report = CatalogEtl.run(
                    Resources.text("/data/catalog_bad.json"),
                    Resources.text("/data/previous_catalog.json"),
                    database
            );
            Assert.assertEquals(report.get("passed"), false);
            Assert.assertEquals(report.get("sql_reconciled"), true);
            Assert.assertTrue(((Number) report.get("sql_duplicate_groups")).longValue() > 0);
            Assert.assertTrue(((Number) report.get("sql_invalid_rows")).longValue() > 0);
        } finally {
            Files.deleteIfExists(database);
        }
    }

    @Test
    public void verifyPriceDrift() throws Exception {
        List<InventoryRow> original = QualityRules.read(Resources.text("/data/catalog.json"));
        List<InventoryRow> increased = original.stream()
                .map(row -> new InventoryRow(row.isbn(), row.title(), row.price() * 2, row.stockQty()))
                .toList();

        Assert.assertTrue(QualityRules.assess(increased, original).driftAlert());
    }

    @Test
    public void verifyDatabaseRowAndConstraints() throws Exception {
        Path database = Files.createTempFile("bookvault-sql-", ".db");
        try {
            CatalogEtl.run(
                    Resources.text("/data/catalog.json"),
                    Resources.text("/data/previous_catalog.json"),
                    database
            );

            try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database);
                 PreparedStatement select = connection.prepareStatement(
                         "select title, stock_qty from fact_inventory where isbn = ?")) {

                // Query the loaded database directly.
                select.setString(1, "9781449325862");
                try (ResultSet result = select.executeQuery()) {
                    Assert.assertTrue(result.next());
                    Assert.assertEquals(result.getString("title"), "Git Pocket Guide");
                    Assert.assertTrue(result.getInt("stock_qty") >= 0);
                    Assert.assertFalse(result.next());
                }

                // The primary key must reject duplicate ISBNs.
                try (PreparedStatement insert = connection.prepareStatement(
                        "insert into fact_inventory values (?, ?, ?, ?)")) {
                    insert.setString(1, "9781449325862");
                    insert.setString(2, "Duplicate");
                    insert.setDouble(3, 10);
                    insert.setInt(4, 1);
                    Assert.expectThrows(SQLException.class, () -> insert.executeUpdate());

                    // The CHECK constraint must reject negative stock.
                    insert.setString(1, "invalid-stock");
                    insert.setInt(4, -1);
                    Assert.expectThrows(SQLException.class, () -> insert.executeUpdate());
                }
            }
        } finally {
            Files.deleteIfExists(database);
        }
    }
}
