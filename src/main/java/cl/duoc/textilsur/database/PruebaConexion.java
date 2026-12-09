package cl.duoc.textilsur.database;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        try (Connection conexion = ConexionMySQL.abrir()) {

            System.out.println("Conexion exitosa con MySQL.");
            System.out.println("Base de datos: "
                    + conexion.getCatalog());

        } catch (SQLException e) {

            System.out.println("Error de conexion: "
                    + e.getMessage());
        }
    }
}
