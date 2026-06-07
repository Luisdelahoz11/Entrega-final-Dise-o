package warehouse.repository;

import warehouse.config.DatabaseConfig;
import warehouse.model.Novedad;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC para administrar novedades de taller de mecánicos y de clientes.
 */
public class NovedadDaoImpl implements NovedadDao {

    @Override
    public long save(String userId, String role, String title, String description) throws Exception {
        String sql = "INSERT INTO novedades (user_id, role, title, description, created_at) "
                   + "VALUES (?, ?, ?, ?, NOW()) RETURNING id";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, role);
            ps.setString(3, title);
            ps.setString(4, description);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    @Override
    public Novedad findById(long id) throws Exception {
        String sql = "SELECT * FROM novedades WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public List<Novedad> findByUser(String userId) throws Exception {
        String sql = "SELECT * FROM novedades WHERE user_id = ? ORDER BY created_at DESC";
        return query(sql, ps -> ps.setString(1, userId));
    }

    @Override
    public List<Novedad> findAll() throws Exception {
        String sql = "SELECT * FROM novedades ORDER BY created_at DESC";
        return query(sql, ps -> {});
    }

    @Override
    public void update(long id, String title, String description) throws Exception {
        String sql = "UPDATE novedades SET title = ?, description = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, description);
            ps.setLong(3, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws Exception {
        String sql = "DELETE FROM novedades WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @FunctionalInterface
    private interface Binder {
        void bind(PreparedStatement ps) throws Exception;
    }

    private List<Novedad> query(String sql, Binder binder) throws Exception {
        List<Novedad> list = new ArrayList<>();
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

    private Novedad mapRow(ResultSet rs) throws SQLException {
        Novedad n = new Novedad();
        n.setId(rs.getLong("id"));
        n.setUserId(rs.getString("user_id"));
        n.setRole(rs.getString("role"));
        n.setTitle(rs.getString("title"));
        n.setDescription(rs.getString("description"));
        n.setCreatedAt(rs.getString("created_at"));
        return n;
    }
}
