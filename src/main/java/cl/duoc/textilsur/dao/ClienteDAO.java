package cl.duoc.textilsur.dao;

import cl.duoc.textilsur.model.Cliente;
import java.util.List;

public interface ClienteDAO {
    void guardar(Cliente cliente);
    Cliente buscarPorCodigo(String codigo);
    List<Cliente> listarTodos();
}
