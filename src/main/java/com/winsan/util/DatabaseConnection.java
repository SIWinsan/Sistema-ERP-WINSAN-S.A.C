
package com.winsan.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;

/**
 * Clase utilitaria para gestionar la conexión a la base de datos.
 * Implementa el patrón Singleton para asegurar una única instancia de conexión.
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    private String url;
    private String username;
    private String password;

    // Constructor privado para implementar Singleton
    private DatabaseConnection() {
        loadDatabaseProperties();
    }

    /**
     * Obtiene la instancia única de DatabaseConnection.
     * @return Instancia de DatabaseConnection
     */
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    /**
     * Carga las propiedades de la base de datos desde el archivo de configuración.
     */
    private void loadDatabaseProperties() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("database.properties")) {
            if (input == null) {
                // Configuración por defecto si no existe el archivo
                this.url = "jdbc:mysql://localhost:3306/winsan_2026_prod?useSSL=false&allowPublicKeyRetrieval=true";

                this.username = "winsan_app";
                this.password = "WINSAN#DB#0811#";
                return;
            }
            props.load(input);
            this.url = props.getProperty("db.url");
            this.username = props.getProperty("db.username");
            this.password = props.getProperty("db.password");
        } catch (IOException e) {
            System.err.println("Error al cargar las propiedades de la base de datos: " + e.getMessage());
            // Configuración por defecto en caso de error
            this.url = "jdbc:mysql://localhost:3306/winsan_2026_prod)?useSSL=false&allowPublicKeyRetrieval=true";

            this.username = "winsan_app";
            this.password = "WINSAN#DB#0811#?";
        }
    }

    /**
     * Obtiene una conexión a la base de datos.
     * @return Conexión a la base de datos
     * @throws SQLException Si ocurre un error al conectar
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(url, username, password);
                System.out.println("Conexión a la base de datos establecida exitosamente.");
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver de MySQL no encontrado", e);
            }
        }
        return connection;
    }

    /**
     * Cierra la conexión a la base de datos.
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Conexión a la base de datos cerrada.");
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }

    /**
     * Verifica si la conexión está activa.
     * @return true si la conexión está activa
     */
    public boolean isConnectionActive() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Prueba la conexión a la base de datos.
     * @return true si la conexión es exitosa
     */
    public boolean testConnection() {
        try {
            Connection testConn = getConnection();
            return testConn != null && !testConn.isClosed();
        } catch (SQLException e) {
            System.err.println("Error al probar la conexión: " + e.getMessage());
            return false;
        }
    }
}

