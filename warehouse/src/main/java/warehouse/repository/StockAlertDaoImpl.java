package warehouse.repository;

import warehouse.config.DatabaseConfig;
import warehouse.model.StockAlert;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC de la gestión de alertas de stock mínimo.
 */
public class StockAlertDaoImpl implements StockAlertDao {

    @Override
    public boolean existsPendingForPart(long partId) throws Exception {
        String sql = "SELECT COUNT(*) FROM stock_alerts WHERE part_id = ? AND status = 'PENDIENTE'";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, partId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    @Override
    public void createAlert(long partId) throws Exception {
        String sql = "INSERT INTO stock_alerts (part_id, status, triggered_at) VALUES (?, 'PENDIENTE', NOW())";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, partId);
            ps.executeUpdate();
        }
    }

    @Override
    public List<StockAlert> findPending() throws Exception {
        String sql = "SELECT sa.id, sa.part_id, p.name AS part_name, "
                   + "p.current_stock, p.minimum_stock, sa.status, sa.triggered_at "
                   + "FROM stock_alerts sa "
                   + "JOIN parts p ON p.id = sa.part_id "
                   + "WHERE sa.status = 'PENDIENTE' "
                   + "ORDER BY sa.triggered_at DESC";
        List<StockAlert> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                StockAlert a = new StockAlert();
                a.setId(rs.getLong("id"));
                a.setPartId(rs.getLong("part_id"));
                a.setPartName(rs.getString("part_name"));
                a.setCurrentStock(rs.getInt("current_stock"));
                a.setMinimumStock(rs.getInt("minimum_stock"));
                a.setStatus(rs.getString("status"));
                a.setTriggeredAt(rs.getString("triggered_at"));
                list.add(a);
            }
        }
        return list;
    }

    @Override
    public void resolve(long alertId) throws Exception {
        String sql = "UPDATE stock_alerts SET status = 'RESUELTA', resolved_at = NOW() WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, alertId);
            ps.executeUpdate();
        }
    }
}
