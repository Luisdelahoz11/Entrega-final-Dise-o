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
 * DatabaseConfig.java - Bike Service
 * ============================================================
 * Esta clase se encarga de darnos una conexión a PostgreSQL.
 *
 * IMPORTANTE: Antes de correr el proyecto cambia:
 *   - PASSWORD por tu contraseña de PostgreSQL
 *   - Si usas otro nombre de base de datos, cámbialo en URL
 *
 * Funciona igual que el DatabaseConfig del prototipo del grupo,
 * solo que aquí usamos DriverManager directamente con JDBC.
 * ============================================================
 */
public class DatabaseConfig {

    // ── Configuración de conexión ─────────────────────────────────────────────
    // Cambia "tu_password_aqui" por la contraseña real de tu PostgreSQL
    private static final String URL      = "jdbc:postgresql://localhost:5432/bike_db";
    private static final String USUARIO  = "postgres";
    private static final String PASSWORD = "luis2006";

    // Este bloque static se ejecuta UNA sola vez cuando carga la clase.
    // Registra el driver de PostgreSQL para que JDBC lo pueda usar.
    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            // Si llega aquí, el .jar de PostgreSQL no está en el proyecto
            throw new RuntimeException(
                "ERROR: No se encontró el driver de PostgreSQL. " +
                        "Agrega la dependencia en pom.xml:\n" +
                    "  <artifactId>postgresql</artifactId>" +
                    "Verifica que postgresql-xx.jar esté en las dependencias.", e
            );
        }
    }

    /**
     * Retorna una conexión nueva a la base de datos.
     *
     * USO CORRECTO (siempre en try-with-resources para que se cierre sola):
     *
     *   try (Connection con = DatabaseConfig.getConnection()) {
     *       // usa la conexión aquí
     *   }
     *
     * @return Connection objeto de conexión activa
     * @throws SQLException si no se puede conectar
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}
