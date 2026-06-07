package report.dto;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DTO de respuesta estándar para todos los reportes.
 * Garantiza un sobre (envelope) JSON uniforme en toda la API.
 */
public class ReportResponseDto {
    private final String report;
    private final Map<String, String> period;
    private final Object data;
    private final String generated_at;

    public ReportResponseDto(String reportName, String from, String to, Object data) {
        this.report = reportName;
        this.period = Map.of("from", from, "to", to);
        this.data = data;
        this.generated_at = Instant.now().toString();
    }

    /** Convierte a Map para serialización JSON compatible con la capa de presentación. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("report", report);
        map.put("period", period);
        map.put("data", data);
        map.put("generated_at", generated_at);
        return map;
    }

    public String getReport() { return report; }
    public Map<String, String> getPeriod() { return period; }
    public Object getData() { return data; }
    public String getGenerated_at() { return generated_at; }
}
