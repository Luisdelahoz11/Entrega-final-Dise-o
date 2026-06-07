/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * ============================================================
 * DatabaseConfig.java - Maintenance Service
 * ============================================================
 * Proporciona la conexión a PostgreSQL para el Maintenance Service.
 *
 * IMPORTANTE: Cambia PASSWORD por tu contraseña de PostgreSQL.
 * Usa la misma base de datos que el bike-service (alquiler_db).
 * ============================================================
 */
public class DatabaseConfig {

    private static final String URL      = "jdbc:postgresql://localhost:5432/maintenance_db";
    private static final String USUARIO  = "postgres";
    private static final String PASSWORD = "luis2006";

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                "ERROR: No se encontró el driver de PostgreSQL. " +
                "Agrega postgresql-xx.jar a las dependencias.", e
            );
        }
    }

    /**
     * Retorna una conexión nueva a la base de datos.
     * Úsala siempre en try-with-resources para que se cierre automáticamente.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}
