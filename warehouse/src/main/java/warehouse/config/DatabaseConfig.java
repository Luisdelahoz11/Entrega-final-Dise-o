package warehouse.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/**
 * Patrón Singleton para manejar la Configuración y Conexiones de Base de Datos (PostgreSQL)
 * en Apache Tomcat de forma centralizada y segura.
 */
public class DatabaseConfig {

    private static DatabaseConfig instance;
    private Properties props;

    private DatabaseConfig() {
        props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                // Valores de fallback por defecto para el entorno
                props.setProperty("db.url", "jdbc:postgresql://localhost:5432/warehouse_db");
                props.setProperty("db.user", "duban");
                props.setProperty("db.password", "DubanPro123!");
            } else {
                props.load(input);
            }
            Class.forName("org.postgresql.Driver");
        } catch (Exception e) {
            throw new RuntimeException("Error cargando la configuración de base de datos", e);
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
