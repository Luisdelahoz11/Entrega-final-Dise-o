package report.service;

import report.dto.ReportResponseDto;
import report.exception.ApiException;
import report.factory.DaoFactory;
import report.model.DateRangeParams;
import report.repository.ReportDao;
import report.util.ServiceClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Capa de negocio del Report Service (rediseñado).
 *
 * Ya NO hace queries SQL sobre datos de otros MS.
 * Cada método:
 *   1. Calcula el hash de los parámetros → busca en report_cache
 *   2. Si hay caché vigente lo devuelve directamente
 *   3. Si no, llama a los MS correspondientes por HTTP, agrega los datos
 *      y guarda el resultado en caché antes de responder
 */
public class ReportService {

    private final ReportDao reportDao;
    private final int cacheTtlHours;

    public ReportService() {
        this.reportDao    = DaoFactory.getReportDao();
        this.cacheTtlHours = loadTtl();
    }

    // Constructor para tests
    public ReportService(ReportDao reportDao) {
        this.reportDao    = reportDao;
        this.cacheTtlHours = 4;
    }

    // ── 1. Demanda de bicicletas ───────────────────────────────

    public Map<String, Object> getBikeDemandReport(DateRangeParams range)
            throws IOException, InterruptedException {
        return cached("demanda_bicicletas", range.from + range.to, () -> {
            String url = ServiceClient.RENTAL_SERVICE + "/api/rentals/demand"
                + ServiceClient.buildQuery("from", range.from, "to", range.to);
            List<Map<String, Object>> data = ServiceClient.getList(url);
            return new ReportResponseDto("demanda_bicicletas", range.from, range.to, data).toMap();
        });
    }

    // ── 2. Arrendadores activos ────────────────────────────────

    public Map<String, Object> getActiveOwnersReport(DateRangeParams range)
            throws IOException, InterruptedException {
        return cached("arrendadores_activos", range.from + range.to, () -> {
            String url = ServiceClient.USER_SERVICE + "/api/users"
                + ServiceClient.buildQuery("role", "ARRENDADOR",
                                           "active_from", range.from,
                                           "active_to",   range.to);
            List<Map<String, Object>> data = ServiceClient.getList(url);
            return new ReportResponseDto("arrendadores_activos", range.from, range.to, data).toMap();
        });
    }

    // ── 3. Productividad de mecánicos ─────────────────────────

    public Map<String, Object> getMechanicProductivityReport(DateRangeParams range)
            throws IOException, InterruptedException {
        return cached("productividad_mecanicos", range.from + range.to, () -> {
            String url = ServiceClient.MAINTENANCE_SERVICE + "/api/maintenances/productivity"
                + ServiceClient.buildQuery("from", range.from, "to", range.to);
            List<Map<String, Object>> data = ServiceClient.getList(url);
            return new ReportResponseDto("productividad_mecanicos", range.from, range.to, data).toMap();
        });
    }

    // ── 4. Clientes más activos ───────────────────────────────

    public Map<String, Object> getActiveClientsReport(DateRangeParams range)
            throws IOException, InterruptedException {
        return cached("clientes_activos", range.from + range.to, () -> {
            String url = ServiceClient.RENTAL_SERVICE + "/api/rentals/top-clients"
                + ServiceClient.buildQuery("from", range.from, "to", range.to, "limit", "50");
            List<Map<String, Object>> data = ServiceClient.getList(url);
            return new ReportResponseDto("clientes_activos", range.from, range.to, data).toMap();
        });
    }

    // ── 5. Entregas por repartidor ────────────────────────────

    public Map<String, Object> getDeliveriesByRiderReport(DateRangeParams range, String riderId)
            throws IOException, InterruptedException {
        if (riderId == null || riderId.isBlank())
            throw new ApiException(400, "El parámetro rider_id es obligatorio");

        return cached("entregas_repartidor", range.from + range.to + riderId, () -> {
            String url = ServiceClient.DELIVERY_SERVICE + "/api/deliveries/history"
                + ServiceClient.buildQuery("rider_id", riderId,
                                           "from",     range.from,
                                           "to",       range.to);
            List<Map<String, Object>> deliveries = ServiceClient.getList(url);
            Map<String, Object> report = new ReportResponseDto(
                "entregas_por_repartidor", range.from, range.to, deliveries).toMap();
            Map<String, Object> enriched = new LinkedHashMap<>(report);
            enriched.put("rider_id", riderId);
            return enriched;
        });
    }

