package com.bikeshare.reservation.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Configuración de conexión a PostgreSQL.
 * Ajusta URL, USER y PASSWORD según tu entorno local.
 */
public class DatabaseConfig {

    private static final String URL      = "jdbc:postgresql://localhost:5432/reserva_db";
    private static final String USER     = "postgres";
    private static final String PASSWORD = "luis2006";  

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver PostgreSQL no encontrado", e);
        }
    }

    /**
     * Retorna una conexión activa a la base de datos.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
