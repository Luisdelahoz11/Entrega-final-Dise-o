/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bikeshare.rental.repository;

/**
 *
 * @author bnuevo
 */
import com.bikeshare.rental.config.DatabaseConfig;
import com.bikeshare.rental.model.DetalleServicio;
import com.bikeshare.rental.model.Domicilio;
import com.bikeshare.rental.model.Factura;
import com.bikeshare.rental.model.Servicio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RentalRepository {

    // ── Crear alquiler ────────────────────────────────────────
    public Servicio create(Servicio s) throws SQLException {
        String sql = "INSERT INTO servicio (id_usuario_cliente, id_empleado, id_bicicleta, "
                + "tipo_servicio, descripcion, fecha_inicio, estado, id_precio_tarifa, "
                + "id_promocion, id_reserva, creado_por) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "RETURNING id_servicio, fecha_creacion";
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, s.getIdUsuarioCliente());
            ps.setObject(2, s.getIdEmpleado() != null && s.getIdEmpleado() > 0 ? s.getIdEmpleado() : null);
            ps.setInt(3, s.getIdBicicleta());
            ps.setString(4, s.getTipoServicio());
            ps.setString(5, s.getDescripcion());
            ps.setTimestamp(6, Timestamp.valueOf(s.getFechaInicio()));
            ps.setString(7, s.getEstado());
            ps.setInt(8, s.getIdPrecioTarifa());
            ps.setObject(9, s.getIdPromocion());
            ps.setObject(10, s.getIdReserva());
            ps.setObject(11, s.getCreadoPor());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                s.setIdServicio(rs.getInt("id_servicio"));
                s.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
            }
        }
        return s;
    }

    // ── Buscar por ID ─────────────────────────────────────────
    public Servicio findById(int id) throws SQLException {
        String sql = "SELECT * FROM servicio WHERE id_servicio = ?";
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Servicio s = mapRow(rs);
                s.setAccesorios(findAccesoriosByServicioId(id));
                s.setDomicilio(findDomicilioByServicioId(id));
                s.setFactura(findFacturaByServicioId(id));
                return s;
            }
        }
        return null;
    }

    // ── Listar activos (Admin RQ-31) ──────────────────────────
    public List<Servicio> findAllActive() throws SQLException {
        List<Servicio> list = new ArrayList<>();
        String sql = "SELECT * FROM servicio WHERE estado = 'Activo' ORDER BY fecha_inicio ASC";
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Servicio s = mapRow(rs);
                s.setAccesorios(findAccesoriosByServicioId(s.getIdServicio()));
                s.setDomicilio(findDomicilioByServicioId(s.getIdServicio()));
                list.add(s);
            }
        }
        return list;
    }

    // ── Actualizar estado ─────────────────────────────────────
    public boolean updateEstado(int id, String estado) throws SQLException {
        String sql = "UPDATE servicio SET estado = ?, fecha_actualizacion = NOW() WHERE id_servicio = ?";
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ── Registrar devolución (fecha_fin) ──────────────────────
    public boolean registrarDevolucion(int id) throws SQLException {
        String sql = "UPDATE servicio SET estado = 'Finalizado', fecha_fin = NOW(), "
                + "fecha_actualizacion = NOW() WHERE id_servicio = ?";
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ── Agregar accesorio ─────────────────────────────────────
    public DetalleServicio addAccesorio(DetalleServicio d) throws SQLException {
        String sql = "INSERT INTO detalleservicio (id_servicio, id_accesorio, cantidad, precio_unitario) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, d.getIdServicio());
            ps.setInt(2, d.getIdAccesorio());
            ps.setInt(3, d.getCantidad());
            ps.setInt(4, d.getPrecioUnitario());
            ps.executeUpdate();
        }
        return d;
    }

    // ── Crear domicilio ───────────────────────────────────────
    public Domicilio createDomicilio(Domicilio dom) throws SQLException {
        String sql = "INSERT INTO domicilio (id_servicio, direccion, estado, creado_por) "
                + "VALUES (?, ?, ?, ?) RETURNING id_domicilio, fecha_creacion";
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dom.getIdServicio());
            ps.setString(2, dom.getDireccion());
            ps.setString(3, dom.getEstado());
            ps.setObject(4, null);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                dom.setIdDomicilio(rs.getInt("id_domicilio"));
                dom.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
            }
        }
        return dom;
    }

    // ── Crear factura ─────────────────────────────────────────
    public Factura createFactura(Factura f) throws SQLException {
        String sql = "INSERT INTO factura (id_servicio, metodo_pago, id_promocion, total, estado) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id_factura, fecha_creacion";
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, f.getIdServicio());
            ps.setString(2, f.getMetodoPago());
            ps.setObject(3, f.getIdPromocion());
            ps.setBigDecimal(4, f.getTotal());
            ps.setString(5, f.getEstado());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                f.setIdFactura(rs.getInt("id_factura"));
                f.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
            }
        }
        return f;
    }

    // ── Cambiar bicicleta averiada (RQ-40) ────────────────────
    public boolean cambiarBicicleta(int idServicio, int nuevaBicicleta) throws SQLException {
        String sql = "UPDATE servicio SET id_bicicleta = ?, fecha_actualizacion = NOW() "
                + "WHERE id_servicio = ?";
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, nuevaBicicleta);
            ps.setInt(2, idServicio);
            return ps.executeUpdate() > 0;
        }
    }

    // ── Helpers privados ──────────────────────────────────────
    private List<DetalleServicio> findAccesoriosByServicioId(int idServicio) throws SQLException {
        List<DetalleServicio> list = new ArrayList<>();
        String sql = "SELECT * FROM detalleservicio WHERE id_servicio = ?";
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idServicio);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DetalleServicio d = new DetalleServicio();
                d.setIdServicio(rs.getInt("id_servicio"));
                d.setIdAccesorio(rs.getInt("id_accesorio"));
                d.setCantidad(rs.getInt("cantidad"));
                d.setPrecioUnitario(rs.getInt("precio_unitario"));
                list.add(d);
            }
        }
        return list;
    }

    private Domicilio findDomicilioByServicioId(int idServicio) throws SQLException {
        String sql = "SELECT * FROM domicilio WHERE id_servicio = ?";
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idServicio);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Domicilio d = new Domicilio();
                d.setIdDomicilio(rs.getInt("id_domicilio"));
                d.setIdServicio(rs.getInt("id_servicio"));
                d.setDireccion(rs.getString("direccion"));
                d.setEstado(rs.getString("estado"));
                d.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
                Timestamp fe = rs.getTimestamp("fecha_entrega");
                if (fe != null) {
                    d.setFechaEntrega(fe.toLocalDateTime());
                }
                return d;
            }
        }
        return null;
    }

    private Factura findFacturaByServicioId(int idServicio) throws SQLException {
        String sql = "SELECT * FROM factura WHERE id_servicio = ?";
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idServicio);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Factura f = new Factura();
                f.setIdFactura(rs.getInt("id_factura"));
                f.setIdServicio(rs.getInt("id_servicio"));
                f.setMetodoPago(rs.getString("metodo_pago"));
                f.setTotal(rs.getBigDecimal("total"));
                f.setEstado(rs.getString("estado"));
                f.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
                Timestamp fe = rs.getTimestamp("fecha_emision");
                if (fe != null) {
                    f.setFechaEmision(fe.toLocalDateTime());
                }
                return f;
            }
        }
        return null;
    }

    private Servicio mapRow(ResultSet rs) throws SQLException {
        Servicio s = new Servicio();
        s.setIdServicio(rs.getInt("id_servicio"));
        s.setIdUsuarioCliente(rs.getInt("id_usuario_cliente"));
        s.setIdEmpleado(rs.getInt("id_empleado"));
        s.setIdBicicleta(rs.getInt("id_bicicleta"));
        s.setTipoServicio(rs.getString("tipo_servicio"));
        s.setDescripcion(rs.getString("descripcion"));
        s.setFechaInicio(rs.getTimestamp("fecha_inicio").toLocalDateTime());
        s.setEstado(rs.getString("estado"));
        s.setIdPrecioTarifa(rs.getInt("id_precio_tarifa"));
        s.setIdPromocion((Integer) rs.getObject("id_promocion"));
        s.setIdReserva((Integer) rs.getObject("id_reserva"));
        s.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
        Timestamp ff = rs.getTimestamp("fecha_fin");
        if (ff != null) {
            s.setFechaFin(ff.toLocalDateTime());
        }
        Timestamp fa = rs.getTimestamp("fecha_actualizacion");
        if (fa != null) {
            s.setFechaActualizacion(fa.toLocalDateTime());
        }
        return s;
    }

    public List<java.util.Map<String, Object>> getDemandReport(String from, String to) throws SQLException {
        String sql = "SELECT id_bicicleta, COUNT(*) as total FROM servicio WHERE fecha_inicio BETWEEN ?::timestamp AND ?::timestamp GROUP BY id_bicicleta";
        List<java.util.Map<String, Object>> list = new ArrayList<>();
        try (Connection con = com.bikeshare.rental.config.DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, from);
            ps.setString(2, to);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(java.util.Map.of("idBicicleta", rs.getInt("id_bicicleta"), "cantidad", rs.getInt("total")));
            }
        }
        return list;
    }
    // ── Métodos para report-service ───────────────────────────

    public List<java.util.Map<String, Object>> getDemandByBike(String from, String to) throws SQLException {
        String sql = "SELECT id_bicicleta, COUNT(*) as total_rentals, "
                + "SUM(EXTRACT(EPOCH FROM (COALESCE(fecha_fin, NOW()) - fecha_inicio))/3600) AS total_hours "
                + "FROM servicio WHERE fecha_inicio BETWEEN ?::date AND ?::date "
                + "GROUP BY id_bicicleta ORDER BY total_rentals DESC";
        List<java.util.Map<String, Object>> results = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, from);
            ps.setString(2, to);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
                row.put("id_bicicleta", rs.getInt("id_bicicleta"));
                row.put("total_rentals", rs.getLong("total_rentals"));
                row.put("total_hours", rs.getDouble("total_hours"));
                results.add(row);
            }
        }
        return results;
    }

    public List<java.util.Map<String, Object>> getTopClients(String from, String to, int limit) throws SQLException {
        String sql = "SELECT s.id_usuario_cliente, COUNT(s.id_servicio) AS total_rentals, "
                + "SUM(f.total) AS total_spent FROM servicio s "
                + "LEFT JOIN factura f ON f.id_servicio = s.id_servicio "
                + "WHERE s.fecha_inicio BETWEEN ?::date AND ?::date "
                + "GROUP BY s.id_usuario_cliente ORDER BY total_rentals DESC LIMIT ?";
        List<java.util.Map<String, Object>> results = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, from);
            ps.setString(2, to);
            ps.setInt(3, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
                row.put("id_usuario_cliente", rs.getInt("id_usuario_cliente"));
                row.put("total_rentals", rs.getLong("total_rentals"));
                row.put("total_spent", rs.getBigDecimal("total_spent"));
                results.add(row);
            }
        }
        return results;
    }
}
