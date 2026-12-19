package bookvault.etl;

import bookvault.app.util.Json;
import java.util.*;

public final class QualityRules {
    private QualityRules() {}

    public static List<InventoryRow> read(String json) {
        return Json.array(Json.object(Json.parse(json)).get("books")).stream()
            .map(InventoryRow::from).toList();
    }

    public record Assessment(int sourceCount, List<InventoryRow> accepted,
        Map<String,Integer> duplicates, long invalidRows, Double averagePrice,
        double previousAveragePrice, Double driftPercent, boolean driftAlert) {
        public boolean passed() {
            return sourceCount==accepted.size() && duplicates.isEmpty() && invalidRows==0 && !driftAlert;
        }

        public Map<String,Object> report() {
            Map<String,Object> result=new LinkedHashMap<>();
            result.put("source_count",sourceCount);
            result.put("target_count",accepted.size());
            result.put("duplicate_isbns",duplicates);
            result.put("invalid_rows",invalidRows);
            result.put("average_price",averagePrice);
            result.put("previous_average_price",previousAveragePrice);
            result.put("price_drift_percent",driftPercent);
            result.put("price_drift_alert",driftAlert);
            result.put("passed",passed());
            return result;
        }
    }

    public static Assessment assess(List<InventoryRow> source,List<InventoryRow> previous) {
        Map<String,Integer> counts=new LinkedHashMap<>();
        for (InventoryRow row:source) if(row.isbn()!=null) counts.merge(row.isbn(),1,Integer::sum);
        Map<String,Integer> duplicates=new LinkedHashMap<>();
        counts.forEach((key,count) -> { if(count>1) duplicates.put(key,count); });
        long invalid=source.stream().filter(row -> !row.valid()).count();
        List<InventoryRow> accepted=source.stream().filter(InventoryRow::valid)
            .filter(row -> counts.get(row.isbn())==1).toList();
        double previousAverage=previous.stream().filter(InventoryRow::valid).mapToDouble(InventoryRow::price).average()
            .orElseThrow(() -> new IllegalArgumentException("Previous valid catalog is required"));
        Double average=accepted.isEmpty()?null:accepted.stream().mapToDouble(InventoryRow::price).average().orElseThrow();
        Double drift=average==null?null:Math.abs(average-previousAverage)*100/previousAverage;
        return new Assessment(source.size(),accepted,duplicates,invalid,average,previousAverage,drift,drift==null||drift>25.0);
    }
}
