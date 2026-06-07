package repository;

import config.DatabaseConfig;
import dto.BicicletaResponse;
import model.Bicicleta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BicicletaRepository {

    // ✅ CAMBIO 1: agregado b.creado_por al SELECT
    private static final String SELECT_BASE =
        "SELECT b.id_bicicleta, b.color, b.modelo, b.tipo, " +
        "       b.estado_operativo, b.estado_vinculativo, b.direccion_imagen, " +
        "       b.id_estacion, b.creado_por, " +
        "       e.direccion     AS direccion_estacion, " +
        "       e.estado        AS estado_estacion, " +
        "       e.capacidadmaxima AS capacidad_maxima_estacion " +
        "FROM   public.bicicleta b " +
        "INNER JOIN public.estacion e ON b.id_estacion = e.id_estacion ";

    // ✅ CAMBIO 2: agregado setCreadoPor en el mapeo
    private BicicletaResponse mapearResponse(ResultSet rs) throws SQLException {
        BicicletaResponse r = new BicicletaResponse();
        r.setIdBicicleta(rs.getInt("id_bicicleta"));
        r.setColor(rs.getString("color"));
        r.setModelo(rs.getString("modelo"));
        r.setTipo(rs.getString("tipo"));
        r.setEstadoOperativo(rs.getString("estado_operativo"));
        r.setEstadoVinculativo(rs.getString("estado_vinculativo"));
        r.setDireccionImagen(rs.getString("direccion_imagen"));
        r.setIdEstacion(rs.getInt("id_estacion"));
        r.setCreadoPor((Integer) rs.getObject("creado_por")); // ✅ NUEVO
        r.setDireccionEstacion(rs.getString("direccion_estacion"));
        r.setEstadoEstacion(rs.getString("estado_estacion"));
        r.setCapacidadMaximaEstacion(rs.getInt("capacidad_maxima_estacion"));
        return r;
    }

    private Bicicleta mapearBicicleta(ResultSet rs) throws SQLException {
        Bicicleta b = new Bicicleta();
        b.setIdBicicleta(rs.getInt("id_bicicleta"));
        b.setColor(rs.getString("color"));
        b.setModelo(rs.getString("modelo"));
        b.setTipo(rs.getString("tipo"));
        b.setEstadoOperativo(rs.getString("estado_operativo"));
        b.setEstadoVinculativo(rs.getString("estado_vinculativo"));
        b.setIdEstacion(rs.getInt("id_estacion"));
        b.setDireccionImagen(rs.getString("direccion_imagen"));
        b.setFechaCreacion(rs.getTimestamp("fecha_creacion"));
        b.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion"));
        b.setCreadoPor((Integer) rs.getObject("creado_por"));
        b.setActualizadoPor((Integer) rs.getObject("actualizado_por"));
        return b;
    }

    public Bicicleta registrar(String color, String modelo, String tipo,
                               int idEstacion, String direccionImagen,
                               Integer creadoPor) throws SQLException {
        String sql =
            "INSERT INTO public.bicicleta " +
            "  (color, modelo, tipo, estado_vinculativo, estado_operativo, " +
            "   id_estacion, direccion_imagen, fecha_creacion, creado_por) " +
            "VALUES (?, ?, ?, 'Pendiente', 'En mantenimiento', ?, ?, NOW(), ?) " +
            "RETURNING *";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, color);
            ps.setString(2, modelo);
            ps.setString(3, tipo);
            ps.setInt(4, idEstacion);
            ps.setString(5, direccionImagen);
            if (creadoPor != null) {
                ps.setInt(6, creadoPor);
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapearBicicleta(rs);
            }
        }
        return null;
    }

    public List<BicicletaResponse> listar(String tipo, String estadoOperativo,
                                          String estadoVinculativo) throws SQLException {
        List<BicicletaResponse> lista = new ArrayList<>();

        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1=1 ");
        if (tipo != null && !tipo.isBlank())                         sql.append("AND b.tipo = ? ");
        if (estadoOperativo != null && !estadoOperativo.isBlank())   sql.append("AND b.estado_operativo = ? ");
        if (estadoVinculativo != null && !estadoVinculativo.isBlank()) sql.append("AND b.estado_vinculativo = ? ");
        sql.append("ORDER BY b.id_bicicleta ASC");

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int i = 1;
            if (tipo != null && !tipo.isBlank())                         ps.setString(i++, tipo);
            if (estadoOperativo != null && !estadoOperativo.isBlank())   ps.setString(i++, estadoOperativo);
            if (estadoVinculativo != null && !estadoVinculativo.isBlank()) ps.setString(i, estadoVinculativo);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapearResponse(rs));
        }
        return lista;
    }

    public BicicletaResponse buscarPorId(int id) throws SQLException {
        String sql = SELECT_BASE + "WHERE b.id_bicicleta = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapearResponse(rs);
        }
        return null;
    }

    public List<BicicletaResponse> listarDisponibles(String tipo) throws SQLException {
        List<BicicletaResponse> lista = new ArrayList<>();

        StringBuilder sql = new StringBuilder(SELECT_BASE)
            .append("WHERE b.estado_operativo  = 'Disponible' ")
            .append("AND   b.estado_vinculativo = 'Aceptada' ");
        if (tipo != null && !tipo.isBlank()) sql.append("AND b.tipo = ? ");
        sql.append("ORDER BY b.id_bicicleta ASC");

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            if (tipo != null && !tipo.isBlank()) ps.setString(1, tipo);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapearResponse(rs));
        }
        return lista;
    }

    public List<BicicletaResponse> listarPendientesInspeccion() throws SQLException {
        List<BicicletaResponse> lista = new ArrayList<>();
        String sql = SELECT_BASE +
            "WHERE b.estado_vinculativo = 'Pendiente' " +
            "ORDER BY b.fecha_creacion ASC";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapearResponse(rs));
        }
        return lista;
    }

    public boolean cambiarEstadoOperativo(int id, String nuevoEstado,
                                          Integer actualizadoPor) throws SQLException {
        String sql =
            "UPDATE public.bicicleta " +
            "SET estado_operativo    = ?, " +
            "    fecha_actualizacion = NOW(), " +
            "    actualizado_por     = ? " +
            "WHERE id_bicicleta = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            if (actualizadoPor != null) ps.setInt(2, actualizadoPor);
            else                        ps.setNull(2, Types.INTEGER);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean cambiarEstadoVinculativo(int id, String nuevoEstado,
                                            Integer actualizadoPor) throws SQLException {
        String sql =
            "UPDATE public.bicicleta " +
            "SET estado_vinculativo  = ?, " +
            "    fecha_actualizacion = NOW(), " +
            "    actualizado_por     = ? " +
            "WHERE id_bicicleta = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            if (actualizadoPor != null) ps.setInt(2, actualizadoPor);
            else                        ps.setNull(2, Types.INTEGER);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean existeBicicleta(int id) throws SQLException {
        String sql = "SELECT 1 FROM public.bicicleta WHERE id_bicicleta = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeQuery().next();
        }
    }

    public boolean existeEstacion(int idEstacion) throws SQLException {
        String sql = "SELECT 1 FROM public.estacion WHERE id_estacion = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstacion);
            return ps.executeQuery().next();
        }
    }
}