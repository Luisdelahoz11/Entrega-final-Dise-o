package payment.repository;

import payment.config.DatabaseConfig;
import payment.model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransactionDaoImpl implements TransactionDao {

    @Override
    public boolean existsApproved(String reference) throws Exception {
        String sql = "SELECT COUNT(*) FROM transactions WHERE reference = ? AND status = 'APPROVED'";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reference);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    @Override
    public long save(String wompiId, String reference, String clientId,
                    String clientEmail, long amountCOP, String status,
                    String paymentMethod, String promoApplied) throws Exception {
        String sql = "INSERT INTO transactions (wompi_id, reference, client_id, client_email, "
                   + "amount_cop, status, payment_method, promo_applied, created_at) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW()) RETURNING id";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, wompiId);
            ps.setString(2, reference);
            ps.setString(3, clientId);
            ps.setString(4, clientEmail);
            ps.setLong(5, amountCOP);
            ps.setString(6, status);
            ps.setString(7, paymentMethod);
            ps.setString(8, promoApplied);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("No se pudo guardar la transacción.");
    }

    @Override
    public void updateStatus(String wompiId, String newStatus) throws Exception {
        String sql = "UPDATE transactions SET status = ?, updated_at = NOW() WHERE wompi_id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setString(2, wompiId);
            ps.executeUpdate();
        }
    }

    @Override
    public Transaction findById(long id) throws Exception {
        String sql = "SELECT * FROM transactions WHERE id = ?";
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
    public Transaction findByWompiId(String wompiId) throws Exception {
        String sql = "SELECT * FROM transactions WHERE wompi_id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, wompiId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Transaction> findByClientId(String clientId) throws Exception {
        String sql = "SELECT * FROM transactions WHERE client_id = ? ORDER BY created_at DESC";
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public int countApprovedByClient(String clientId) throws Exception {
        String sql = "SELECT COUNT(*) FROM transactions WHERE client_id = ? AND status = 'APPROVED'";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction tx = new Transaction();
        tx.setId(rs.getLong("id"));
        tx.setWompiId(rs.getString("wompi_id"));
        tx.setReference(rs.getString("reference"));
        tx.setClientId(rs.getString("client_id"));
        tx.setClientEmail(rs.getString("client_email"));
        tx.setAmountCOP(rs.getLong("amount_cop"));
        tx.setStatus(rs.getString("status"));
        tx.setPaymentMethod(rs.getString("payment_method"));
        tx.setPromoApplied(rs.getString("promo_applied"));
        tx.setCreatedAt(rs.getString("created_at"));
        tx.setUpdatedAt(rs.getString("updated_at"));
        return tx;
    }
}
