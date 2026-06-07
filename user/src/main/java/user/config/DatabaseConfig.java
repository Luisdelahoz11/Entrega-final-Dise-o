package user.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/**
 * Singleton de base de datos para la capa de gestión de perfiles de usuario.
 */
public class DatabaseConfig {

    private static DatabaseConfig instance;
    private Properties props;

    private DatabaseConfig() {
        props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                props.load(input);
            } else {
                props.setProperty("db.url", "jdbc:postgresql://localhost:5432/user_db");
                props.setProperty("db.user", "duban");
                props.setProperty("db.password", "DubanPro123!");
            }
            Class.forName("org.postgresql.Driver");
        } catch (Exception e) {
            throw new RuntimeException("Error cargando configuración de base de datos para User Service", e);
        }
    }

    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    public Connection getConnection() throws Exception {
        return DriverManager.getConnection(
            props.getProperty("db.url"),
            props.getProperty("db.user"),
            props.getProperty("db.password")
        );
    }
}
