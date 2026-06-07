package warehouse.repository;

import warehouse.config.DatabaseConfig;
import warehouse.model.PartOrder;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC para administrar los pedidos de repuestos facturados a mecánicos.
 */
public class PartOrderDaoImpl implements PartOrderDao {

    @Override
    public long save(long partId, String mechanicId, String maintenanceId, int quantity) throws Exception {
        String sql = "INSERT INTO part_orders (part_id, mechanic_id, maintenance_id, quantity, status, delivered_at) "
                   + "VALUES (?, ?, ?, ?, 'PENDIENTE', NOW()) RETURNING id";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, partId);
            ps.setString(2, mechanicId);
            ps.setString(3, maintenanceId);
            ps.setInt(4, quantity);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    @Override
    public PartOrder findById(long id) throws Exception {
        String sql = "SELECT po.*, p.name AS part_name "
                   + "FROM part_orders po "
                   + "JOIN parts p ON p.id = po.part_id "
                   + "WHERE po.id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public List<PartOrder> findAll() throws Exception {
        String sql = "SELECT po.*, p.name AS part_name "
                   + "FROM part_orders po "
                   + "JOIN parts p ON p.id = po.part_id "
                   + "ORDER BY po.delivered_at DESC";
        return query(sql, ps -> {});
    }

    @Override
    public List<PartOrder> findByStatus(String status) throws Exception {
        String sql = "SELECT po.*, p.name AS part_name "
                   + "FROM part_orders po "
                   + "JOIN parts p ON p.id = po.part_id "
                   + "WHERE po.status = ? "
                   + "ORDER BY po.delivered_at DESC";
        return query(sql, ps -> ps.setString(1, status));
    }

    @Override
    public List<PartOrder> findByMechanic(String mechanicId) throws Exception {
        String sql = "SELECT po.*, p.name AS part_name "
                   + "FROM part_orders po "
                   + "JOIN parts p ON p.id = po.part_id "
                   + "WHERE po.mechanic_id = ? "
                   + "ORDER BY po.delivered_at DESC";
        return query(sql, ps -> ps.setString(1, mechanicId));
    }

    @Override
    public List<PartOrder> findByPeriod(String from, String to) throws Exception {
        String sql = "SELECT po.*, p.name AS part_name "
                   + "FROM part_orders po "
                   + "JOIN parts p ON p.id = po.part_id "
                   + "WHERE po.delivered_at BETWEEN ?::TIMESTAMP AND ?::TIMESTAMP "
                   + "ORDER BY po.delivered_at DESC";
        return query(sql, ps -> {
            ps.setString(1, from);
            ps.setString(2, to);
        });
    }

    @Override
    public void updateStatus(long orderId, String newStatus) throws Exception {
        String sql = "UPDATE part_orders SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setLong(2, orderId);
            ps.executeUpdate();
        }
    }

    @FunctionalInterface
    private interface Binder {
        void bind(PreparedStatement ps) throws Exception;
    }

    private List<PartOrder> query(String sql, Binder binder) throws Exception {
        List<PartOrder> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private PartOrder mapRow(ResultSet rs) throws SQLException {
        PartOrder o = new PartOrder();
        o.setId(rs.getLong("id"));
        o.setPartId(rs.getLong("part_id"));
        o.setPartName(rs.getString("part_name"));
        o.setMechanicId(rs.getString("mechanic_id"));
        o.setMaintenanceId(rs.getString("maintenance_id"));
        o.setQuantity(rs.getInt("quantity"));
        o.setStatus(rs.getString("status"));
        o.setDeliveredAt(rs.getString("delivered_at"));
        return o;
    }
}
