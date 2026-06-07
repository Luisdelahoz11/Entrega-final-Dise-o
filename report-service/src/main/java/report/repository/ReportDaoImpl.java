
package report.repository;
 
import report.config.DatabaseConfig;
 
import java.sql.*;
 
/**
 * Implementación JDBC del ReportDao.
 * Solo opera sobre la tabla report_cache — sin queries a datos de otros MS.
 */
public class ReportDaoImpl implements ReportDao {
 
    @Override
    public String getCachedReport(String reportType, String paramsHash) throws Exception {
        String sql = """
            SELECT payload FROM report_cache
            WHERE report_type = ? AND params_hash = ? AND expires_at > NOW()
            """;
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reportType);
            ps.setString(2, paramsHash);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("payload") : null;
            }
        }
    }
 
    @Override
    public void saveCache(String reportType, String paramsHash,
                          String payload, int ttlHours) throws Exception {
        // UPSERT: si ya existe el par (report_type, params_hash) lo actualiza
        String sql = """
            INSERT INTO report_cache (report_type, params_hash, payload, generated_at, expires_at)
            VALUES (?, ?, ?, NOW(), NOW() + ?::interval)
            ON CONFLICT (report_type, params_hash)
            DO UPDATE SET payload = EXCLUDED.payload,
                          generated_at = NOW(),
                          expires_at = EXCLUDED.expires_at
            """;
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reportType);
            ps.setString(2, paramsHash);
            ps.setString(3, payload);
            ps.setString(4, ttlHours + " hours");
            ps.executeUpdate();
        }
    }
 
    @Override
    public void deleteExpiredCache() throws Exception {
        String sql = "DELETE FROM report_cache WHERE expires_at <= NOW()";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }
}