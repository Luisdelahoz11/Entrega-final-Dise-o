package warehouse.repository;

import warehouse.config.DatabaseConfig;
import warehouse.model.Part;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Implementación JDBC para almacenar y buscar repuestos en PostgreSQL.
 */
public class PartDaoImpl implements PartDao {

    @Override
    public Part findById(long id) throws Exception {
        String sql = "SELECT * FROM parts WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    @Override
    public List<Part> findByNameOrCode(String query) throws Exception {
        String sql = "SELECT * FROM parts WHERE LOWER(name) LIKE ? OR LOWER(code) LIKE ?";
        String pattern = "%" + query.toLowerCase() + "%";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            return executeList(ps);
        }
    }

    @Override
    public List<Part> findAll() throws Exception {
        String sql = "SELECT * FROM parts ORDER BY name";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return executeList(ps);
        }
    }

    @Override
    public void updateStock(long partId, int newStock) throws Exception {
        String sql = "UPDATE parts SET current_stock = ?, updated_at = NOW() WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setLong(2, partId);
            ps.executeUpdate();
        }
    }

    @Override
    public void saveRequest(String name, String description, String category) throws Exception {
        String sql = "INSERT INTO part_requests (name, description, category, created_at) VALUES (?, ?, ?, NOW())";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setString(3, category);
            ps.executeUpdate();
        }
    }

    private List<Part> executeList(PreparedStatement ps) throws Exception {
        List<Part> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Part mapRow(ResultSet rs) throws SQLException {
        Part p = new Part();
        p.setId(rs.getLong("id"));
        p.setName(rs.getString("name"));
        p.setCode(rs.getString("code"));
        p.setCategory(rs.getString("category"));
        p.setDescription(rs.getString("description"));
        p.setCurrentStock(rs.getInt("current_stock"));
        p.setMinimumStock(rs.getInt("minimum_stock"));
        p.setUnit(rs.getString("unit"));
        p.setUnitPrice(rs.getDouble("unit_price"));
        return p;
    }

    @Override
    public List<Map<String, Object>> getDemand(String from, String to) throws Exception {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