    // ── 6. Inventario de repuestos ────────────────────────────

    public Map<String, Object> getInventoryReport(DateRangeParams range)
            throws IOException, InterruptedException {
        return cached("inventario_repuestos", range.from + range.to, () -> {
            // Demanda del período → viene del warehouse-service
            String demandUrl = ServiceClient.WAREHOUSE_SERVICE + "/api/spare-parts/demand"
                + ServiceClient.buildQuery("from", range.from, "to", range.to);
            List<Map<String, Object>> demand = ServiceClient.getList(demandUrl);

            // Stock actual
            String stockUrl = ServiceClient.WAREHOUSE_SERVICE + "/api/spare-parts?size=500";
            List<Map<String, Object>> stock = ServiceClient.getList(stockUrl);

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("most_demanded",  demand.stream().limit(10).toList());
            payload.put("least_demanded", demand.stream()
                    .sorted(Comparator.comparingLong(r -> ((Number) r.getOrDefault("total_used", 0)).longValue()))
                    .limit(10).toList());
            payload.put("current_stock",  stock);
            return new ReportResponseDto("inventario_repuestos", range.from, range.to, payload).toMap();
        });
    }

    // ── 7. Reseñas y calificaciones ───────────────────────────

    public Map<String, Object> getReviewsReport(DateRangeParams range)
            throws IOException, InterruptedException {
        return cached("resenas_calificaciones", range.from + range.to, () -> {
            String url = ServiceClient.REVIEW_SERVICE + "/api/reviews/avg-by-bike"
                + ServiceClient.buildQuery("from", range.from, "to", range.to);
            List<Map<String, Object>> data = ServiceClient.getList(url);
            return new ReportResponseDto("resenas_calificaciones", range.from, range.to, data).toMap();
        });
    }

    // ── Caché helper ──────────────────────────────────────────

    @FunctionalInterface
    private interface ReportSupplier {
        Map<String, Object> get() throws IOException, InterruptedException;
    }

    private Map<String, Object> cached(String reportType, String rawKey,
                                        ReportSupplier supplier)
            throws IOException, InterruptedException {
        String hash = sha256(reportType + ":" + rawKey);
        try {
            String cachedJson = reportDao.getCachedReport(reportType, hash);
            if (cachedJson != null) {
                // Deserializar y marcar como caché
                @SuppressWarnings("unchecked")
                Map<String, Object> result = report.util.JsonUtil.GSON.fromJson(
                    cachedJson, LinkedHashMap.class);
                result.put("from_cache", true);
                return result;
            }
        } catch (Exception e) {
            // Si falla la BD de caché, continuamos sin caché
        }

        Map<String, Object> result = supplier.get();

        try {
            String json = report.util.JsonUtil.GSON.toJson(result);
            reportDao.saveCache(reportType, hash, json, cacheTtlHours);
        } catch (Exception e) {
            // Error de caché no debe interrumpir la respuesta
        }

        return result;
    }

    // ── Utils ──────────────────────────────────────────────────

    private static String sha256(String input) {
        try {
            Mac hmac = Mac.getInstance("HmacSHA256");
            hmac.init(new SecretKeySpec("report-cache-key".getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"));
            byte[] hash = hmac.doFinal(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return Integer.toHexString(input.hashCode()); // fallback
        }
    }

    private static int loadTtl() {
        try (InputStream in = ReportService.class
                .getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) return 4;
            Properties p = new Properties();
            p.load(in);
            return Integer.parseInt(p.getProperty("cache.ttl.hours", "4"));
        } catch (Exception e) {
            return 4;
        }
    }
}