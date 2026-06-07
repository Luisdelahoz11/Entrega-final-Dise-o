package delivery.config;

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
            if (input == null) {
                props.setProperty("db.url", "jdbc:postgresql://localhost:5432/delivery_db");
                props.setProperty("db.user", "postgres");
                props.setProperty("db.password", "luis2006");
            } else {
                props.load(input);
            }
            Class.forName("org.postgresql.Driver");
        } catch (Exception e) {
            throw new RuntimeException("Error cargando la configuración de Delivery", e);
        }
    }

    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) instance = new DatabaseConfig();
        return instance;
    }

    public Connection getConnection() throws Exception {
        return DriverManager.getConnection(
            props.getProperty("db.url"),
            props.getProperty("db.user"),
            props.getProperty("db.password"));
    }
}
