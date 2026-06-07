package repository;

import config.DatabaseConfig;
import dto.MantenimientoResponse;
import model.Mantenimiento;
import model.Novedad;
import service.BikeServiceClient;
import com.google.gson.JsonObject;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MantenimientoRepository {
    
        public List<Map<String, Object>> getProductivityReport(String from, String to) throws SQLException {
        String sql = "SELECT id_empleado, COUNT(*) as total FROM mantenimiento " +
                     "WHERE fecha_creacion BETWEEN ?::timestamp AND ?::timestamp " +
                     "AND resultado = 'Finalizado' GROUP BY id_empleado";
        
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, from);
            ps.setString(2, to);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("mechanic_id", rs.getInt("id_empleado"));
                row.put("maintenances_completed", rs.getLong("total"));
                list.add(row);
            }
        }
        return list;
    }

    private MantenimientoResponse mapearResponse(ResultSet rs, Connection con) throws SQLException {
        MantenimientoResponse r = new MantenimientoResponse();
        r.setIdMantenimiento(rs.getInt("id_mantenimiento"));
        r.setIdBicicleta(rs.getInt("id_bicicleta"));
        r.setIdEmpleado(rs.getInt("id_empleado"));
        r.setObservaciones(rs.getString("observaciones"));
        r.setResultado(rs.getString("resultado"));
        r.setFechaInicio(rs.getDate("fecha_inicio") != null ? rs.getDate("fecha_inicio").toString() : null);
        r.setFechaFin(rs.getDate("fecha_fin") != null ? rs.getDate("fecha_fin").toString() : null);
        r.setFechaCreacion(rs.getTimestamp("fecha_creacion") != null ? rs.getTimestamp("fecha_creacion").toString() : null);

        // Consulta al bike-service
        JsonObject bici = BikeServiceClient.obtenerBicicleta(rs.getInt("id_bicicleta"));
        if (bici != null) {
            r.setModeloBicicleta(bici.get("modelo").getAsString());
            r.setColorBicicleta(bici.get("color").getAsString());
            r.setTipoBicicleta(bici.get("tipo").getAsString());
            r.setEstadoOperativoBicicleta(bici.get("estadoOperativo").getAsString());
        }
        return r;
    }

    // ─── LISTAR mantenimientos ───────────────────────────────────────────────
    public List<MantenimientoResponse> listar(String filtroResultado) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT m.id_mantenimiento, m.id_bicicleta, m.id_empleado, "
                + "m.observaciones, m.resultado, m.fecha_inicio, m.fecha_fin, m.fecha_creacion "
                + "FROM mantenimiento m"
        );
        if (filtroResultado != null && !filtroResultado.isBlank()) {
            sql.append(" WHERE m.resultado = ?");
        }
        sql.append(" ORDER BY m.fecha_creacion DESC");

        List<MantenimientoResponse> lista = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {

            if (filtroResultado != null && !filtroResultado.isBlank()) {
                ps.setString(1, filtroResultado);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearResponse(rs, con));
            }
        }
        return lista;
    }

    // ─── BUSCAR por ID ───────────────────────────────────────────────────────
    public MantenimientoResponse buscarPorId(int id) throws SQLException {
        String sql
                = "SELECT m.id_mantenimiento, m.id_bicicleta, m.id_empleado, "
                + "m.observaciones, m.resultado, m.fecha_inicio, m.fecha_fin, m.fecha_creacion "
                + "FROM mantenimiento m "
                + "WHERE m.id_mantenimiento = ?";

        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapearResponse(rs, con);
            }
        }
        return null;
    }

    // ─── CREAR mantenimiento ─────────────────────────────────────────────────
    // token: JWT del mecánico, se necesita para llamar al bike-service (PATCH protegido)
    public int crear(Mantenimiento m, String token) throws SQLException {
        String sql
                = "INSERT INTO mantenimiento (id_bicicleta, id_empleado, fecha_inicio, "
                + "observaciones, resultado, fecha_creacion, creado_por) "
                + "VALUES (?,?,?,?,?,NOW(),?) RETURNING id_mantenimiento";

        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, m.getIdBicicleta());
            ps.setInt(2, m.getIdEmpleado());
            ps.setDate(3, m.getFechaInicio());
            ps.setString(4, m.getObservaciones());
            ps.setString(5, m.getResultado() != null ? m.getResultado() : "Pendiente");
            ps.setInt(6, m.getIdEmpleado());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int idMantenimiento = rs.getInt(1);
                // Notificar al bike-service que la bici entra en mantenimiento
                boolean actualizado = BikeServiceClient.cambiarEstadoOperativo(
                        m.getIdBicicleta(), "En mantenimiento", token
                );
                if (!actualizado) {
                    System.err.println("[MantenimientoRepository] Advertencia: no se pudo "
                            + "actualizar el estado de la bicicleta " + m.getIdBicicleta()
                            + " en bike-service. El mantenimiento se creó igual.");
                }
                return idMantenimiento;
            }
        }
        return -1;
    }

    // ─── TERMINAR mantenimiento ──────────────────────────────────────────────
    // token: JWT del mecánico, se necesita para llamar al bike-service (PATCH protegido)
    public boolean terminar(int idMantenimiento, int idEmpleado,
            String observaciones, String token) throws SQLException {
        String sqlVerify = "SELECT id_bicicleta, resultado FROM mantenimiento WHERE id_mantenimiento = ?";
        String sqlUpdate
                = "UPDATE mantenimiento SET resultado='Finalizado', fecha_fin=NOW()::date, "
                + "observaciones=COALESCE(?,observaciones), fecha_actualizacion=NOW(), actualizado_por=? "
                + "WHERE id_mantenimiento=? AND resultado != 'Finalizado'";

        try (Connection con = DatabaseConfig.getConnection()) {
            int idBicicleta = -1;
            try (PreparedStatement psV = con.prepareStatement(sqlVerify)) {
                psV.setInt(1, idMantenimiento);
                ResultSet rs = psV.executeQuery();
                if (rs.next()) {
                    idBicicleta = rs.getInt("id_bicicleta");
                    if ("Finalizado".equals(rs.getString("resultado"))) {
                        return false;
                    }
                } else {
                    return false;
                }
            }
            try (PreparedStatement ps = con.prepareStatement(sqlUpdate)) {
                ps.setString(1, observaciones);
                ps.setInt(2, idEmpleado);
                ps.setInt(3, idMantenimiento);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    // Notificar al bike-service que la bici vuelve a estar Disponible
                    boolean actualizado = BikeServiceClient.cambiarEstadoOperativo(
                            idBicicleta, "Disponible", token
                    );
                    if (!actualizado) {
                        System.err.println("[MantenimientoRepository] Advertencia: no se pudo "
                                + "actualizar bicicleta " + idBicicleta + " a Disponible en bike-service.");
                    }
                    return true;
                }
            }
        }
        return false;
    }

    // ─── LISTAR inspecciones ─────────────────────────────────────────────────
    // Ya no hace JOIN con bicicleta, solo trae mantenimientos Pendientes
    // y consulta al bike-service para enriquecer la respuesta
    public List<MantenimientoResponse> listarInspecciones() throws SQLException {
        String sql
                = "SELECT m.id_mantenimiento, m.id_bicicleta, m.id_empleado, "
                + "m.observaciones, m.resultado, m.fecha_inicio, m.fecha_fin, m.fecha_creacion "
                + "FROM mantenimiento m "
                + "WHERE m.resultado = 'Pendiente' "
                + "ORDER BY m.fecha_creacion DESC";

        List<MantenimientoResponse> lista = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearResponse(rs, con));
            }
        }
        return lista;
    }

    // ─── NOVEDADES ───────────────────────────────────────────────────────────
    public List<Novedad> listarNovedades(int idUsuario) throws SQLException {
        String sql = "SELECT * FROM novedad WHERE id_usuario=? AND tipo_usuario='mecanico' ORDER BY fecha_creacion DESC";
        List<Novedad> lista = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearNovedad(rs));
            }
        }
        return lista;
    }

    public int crearNovedad(Novedad n) throws SQLException {
        String sql = "INSERT INTO novedad (id_usuario,tipo_usuario,titulo,descripcion,estado,fecha_creacion,creado_por) "
                + "VALUES (?,?,?,?,'Abierta',NOW(),?) RETURNING id_novedad";
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, n.getIdUsuario());
            ps.setString(2, "mecanico");
            ps.setString(3, n.getTitulo());
            ps.setString(4, n.getDescripcion());
            ps.setInt(5, n.getIdUsuario());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return -1;
    }

    public boolean editarNovedad(int idNovedad, int idUsuario, String titulo, String descripcion) throws SQLException {
        String sql = "UPDATE novedad SET titulo=?,descripcion=?,fecha_actualizacion=NOW(),actualizado_por=? "
                + "WHERE id_novedad=? AND id_usuario=? AND tipo_usuario='mecanico'";
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, titulo);
            ps.setString(2, descripcion);
            ps.setInt(3, idUsuario);
            ps.setInt(4, idNovedad);
            ps.setInt(5, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminarNovedad(int idNovedad, int idUsuario) throws SQLException {
        String sql = "DELETE FROM novedad WHERE id_novedad=? AND id_usuario=? AND tipo_usuario='mecanico'";
        try (Connection con = DatabaseConfig.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idNovedad);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }


    private List<MantenimientoResponse.DetalleMantenimientoDTO> cargarRepuestos(Connection con, int idMantenimiento) throws SQLException {
        String sql = "SELECT dm.id_repuesto, rep.nombre, dm.cantidad, dm.descripcion "
                + "FROM detallemantenimiento dm JOIN repuesto rep ON rep.id_repuesto=dm.id_repuesto "
                + "WHERE dm.id_mantenimiento=?";
        List<MantenimientoResponse.DetalleMantenimientoDTO> lista = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMantenimiento);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                MantenimientoResponse.DetalleMantenimientoDTO d = new MantenimientoResponse.DetalleMantenimientoDTO();
                d.setIdRepuesto(rs.getInt("id_repuesto"));
                d.setNombre(rs.getString("nombre"));
                d.setCantidad(rs.getInt("cantidad"));
                d.setDescripcion(rs.getString("descripcion"));
                lista.add(d);
            }
        }
        return lista;
    }

    private Novedad mapearNovedad(ResultSet rs) throws SQLException {
        Novedad n = new Novedad();
        n.setIdNovedad(rs.getInt("id_novedad"));
        n.setIdUsuario(rs.getInt("id_usuario"));
        n.setTipoUsuario(rs.getString("tipo_usuario"));
        n.setTitulo(rs.getString("titulo"));
        n.setDescripcion(rs.getString("descripcion"));
        n.setEstado(rs.getString("estado"));
        n.setFechaCreacion(rs.getTimestamp("fecha_creacion"));
        n.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion"));
        return n;
    }
    // AÑADIR AL FINAL DE LA CLASE MantenimientoRepository.java


}
