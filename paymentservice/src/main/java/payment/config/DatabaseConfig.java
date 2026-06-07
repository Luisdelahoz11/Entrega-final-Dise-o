package payment.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/**
 * Patrón Singleton: Centraliza la carga de properties y la provisión 
 * de conexiones JDBC de manera segura en el entorno de Tomcat.
 */
public class DatabaseConfig {

    private static DatabaseConfig instance;
    private Properties props;

    private DatabaseConfig() {
        props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                // Fallbacks para el ambiente local
                props.setProperty("db.url", "jdbc:postgresql://localhost:5432/payment_db");
                props.setProperty("db.user", "duban");
                props.setProperty("db.password", "DubanPro123!");
                props.setProperty("wompi.public.key", "pub_test_dummy");
                props.setProperty("wompi.private.key", "prv_test_dummy");
                props.setProperty("wompi.integrity.secret", "secret_integrity_test");
                props.setProperty("wompi.events.secret", "secret_events_test");
            } else {
                props.load(input);
            }
            Class.forName("org.postgresql.Driver");
        } catch (Exception e) {
            throw new RuntimeException("Error cargando configuración en el Singleton DatabaseConfig", e);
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

    public String getProperty(String key, String defaultValue) {
        return props.getProperty(key, defaultValue);
    }
}
