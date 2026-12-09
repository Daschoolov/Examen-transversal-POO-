package cl.duoc.textilsur.dao;

import cl.duoc.textilsur.database.ConexionMySQL;
import cl.duoc.textilsur.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class OrdenTextilDAOMySQL implements OrdenTextilDAO{

    @Override
    public void guardar(OrdenTextil ordenTextil) {
        String sqlOrden = "INSERT INTO orden_textil (codigo, descripcion, cantidad_prendas, estado, cliente_codigo, tipo) VALUES (?, ?, ?, ?, ?, ?)";

        try ( Connection connection = ConexionMySQL.abrir();
              PreparedStatement statement = connection.prepareStatement(sqlOrden)) {

            statement.setString(1, ordenTextil.getCodigo());
            statement.setString(2, ordenTextil.getDescripcion());
            statement.setInt(3, ordenTextil.getCantidadPrendas());
            statement.setString(4, ordenTextil.getEstado());
            statement.setString(5, ordenTextil.getReferenciaCliente());

            if (ordenTextil instanceof OrdenTextil) {
                statement.setString(6, "BORDADO");
            } else {
                statement.setString(6, "ESTAMPADO");
            }
            statement.executeUpdate();


            if (ordenTextil instanceof OrdenTextilBordado b) {
                String sqlBordado = "INSERT INTO orden_bordado (orden_codigo, puntadas, hilo) VALUES (?, ?, ?)";
                try (PreparedStatement statementB = connection.prepareStatement(sqlBordado)) {
                    statementB.setString(1, b.getCodigo());
                    statementB.setInt(2, b.getPuntadas());
                    statementB.setString(3, b.getHilo());
                    statementB.executeUpdate();
                }
            } else if (ordenTextil instanceof OrdenTextilEstampado e){
                String sqlEstampado = "INSERT INTO orden_estampado (orden_codigo, tamano, acabado) VALUES (?, ?, ?)";
                try (PreparedStatement statementEstampado = connection.prepareStatement(sqlEstampado)) {
                    statementEstampado.setString(1, e.getCodigo());
                    statementEstampado.setString(2, e.getTamano());
                    statementEstampado.setString(3, e.getAcabado());
                    statementEstampado.executeUpdate();
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al guardar la orden, " +ex.getMessage());
        }
    }

    @Override
    public List<OrdenTextil> listarTodos() {
        List<OrdenTextil> lista = new ArrayList<>();

        String sql = "SELECT o.*, b.puntadas, b.hilo, e.tamano, e.acabado " +
                     "FROM orden_textil o " +
                     "LEFT JOIN orden_bordado b ON o.codigo = b.orden_codigo " +
                     "LEFT JOIN orden_estampado e ON o.codigo = e.orden_codigo ";
        try (Connection connection = ConexionMySQL.abrir();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet rs = statement.executeQuery()) {
            while (rs.next()){
                String tipo = rs.getString("tipo");
                OrdenTextil ordenTextil;

                if ("BORDADO".equals(tipo)) {
                    ordenTextil = new OrdenTextilBordado(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_prendas"),
                            rs.getString("estado"),
                            rs.getString("cliente_codigo"),
                            rs.getInt("puntadas"),
                            rs.getString("hilo")
                    );
                } else {
                    ordenTextil = new OrdenTextilEstampado(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_prendas"),
                            rs.getString("estado"),
                            rs.getString("cliente_codigo"),
                            rs.getString("tamano"),
                            rs.getString("acabado")
                    );
                } lista.add(ordenTextil);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al listar orden, " +ex.getMessage());
        }
        return lista;
    }

    @Override
    public void actualizar(OrdenTextil ordenTextil) {
        String sqlOrden = "UPDATE orden_textil SET descripcion=?, cantidad_prendas=?, estado=?, cliente_codigo=? WHERE codigo=?";
        try (Connection connection = ConexionMySQL.abrir();
             PreparedStatement statement = connection.prepareStatement(sqlOrden)) {
            statement.setString(1, ordenTextil.getDescripcion());
            statement.setInt(2, ordenTextil.getCantidadPrendas());
            statement.setString(3, ordenTextil.getEstado());
            statement.setString(4, ordenTextil.getReferenciaCliente());
            statement.setString(5, ordenTextil.getCodigo());
            statement.executeUpdate();

            if (ordenTextil instanceof OrdenTextilBordado b) {
                String sqlB = "UPDATE orden_bordado SET puntadas=?, hilo=? WHERE orden_codigo=?";
                try (PreparedStatement statementB = connection.prepareStatement(sqlB)) {
                    statementB.setInt(1, b.getPuntadas());
                    statementB.setString(2, b.getHilo());
                    statementB.setString(3, b.getCodigo());
                    statementB.executeUpdate();
                }
                if (ordenTextil instanceof OrdenTextilEstampado e) {
                    String sqlE = "UPDATE orden_estampado SET tamano=?, acabado=? WHERE orden_codigo=?";
                    try (PreparedStatement statementE = connection.prepareStatement(sqlE)) {
                        statementE.setString(1, e.getTamano());
                        statementE.setString(2, e.getAcabado());
                        statementE.setString(3, e.getCodigo());
                        statementE.executeUpdate();
                    }
                }
            }
        } catch (SQLException ex) {
    throw new RuntimeException("Error al actualizar orden, " +ex.getMessage());
            }
        }


    @Override
    public void eliminar(String codigo) {
        String sql = "DELETE FROM orden_textil WHERE codigo=?";
        try (Connection connection = ConexionMySQL.abrir();
            PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, codigo);
                statement.executeUpdate();
            } catch (SQLException ex) {
            throw new RuntimeException("Error al eliminar, " +ex.getMessage());
        }
    }

    @Override
    public int contadorActivosTipo(String tipo) {
        int contador = 0;
        String sql = "SELECT COUNT(*) FROM orden_textil WHERE tipo=? AND estado != 'Finalizada' ";
        try (Connection connection = ConexionMySQL.abrir();
        PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tipo);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    contador = rs.getInt(1);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al contar, " +ex.getMessage());
        } return contador;
    }

    @Override
    public OrdenTextil buscarPorCodigo(String codigo) {
        String sql = "SELECT o.*, b.puntadas, b.hilo, e.tamano, e.acabado " +
                "FROM orden_textil o " +
                "LEFT JOIN orden_bordado b ON o.codigo = b.orden_codigo " +
                "LEFT JOIN orden_estampado e ON o.codigo = e.orden_codigo " +
                "WHERE o.codigo = ?";

        try (Connection connection = ConexionMySQL.abrir();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, codigo);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    String tipo = rs.getString("tipo");
                    if ("BORDADO".equals(tipo)) {
                        return new OrdenTextilBordado(
                                rs.getString("codigo"),
                                rs.getString("descripcion"),
                                rs.getInt("cantidad_prendas"),
                                rs.getString("estado"),
                                rs.getString("cliente_codigo"),
                                rs.getInt("puntadas"),
                                rs.getString("hilo")
                        );
                    } else {
                        return new OrdenTextilEstampado(
                                rs.getString("codigo"),
                                rs.getString("descripcion"),
                                rs.getInt("cantidad_prendas"),
                                rs.getString("estado"),
                                rs.getString("cliente_codigo"),
                                rs.getString("tamano"),
                                rs.getString("acabado")
                        );
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al buscar orden, " + ex.getMessage());
        }
        return null;
    }
}
