package payment.repository;

import payment.config.DatabaseConfig;
import payment.model.OwnerBalance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OwnerBalanceDaoImpl implements OwnerBalanceDao {

@Override
public void upsertBalance(String ownerId, String type, long amountCOP) throws Exception {
    // Versión corregida: evita el bug de EXCLUDED con columnas variables
    String sql = "INSERT INTO owner_balances "
               + "(owner_id, total_earnings, total_costs, net_balance, last_updated) "
               + "VALUES (?, "
               + "  CASE WHEN ? = 'INGRESO' THEN ? ELSE 0 END, "
               + "  CASE WHEN ? = 'EGRESO'  THEN ? ELSE 0 END, "
               + "  CASE WHEN ? = 'INGRESO' THEN ? ELSE -? END, "
               + "  NOW()) "
               + "ON CONFLICT (owner_id) DO UPDATE SET "
               + "  total_earnings = owner_balances.total_earnings + "
               + "      CASE WHEN ? = 'INGRESO' THEN ? ELSE 0 END, "
               + "  total_costs    = owner_balances.total_costs + "
               + "      CASE WHEN ? = 'EGRESO'  THEN ? ELSE 0 END, "
               + "  net_balance    = owner_balances.net_balance + "
               + "      CASE WHEN ? = 'INGRESO' THEN ? ELSE -? END, "
               + "  last_updated   = NOW()";

    try (Connection conn = DatabaseConfig.getInstance().getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        // INSERT params (8)
        ps.setString(1, ownerId);
        ps.setString(2, type);   ps.setLong(3, amountCOP);
        ps.setString(4, type);   ps.setLong(5, amountCOP);
        ps.setString(6, type);   ps.setLong(7, amountCOP);
        ps.setLong(8, amountCOP);
        // UPDATE params (8)
        ps.setString(9, type);   ps.setLong(10, amountCOP);
        ps.setString(11, type);  ps.setLong(12, amountCOP);
        ps.setString(13, type);  ps.setLong(14, amountCOP);
        ps.setLong(15, amountCOP);
        ps.executeUpdate();
    }
}

    @Override
    public OwnerBalance findByOwnerId(String ownerId) throws Exception {
        String sql = "SELECT * FROM owner_balances WHERE owner_id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        
        // Si no existe, retornamos balance vacío para evitar NullPointerExceptions
        OwnerBalance empty = new OwnerBalance();
        empty.setOwnerId(ownerId);
        empty.setTotalEarnings(0);
        empty.setTotalCosts(0);
        empty.setNetBalance(0);
        empty.setLastUpdated(java.time.Instant.now().toString());
        return empty;
    }

    @Override
    public void recalculate(String ownerId, long totalEarnings, long totalCosts) throws Exception {
        String sql = "INSERT INTO owner_balances (owner_id, total_earnings, total_costs, net_balance, last_updated) "
                   + "VALUES (?, ?, ?, ?, NOW()) "
                   + "ON CONFLICT (owner_id) DO UPDATE SET "
                   + "  total_earnings = ?, total_costs = ?, net_balance = ?, last_updated = NOW()";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            long net = totalEarnings - totalCosts;
            ps.setString(1, ownerId);
            ps.setLong(2, totalEarnings);
            ps.setLong(3, totalCosts);
            ps.setLong(4, net);
            ps.setLong(5, totalEarnings);
            ps.setLong(6, totalCosts);
            ps.setLong(7, net);
            ps.executeUpdate();
        }
    }

    private OwnerBalance mapRow(ResultSet rs) throws SQLException {
        OwnerBalance ob = new OwnerBalance();
        ob.setOwnerId(rs.getString("owner_id"));
        ob.setTotalEarnings(rs.getLong("total_earnings"));
        ob.setTotalCosts(rs.getLong("total_costs"));
        ob.setNetBalance(rs.getLong("net_balance"));
        ob.setLastUpdated(rs.getString("last_updated"));
        return ob;
    }
}
