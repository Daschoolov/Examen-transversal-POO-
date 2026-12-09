package cl.duoc.textilsur.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionMySQL {

    // Parámetros de conexión
    private static final String URL =
            "jdbc:mysql://localhost:3306/textilsur_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String USUARIO = "root";

    private static final String CLAVE = "admin";

    // Constructor privado
    private ConexionMySQL() {
    }

    // Abrir conexión
    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    // Cerrar conexión
    public static void cerrar(Connection conexion) throws SQLException {
        if (conexion != null) {
            conexion.close();
        }
    }
}
