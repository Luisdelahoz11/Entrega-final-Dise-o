package payment.repository;

import payment.config.DatabaseConfig;
import payment.model.Promotion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PromotionDaoImpl implements PromotionDao {

    @Override
    public long save(String code, String description, double discount, long minAmount,
                    int minRentals, String validFrom, String validUntil) throws Exception {
        String sql = "INSERT INTO promotions (code, description, discount, min_amount, min_rentals, "
                   + "valid_from, valid_until, active) "
                   + "VALUES (?, ?, ?, ?, ?, ?::TIMESTAMP, ?::TIMESTAMP, TRUE) RETURNING id";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setString(2, description);
            ps.setDouble(3, discount);
            ps.setLong(4, minAmount);
            ps.setInt(5, minRentals);
            ps.setString(6, validFrom);
            ps.setString(7, validUntil);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("No se pudo guardar la promoción.");
    }

    @Override
    public void update(long id, String description, double discount, String validUntil) throws Exception {
        String sql = "UPDATE promotions SET description = ?, discount = ?, valid_until = ?::TIMESTAMP "
                   + "WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, description);
            ps.setDouble(2, discount);
            ps.setString(3, validUntil);
            ps.setLong(4, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void deactivate(long id) throws Exception {
        String sql = "UPDATE promotions SET active = FALSE WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Promotion findById(long id) throws Exception {
        String sql = "SELECT * FROM promotions WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Promotion findByCode(String code) throws Exception {
        String sql = "SELECT * FROM promotions WHERE code = ? AND active = TRUE";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Promotion> findActive() throws Exception {
        String sql = "SELECT * FROM promotions WHERE active = TRUE "
                   + "AND (valid_from IS NULL OR valid_from <= NOW()) "
                   + "AND (valid_until IS NULL OR valid_until >= NOW()) "
                   + "ORDER BY discount DESC";
        List<Promotion> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public List<Promotion> findAll() throws Exception {
        String sql = "SELECT * FROM promotions ORDER BY id DESC";
        List<Promotion> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Promotion mapRow(ResultSet rs) throws SQLException {
        Promotion p = new Promotion();
        p.setId(rs.getLong("id"));
        p.setCode(rs.getString("code"));
        p.setDescription(rs.getString("description"));
        p.setDiscount(rs.getDouble("discount"));
        p.setMinAmount(rs.getLong("min_amount"));
        p.setMinRentals(rs.getInt("min_rentals"));
        p.setValidFrom(rs.getString("valid_from"));
        p.setValidUntil(rs.getString("valid_until"));
        p.setActive(rs.getBoolean("active"));
        return p;
    }
}
