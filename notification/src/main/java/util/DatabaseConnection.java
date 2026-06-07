package util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DatabaseConnection {

    private static final Properties props = new Properties();

    static {

    try {

        InputStream input =
                DatabaseConnection.class
                        .getClassLoader()
                        .getResourceAsStream(
                                "config.properties"
                        );

        if(input == null){

            throw new RuntimeException(
                    "No se encontró config.properties"
            );
        }

        props.load(input);

        Class.forName("org.postgresql.Driver");


    }catch(Exception e){

        throw new RuntimeException(
                "Error cargando configuración",
                e
        );
    }
}

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(
            props.getProperty("db.url"),
            props.getProperty("db.user"),
            props.getProperty("db.password")
        );
    }

    public static String getProperty(String key, String defaultValue) {
        return props.getProperty(key, defaultValue);
    }
}
