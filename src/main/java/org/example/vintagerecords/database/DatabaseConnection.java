package org.example.vintagerecords.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/vintage_records";
    private static final String USUARIO = "root";
    private static final String CLAVE = "1234";

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static boolean probarConexion() {
        try (Connection conexion = obtenerConexion()) {
            System.out.println("Conexión a la base de datos exitosa");
            return true;
        } catch (SQLException e) {
            System.out.println("No se pudo conectar a la base de datos: " + e.getMessage());
            return false;
        }
    }
}
