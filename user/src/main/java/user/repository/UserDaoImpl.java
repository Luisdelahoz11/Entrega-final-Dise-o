package user.repository;

import user.model.User;
import user.config.DatabaseConfig;
import user.dto.InactiveMechanicDto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de persistencia JDBC para el servicio de usuarios.
 */
public class UserDaoImpl implements UserDao {

    @Override
    public User findById(long id) throws Exception {
        String sql = "SELECT id, name, email, role, phone, address, active, last_activity, created_at FROM users WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    @Override
    public User findByEmail(String email) throws Exception {
        String sql = "SELECT id, name, email, role, phone, address, active, last_activity, created_at FROM users WHERE email = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<User> listAll(String roleFilter) throws Exception {
        List<User> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT id, name, email, role, phone, address, active, last_activity, created_at FROM users");
        if (roleFilter != null && !roleFilter.trim().isEmpty()) {
            sql.append(" WHERE role = ?");
        }

        try (Connection conn = DatabaseConfig.getInstance().getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            if (roleFilter != null && !roleFilter.trim().isEmpty()) {
                ps.setString(1, roleFilter.toUpperCase());
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapUser(rs));
                }
            }
        }
        return list;
    }

    @Override
    public boolean update(User user) throws Exception {
        String sql = "UPDATE users SET name = ?, email = ?, role = ?, phone = ?, address = ?, active = ?, last_activity = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getRole());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getAddress());
            ps.setBoolean(6, user.isActive());
            ps.setTimestamp(7, user.getLastActivity());
            ps.setLong(8, user.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(long id) throws Exception {
        // En lugar de eliminación física para no romper llaves foráneas, aplicamos un borrado lógico (desactivación).
        String sql = "UPDATE users SET active = false WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<InactiveMechanicDto> listInactiveMechanics(int minDaysInactive) throws Exception {
        List<InactiveMechanicDto> result = new ArrayList<>();
        // Query de ejemplo que calcula mecánicos inactivos
        String sql = "SELECT id, name, role, last_activity, "
                + "EXTRACT(DAY FROM (NOW() - last_activity)) as days_inactive "
                + "FROM users WHERE role = 'MECANICO' AND active = true "
                + "AND last_activity < NOW() - CAST(? || ' days' AS INTERVAL)";

        try (Connection conn = DatabaseConfig.getInstance().getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, minDaysInactive);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    InactiveMechanicDto dto = new InactiveMechanicDto();
                    dto.setId(rs.getLong("id"));
                    dto.setName(rs.getString("name"));
                    dto.setRole(rs.getString("role"));
                    dto.setLastActivity(rs.getTimestamp("last_activity"));
                    dto.setDaysInactive(rs.getInt("days_inactive"));
                    dto.setAssignedMaintenances(0); // Mockeado o calculado por el servicio
                    result.add(dto);
                }
            }
        } catch (SQLException e) {
            // Manejamos posible sintaxis no compatible si la base de datos no soporta Postgres temporalmente (ej. H2 de testing)
            // Agregando lógica de retorno segura
            throw e;
        }
        return result;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setRole(rs.getString("role"));
        u.setPhone(rs.getString("phone"));
        u.setAddress(rs.getString("address"));
        u.setActive(rs.getBoolean("active"));
        u.setLastActivity(rs.getTimestamp("last_activity"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        return u;
    }

    // Agrega esta implementación al final de tu clase UserDaoImpl
    @Override
    public boolean save(User user) throws Exception {
        String sql = "INSERT INTO users (id, name, email, role, phone, address, active, last_activity, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getInstance().getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, user.getId()); // Sincroniza el ID exacto asignado por Auth
            ps.setString(2, user.getName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getAddress());
            ps.setBoolean(7, user.isActive());
            ps.setTimestamp(8, user.getLastActivity());
            ps.setTimestamp(9, user.getCreatedAt());

            return ps.executeUpdate() > 0;
        }
    }
}
