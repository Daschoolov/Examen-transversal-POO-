package cl.duoc.textilsur.dao;

import cl.duoc.textilsur.database.ConexionMySQL;
import cl.duoc.textilsur.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenTextilDAOMySQL implements OrdenTextilDAO {

    @Override
    public void guardar(OrdenTextil ordenTextil) {
        String sqlOrden = "INSERT INTO orden_textil " +
                "(codigo, descripcion, cantidad_prendas, estado, cliente_codigo, tipo) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = ConexionMySQL.abrir()) {
            connection.setAutoCommit(false);

            try {
                try (PreparedStatement statement = connection.prepareStatement(sqlOrden)) {
                    statement.setString(1, ordenTextil.getCodigo());
                    statement.setString(2, ordenTextil.getDescripcion());
                    statement.setInt(3, ordenTextil.getCantidadPrendas());
                    statement.setString(4, ordenTextil.getEstado());
                    statement.setString(5, ordenTextil.getReferenciaCliente());
                    statement.setString(6, obtenerTipo(ordenTextil));
                    statement.executeUpdate();
                }

                insertarDetalle(connection, ordenTextil);
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al guardar la orden: " + ex.getMessage(), ex);
        }
    }

    private String obtenerTipo(OrdenTextil ordenTextil) {
        if (ordenTextil instanceof OrdenTextilBordado) {
            return "BORDADO";
        }
        if (ordenTextil instanceof OrdenTextilEstampado) {
            return "ESTAMPADO";
        }
        throw new IllegalArgumentException("El tipo de orden no está admitido.");
    }

    private void insertarDetalle(Connection connection, OrdenTextil ordenTextil) throws SQLException {
        if (ordenTextil instanceof OrdenTextilBordado bordado) {
            String sql = "INSERT INTO orden_bordado (orden_codigo, puntadas, hilo) VALUES (?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, bordado.getCodigo());
                statement.setInt(2, bordado.getPuntadas());
                statement.setString(3, bordado.getHilo());
                statement.executeUpdate();
            }
        } else if (ordenTextil instanceof OrdenTextilEstampado estampado) {
            String sql = "INSERT INTO orden_estampado (orden_codigo, tamano, acabado) VALUES (?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, estampado.getCodigo());
                statement.setString(2, estampado.getTamano());
                statement.setString(3, estampado.getAcabado());
                statement.executeUpdate();
            }
        } else {
            throw new IllegalArgumentException("El tipo de orden no está admitido.");
        }
    }

    @Override
    public List<OrdenTextil> listarTodos() {
        List<OrdenTextil> lista = new ArrayList<>();

        String sql = "SELECT o.*, b.puntadas, b.hilo, e.tamano, e.acabado " +
                "FROM orden_textil o " +
                "LEFT JOIN orden_bordado b ON o.codigo = b.orden_codigo " +
                "LEFT JOIN orden_estampado e ON o.codigo = e.orden_codigo";

        try (Connection connection = ConexionMySQL.abrir();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                lista.add(convertir(rs));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al listar las órdenes: " + ex.getMessage(), ex);
        }

        return lista;
    }

    private OrdenTextil convertir(ResultSet rs) throws SQLException {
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
        }

        if ("ESTAMPADO".equals(tipo)) {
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

        throw new SQLException("Tipo de orden desconocido: " + tipo);
    }

    @Override
    public void actualizar(OrdenTextil ordenTextil) {
        String sqlOrden = "UPDATE orden_textil " +
                "SET descripcion = ?, cantidad_prendas = ?, estado = ?, cliente_codigo = ? " +
                "WHERE codigo = ?";

        try (Connection connection = ConexionMySQL.abrir()) {
            connection.setAutoCommit(false);

            try {
                try (PreparedStatement statement = connection.prepareStatement(sqlOrden)) {
                    statement.setString(1, ordenTextil.getDescripcion());
                    statement.setInt(2, ordenTextil.getCantidadPrendas());
                    statement.setString(3, ordenTextil.getEstado());
                    statement.setString(4, ordenTextil.getReferenciaCliente());
                    statement.setString(5, ordenTextil.getCodigo());

                    int filasActualizadas = statement.executeUpdate();
                    if (filasActualizadas != 1) {
                        throw new IllegalArgumentException(
                                "No se pudo actualizar la orden " + ordenTextil.getCodigo()
                                        + ". Filas modificadas: " + filasActualizadas
                        );
                    }
                }

                actualizarDetalle(connection, ordenTextil);
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al actualizar la orden: " + ex.getMessage(), ex);
        }
    }

    private void actualizarDetalle(Connection connection, OrdenTextil ordenTextil) throws SQLException {
        if (ordenTextil instanceof OrdenTextilBordado bordado) {
            String sql = "UPDATE orden_bordado SET puntadas = ?, hilo = ? WHERE orden_codigo = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, bordado.getPuntadas());
                statement.setString(2, bordado.getHilo());
                statement.setString(3, bordado.getCodigo());

                statement.executeUpdate();
            }
        } else if (ordenTextil instanceof OrdenTextilEstampado estampado) {
            String sql = "UPDATE orden_estampado SET tamano = ?, acabado = ? WHERE orden_codigo = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, estampado.getTamano());
                statement.setString(2, estampado.getAcabado());
                statement.setString(3, estampado.getCodigo());

                statement.executeUpdate();
            }
        } else {
            throw new IllegalArgumentException("El tipo de orden no está admitido.");
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sqlBordado = "DELETE FROM orden_bordado WHERE orden_codigo = ?";
        String sqlEstampado = "DELETE FROM orden_estampado WHERE orden_codigo = ?";
        String sqlOrden = "DELETE FROM orden_textil WHERE codigo = ?";

        try (Connection connection = ConexionMySQL.abrir()) {
            connection.setAutoCommit(false);

            try {
                eliminarPorCodigo(connection, sqlBordado, codigo);
                eliminarPorCodigo(connection, sqlEstampado, codigo);
                int filasEliminadas = eliminarPorCodigo(connection, sqlOrden, codigo);
                if (filasEliminadas == 0) {
                    throw new IllegalArgumentException("No existe una orden con el código " + codigo + ".");
                }
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al eliminar la orden: " + ex.getMessage(), ex);
        }
    }

    private int eliminarPorCodigo(Connection connection, String sql, String codigo) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, codigo);
            return statement.executeUpdate();
        }
    }

    @Override
    public int contadorActivosTipo(String tipo) {
        String sql = "SELECT COUNT(*) FROM orden_textil WHERE tipo = ? AND estado <> 'Finalizada'";

        try (Connection connection = ConexionMySQL.abrir();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tipo);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al contar las órdenes activas: " + ex.getMessage(), ex);
        }

        return 0;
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
                    return convertir(rs);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al buscar la orden: " + ex.getMessage(), ex);
        }

        return null;
    }
}
