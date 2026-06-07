package payment.repository;

import payment.config.DatabaseConfig;
import payment.model.LedgerEntry;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LedgerDaoImpl implements LedgerDao {

    @Override
    public long save(String type, String reference, long amountCOP,
                    String description, String ownerId) throws Exception {
        String sql = "INSERT INTO ledger_entries (type, reference, amount_cop, description, owner_id, created_at) "
                   + "VALUES (?, ?, ?, ?, ?, NOW()) RETURNING id";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setString(2, reference);
            ps.setLong(3, amountCOP);
            ps.setString(4, description);
            ps.setString(5, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("No se pudo registrar la entrada en el libro mayor.");
    }

    @Override
    public long saveWithClient(String type, String reference, long amountCOP,
                              String clientId, String ownerId, String description) throws Exception {
        String sql = "INSERT INTO ledger_entries (type, reference, amount_cop, client_id, owner_id, description, created_at) "
                   + "VALUES (?, ?, ?, ?, ?, ?, NOW()) RETURNING id";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setString(2, reference);
            ps.setLong(3, amountCOP);
            ps.setString(4, clientId);
            ps.setString(5, ownerId);
            ps.setString(6, description);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("No se pudo registrar la entrada en el libro mayor con cliente.");
    }

    @Override
    public LedgerEntry findById(long id) throws Exception {
        String sql = "SELECT * FROM ledger_entries WHERE id = ?";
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
    public long sumByType(String type, String from, String to) throws Exception {
        String sql = "SELECT COALESCE(SUM(amount_cop), 0) FROM ledger_entries "
                   + "WHERE type = ? AND created_at BETWEEN ?::TIMESTAMP AND ?::TIMESTAMP";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setString(2, from);
            ps.setString(3, to);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        return 0;
    }

    @Override
    public long sumByOwnerAndType(String ownerId, String type, String from, String to) throws Exception {
        String sql = "SELECT COALESCE(SUM(amount_cop), 0) FROM ledger_entries "
                   + "WHERE owner_id = ? AND type = ? AND created_at BETWEEN ?::TIMESTAMP AND ?::TIMESTAMP";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ownerId);
            ps.setString(2, type);
            ps.setString(3, from);
            ps.setString(4, to);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        return 0;
    }

    @Override
    public List<LedgerEntry> findByOwner(String ownerId, String from, String to) throws Exception {
        String sql = "SELECT * FROM ledger_entries WHERE owner_id = ? "
                   + "AND created_at BETWEEN ?::TIMESTAMP AND ?::TIMESTAMP ORDER BY created_at DESC";
        List<LedgerEntry> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ownerId);
            ps.setString(2, from);
            ps.setString(3, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private LedgerEntry mapRow(ResultSet rs) throws SQLException {
        LedgerEntry e = new LedgerEntry();
        e.setId(rs.getLong("id"));
        e.setType(rs.getString("type"));
        e.setReference(rs.getString("reference"));
        e.setAmountCOP(rs.getLong("amount_cop"));
        e.setDescription(rs.getString("description"));
        e.setClientId(rs.getString("client_id"));
        e.setOwnerId(rs.getString("owner_id"));
        e.setCreatedAt(rs.getString("created_at"));
        return e;
    }
}
