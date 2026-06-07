package report.repository;
 
import java.util.List;
import java.util.Map;
 
/**
 * DAO del Report Service — ya NO hace queries locales sobre datos de otros MS.
 * Solo persiste y consulta la tabla report_cache.
 */
public interface ReportDao {
 
    /** Busca un reporte cacheado vigente. Devuelve null si no existe o expiró. */
    String getCachedReport(String reportType, String paramsHash) throws Exception;
 
    /** Guarda (insert o update) un reporte en caché. ttlHours = tiempo de vida. */
    void saveCache(String reportType, String paramsHash, String payload, int ttlHours) throws Exception;
 
    /** Limpia entradas expiradas. Llamar periódicamente. */
    void deleteExpiredCache() throws Exception;
}
 