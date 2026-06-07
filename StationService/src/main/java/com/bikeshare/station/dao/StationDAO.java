package com.bikeshare.station.dao;

import com.bikeshare.station.config.DatabaseConfig;
import com.bikeshare.station.model.Station;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StationDAO {

    private Station mapRow(ResultSet rs) throws SQLException {
        Station s = new Station();
        s.setIdEstacion(rs.getInt("id_estacion"));
        s.setNombre(rs.getString("nombre"));
        s.setDescripcion(rs.getString("descripcion"));
        s.setDireccion(rs.getString("direccion"));
        s.setCiudad(rs.getString("ciudad"));
        s.setLatitud(rs.getDouble("latitud"));
        s.setLongitud(rs.getDouble("longitud"));
        s.setCapacidadmaxima(rs.getInt("capacidadmaxima"));
        s.setSlotsDisponibles(rs.getInt("slots_disponibles"));
        s.setEstado(rs.getString("estado"));
        Timestamp ca = rs.getTimestamp("fecha_creacion");
        if (ca != null) s.setFechaCreacion(ca.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("fecha_actualizacion");
        if (ua != null) s.setFechaActualizacion(ua.toLocalDateTime());
        return s;
    }

    public Station create(Station station) throws SQLException {
        String sql = """
            INSERT INTO estacion (nombre, descripcion, direccion, ciudad,
                                  latitud, longitud, capacidadmaxima,
                                  slots_disponibles, estado)
            VALUES (?,?,?,?,?,?,?,?,?)
            RETURNING *
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, station.getNombre());
            ps.setString(2, station.getDescripcion());
            ps.setString(3, station.getDireccion());
            ps.setString(4, station.getCiudad());
            ps.setDouble(5, station.getLatitud());
            ps.setDouble(6, station.getLongitud());
            ps.setInt(7, station.getCapacidadmaxima());
            ps.setInt(8, station.getCapacidadmaxima());
            ps.setString(9, "activa");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
            throw new SQLException("No se pudo crear la estación");
        }
    }

    public Optional<Station> update(Integer id, Station station) throws SQLException {
        String sql = """
            UPDATE estacion
            SET nombre=?, descripcion=?, direccion=?, ciudad=?,
                latitud=?, longitud=?, capacidadmaxima=?, estado=?
            WHERE id_estacion=?
            RETURNING *
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, station.getNombre());
            ps.setString(2, station.getDescripcion());
            ps.setString(3, station.getDireccion());
            ps.setString(4, station.getCiudad());
            ps.setDouble(5, station.getLatitud());
            ps.setDouble(6, station.getLongitud());
            ps.setInt(7, station.getCapacidadmaxima());
            ps.setString(8, station.getEstado());
            ps.setInt(9, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
            return Optional.empty();
        }
    }

    public boolean delete(Integer id) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "DELETE FROM estacion WHERE id_estacion=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Optional<Station> findById(Integer id) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT * FROM estacion WHERE id_estacion=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
            return Optional.empty();
        }
    }

    public List<Station> findAll() throws SQLException {
        List<Station> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT * FROM estacion ORDER BY nombre")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Station> findAllActive() throws SQLException {
        List<Station> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT * FROM estacion WHERE estado='activa' ORDER BY nombre")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Station> findNearby(double lat, double lng, double radiusKm)
            throws SQLException {
        String sql = """
            SELECT * FROM estacion
            WHERE estado = 'activa'
              AND (
                6371 * acos(
                  cos(radians(?)) * cos(radians(latitud))
                  * cos(radians(longitud) - radians(?))
                  + sin(radians(?)) * sin(radians(latitud))
                )
              ) <= ?
            ORDER BY (
                6371 * acos(
                  cos(radians(?)) * cos(radians(latitud))
                  * cos(radians(longitud) - radians(?))
                  + sin(radians(?)) * sin(radians(latitud))
                )
            )
            LIMIT 20
            """;
        List<Station> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, lat); ps.setDouble(2, lng); ps.setDouble(3, lat);
            ps.setDouble(4, radiusKm);
            ps.setDouble(5, lat); ps.setDouble(6, lng); ps.setDouble(7, lat);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public boolean updateSlotsDisponibles(Integer idEstacion, int delta) throws SQLException {
        String sql = """
            UPDATE estacion
            SET slots_disponibles = GREATEST(0, LEAST(capacidadmaxima, slots_disponibles + ?))
            WHERE id_estacion = ?
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, idEstacion);
            return ps.executeUpdate() > 0;
        }
    }
}