package delivery.repository;

import delivery.config.DatabaseConfig;
import delivery.model.Delivery;
import delivery.model.Rider;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC del DeliveryDao.
 * Toda consulta usa PreparedStatement para prevenir SQL Injection.
 */
public class DeliveryDaoImpl implements DeliveryDao {

    private static final String BASE_SELECT =
        "SELECT d.delivery_id, d.status, d.bike_id, " +
        "d.estimated_arrival, d.updated_at, d.created_at, " +
        "d.client_id, d.client_name, " +
        "d.dest_address, d.dest_lat, d.dest_lng, " +
        "r.rider_id, r.name AS rider_name, r.phone AS rider_phone " +
        "FROM deliveries d " +
        "LEFT JOIN riders r ON r.rider_id = d.rider_id ";

    private Delivery mapDelivery(ResultSet rs) throws SQLException {
        Delivery d = new Delivery();
        d.setDelivery_id(rs.getString("delivery_id"));
        d.setStatus(rs.getString("status"));
        d.setBike_id(rs.getString("bike_id"));

        Timestamp est = rs.getTimestamp("estimated_arrival");
        if (est != null) d.setEstimated_arrival(est.toInstant().toString());
        Timestamp upd = rs.getTimestamp("updated_at");
        if (upd != null) d.setUpdated_at(upd.toInstant().toString());
        Timestamp cre = rs.getTimestamp("created_at");
        if (cre != null) d.setCreated_at(cre.toInstant().toString());

        String riderId = rs.getString("rider_id");
        if (riderId != null) {
            d.setRider(new Delivery.RiderInfo(
                riderId,
                rs.getString("rider_name"),
                rs.getString("rider_phone")));
        }
        d.setClient(new Delivery.ClientInfo(
            rs.getString("client_id"),
            rs.getString("client_name")));
        d.setDestination(new Delivery.Destination(
            rs.getString("dest_address"),
            rs.getDouble("dest_lat"),
            rs.getDouble("dest_lng")));
        return d;
    }

    @Override
    public Delivery create(Delivery delivery) throws Exception {
        String sql = "INSERT INTO deliveries " +
            "(delivery_id, status, bike_id, client_id, client_name, " +
            "dest_address, dest_lat, dest_lng, estimated_arrival, updated_at, created_at) " +
            "VALUES (?, 'PENDIENTE', ?, ?, ?, ?, ?, ?, ?, NOW(), NOW()) RETURNING delivery_id";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, delivery.getDelivery_id());
            ps.setString(2, delivery.getBike_id());
            ps.setString(3, delivery.getClient().id);
            ps.setString(4, delivery.getClient().name);
            ps.setString(5, delivery.getDestination().address);
            ps.setDouble(6, delivery.getDestination().lat);
            ps.setDouble(7, delivery.getDestination().lng);
            ps.setString(8, delivery.getEstimated_arrival());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return findById(rs.getString("delivery_id"));
            }
        }
        return null;
    }

    @Override
    public Delivery findById(String deliveryId) throws Exception {
        String sql = BASE_SELECT + "WHERE d.delivery_id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, deliveryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapDelivery(rs);
            }
        }
        return null;
    }

    @Override
    public Delivery assignRider(String deliveryId, String riderId) throws Exception {
        String sql = "UPDATE deliveries SET rider_id = ?, status = 'EN_CAMINO', updated_at = NOW() " +
                     "WHERE delivery_id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, riderId);
            ps.setString(2, deliveryId);
            if (ps.executeUpdate() == 0) return null;
        }
        return findById(deliveryId);
    }

    @Override
    public Delivery updateStatus(String deliveryId, String newStatus) throws Exception {
        String sql = "UPDATE deliveries SET status = ?, updated_at = NOW() WHERE delivery_id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setString(2, deliveryId);
            if (ps.executeUpdate() == 0) return null;
        }
        return findById(deliveryId);
    }

    @Override
    public List<Delivery> findByRider(String riderId) throws Exception {
        String sql = BASE_SELECT + "WHERE d.rider_id = ? ORDER BY d.created_at DESC";
        List<Delivery> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, riderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapDelivery(rs));
            }
        }
        return list;
    }

    @Override
    public List<Delivery> findCompletedByRider(String riderId) throws Exception {
        String sql = BASE_SELECT + "WHERE d.rider_id = ? AND d.status = 'ENTREGADO' ORDER BY d.updated_at DESC";
        List<Delivery> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, riderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapDelivery(rs));
            }
        }
        return list;
    }

    @Override
    public List<Rider> findInactiveRiders(int days) throws Exception {
        String sql = "SELECT r.rider_id, r.name, r.phone, r.status, " +
            "MAX(d.updated_at) AS last_delivery_at " +
            "FROM riders r " +
            "LEFT JOIN deliveries d ON d.rider_id = r.rider_id AND d.status = 'ENTREGADO' " +
            "WHERE r.status = 'ACTIVO' " +
            "GROUP BY r.rider_id, r.name, r.phone, r.status " +
            "HAVING MAX(d.updated_at) IS NULL " +
            "   OR MAX(d.updated_at) < NOW() - (? || ' days')::INTERVAL " +
            "ORDER BY last_delivery_at ASC NULLS FIRST";
        List<Rider> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, days);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Rider rider = new Rider();
                    rider.setId(rs.getString("rider_id"));
                    rider.setName(rs.getString("name"));
                    rider.setPhone(rs.getString("phone"));
                    rider.setStatus(rs.getString("status"));
                    Timestamp last = rs.getTimestamp("last_delivery_at");
                    rider.setLast_delivery_at(last != null ? last.toInstant().toString() : null);
                    list.add(rider);
                }
            }
        }
        return list;
    }

    @Override
    public boolean riderExists(String riderId) throws Exception {
        String sql = "SELECT 1 FROM riders WHERE rider_id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, riderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
