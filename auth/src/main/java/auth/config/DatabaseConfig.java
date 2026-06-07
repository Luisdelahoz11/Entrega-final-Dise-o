package auth.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;


public class DatabaseConfig {

    private static DatabaseConfig instance;
    private Properties props;

    private DatabaseConfig() {
        props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                props.load(input);
            } else {
                // Config fallback por defecto para local vms
                props.setProperty("db.url", "jdbc:postgresql://localhost:5432/auth_db");
                props.setProperty("db.user", "postres");
                props.setProperty("db.password", "luis2006");
            }
            Class.forName("org.postgresql.Driver");
        } catch (Exception e) {
            throw new RuntimeException("Error fatal cargando configuración de base de datos para Auth", e);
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
