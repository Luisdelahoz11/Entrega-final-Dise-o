package com.bikeshare.reservation.repository;

import com.bikeshare.reservation.config.DatabaseConfig;
import com.bikeshare.reservation.model.Reservation;
import com.bikeshare.reservation.model.ReservationAccessory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationRepository {

    public Reservation create(Reservation r) throws SQLException {
        String sql = "INSERT INTO reserva (id_usuario_cliente, id_bicicleta, fecha_inicio, fecha_fin, estado, creado_por) " +
                     "VALUES (?, ?, ?, ?, ?, ?) RETURNING id_reserva, fecha_creacion";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getIdUsuarioCliente());
            ps.setInt(2, r.getIdBicicleta());
            ps.setTimestamp(3, Timestamp.valueOf(r.getFechaInicio()));
            ps.setTimestamp(4, Timestamp.valueOf(r.getFechaFin()));
            ps.setString(5, r.getEstado());
            ps.setObject(6, r.getCreadoPor());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                r.setIdReserva(rs.getInt("id_reserva"));
                r.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
            }
        }
        return r;
    }

    public Reservation findById(int id) throws SQLException {
        String sql = "SELECT * FROM reserva WHERE id_reserva = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Reservation r = mapRow(rs);
                r.setAccesorios(findAccesoriosByReservaId(id));
                return r;
            }
        }
        return null;
    }

    public List<Reservation> findByClienteId(int idCliente) throws SQLException {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT * FROM reserva WHERE id_usuario_cliente = ? ORDER BY fecha_creacion DESC";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Reservation r = mapRow(rs);
                r.setAccesorios(findAccesoriosByReservaId(r.getIdReserva()));
                list.add(r);
            }
        }
        return list;
    }

    public List<Reservation> findAllActive() throws SQLException {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT * FROM reserva WHERE estado IN ('Activa', 'Convertida') ORDER BY fecha_inicio ASC";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Reservation r = mapRow(rs);
                r.setAccesorios(findAccesoriosByReservaId(r.getIdReserva()));
                list.add(r);
            }
        }
        return list;
    }

    public boolean updateEstado(int id, String estado, String descripcionCancelacion, Integer idEmpleadoCancela) throws SQLException {
        String sql = "UPDATE reserva SET estado = ?, descripcion_cancelacion = ?, " +
                     "id_empleado_cancela = ?, fecha_actualizacion = NOW() WHERE id_reserva = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setString(2, descripcionCancelacion);
            ps.setObject(3, idEmpleadoCancela);
            ps.setInt(4, id);
            return ps.executeUpdate() > 0;
        }
    }

    public ReservationAccessory addAccesorio(ReservationAccessory acc) throws SQLException {
        String sql = "INSERT INTO reserva_accesorio (id_reserva, nombre_accesorio, cantidad) " +
                     "VALUES (?, ?, ?) RETURNING id_reserva_accesorio, fecha_creacion";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, acc.getIdReserva());
            ps.setString(2, acc.getNombreAccesorio());
            ps.setInt(3, acc.getCantidad());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                acc.setIdReservaAccesorio(rs.getInt("id_reserva_accesorio"));
                acc.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
            }
        }
        return acc;
    }

    public List<ReservationAccessory> findAccesoriosByReservaId(int idReserva) throws SQLException {
        List<ReservationAccessory> list = new ArrayList<>();
        String sql = "SELECT * FROM reserva_accesorio WHERE id_reserva = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idReserva);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ReservationAccessory acc = new ReservationAccessory();
                acc.setIdReservaAccesorio(rs.getInt("id_reserva_accesorio"));
                acc.setIdReserva(rs.getInt("id_reserva"));
                acc.setNombreAccesorio(rs.getString("nombre_accesorio"));
                acc.setCantidad(rs.getInt("cantidad"));
                acc.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
                list.add(acc);
            }
        }
        return list;
    }

    public boolean hasConflict(int idBicicleta, LocalDateTime inicio, LocalDateTime fin) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reserva WHERE id_bicicleta = ? " +
                     "AND estado IN ('Activa', 'Convertida') AND fecha_inicio < ? AND fecha_fin > ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idBicicleta);
            ps.setTimestamp(2, Timestamp.valueOf(fin));
            ps.setTimestamp(3, Timestamp.valueOf(inicio));
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private Reservation mapRow(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setIdReserva(rs.getInt("id_reserva"));
        r.setIdUsuarioCliente(rs.getInt("id_usuario_cliente"));
        r.setIdBicicleta(rs.getInt("id_bicicleta"));
        r.setFechaInicio(rs.getTimestamp("fecha_inicio").toLocalDateTime());
        r.setFechaFin(rs.getTimestamp("fecha_fin").toLocalDateTime());
        r.setEstado(rs.getString("estado"));
        r.setDescripcionCancelacion(rs.getString("descripcion_cancelacion"));
        r.setIdEmpleadoCancela((Integer) rs.getObject("id_empleado_cancela"));
        r.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
        Timestamp fa = rs.getTimestamp("fecha_actualizacion");
        if (fa != null) r.setFechaActualizacion(fa.toLocalDateTime());
        return r;
    }
}