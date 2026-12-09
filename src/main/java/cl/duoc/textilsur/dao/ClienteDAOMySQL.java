package cl.duoc.textilsur.dao;

import cl.duoc.textilsur.database.ConexionMySQL;
import cl.duoc.textilsur.model.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOMySQL implements ClienteDAO{

    @Override
    public void guardar(Cliente cliente) {

        String sql = "INSERT INTO cliente (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection connection = ConexionMySQL.abrir();
        PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, cliente.getCodigo());
            statement.setString(2, cliente.getNombre());
            statement.setString(3, cliente.getCorreo());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error al guardar al cliente" +  ex.getMessage());
        }
    }


    @Override
    public Cliente buscarPorCodigo(String codigo) {

        String sql = "SELECT * FROM cliente WHERE codigo = ?";
        try (Connection connection = ConexionMySQL.abrir();
        PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, codigo);
            try (ResultSet rs = statement.executeQuery()){
                if (rs.next()) {
                    return new Cliente(rs.getString("codigo"), rs.getString("nombre"), rs.getString("correo"));

                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al buscar al cliente" +  ex.getMessage());
        }
        return null;
    }

    @Override
    public List<Cliente> listarTodos() {

        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM cliente";
        try (Connection connection = ConexionMySQL.abrir();
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(rs.getString("codigo"), rs.getString("nombre"), rs.getString("correo")));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al listar clientes    " +  ex.getMessage());
        }
        return lista;
    }

}
